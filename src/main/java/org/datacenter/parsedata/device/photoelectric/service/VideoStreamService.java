package org.datacenter.parsedata.device.photoelectric.service;
import lombok.extern.slf4j.Slf4j;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.ffmpeg.global.avcodec;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.bytedeco.javacv.Java2DFrameConverter;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import org.bytedeco.ffmpeg.global.avutil;
import org.springframework.web.socket.WebSocketSession;
import java.nio.ByteBuffer;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import java.util.Base64;
import org.springframework.web.socket.TextMessage;
import javax.imageio.ImageWriteParam;
import javax.imageio.stream.ImageOutputStream;
import javax.imageio.ImageWriter;
import javax.imageio.IIOImage;
import java.util.Iterator;
import org.bytedeco.javacv.FrameGrabber;
import org.bytedeco.javacv.OpenCVFrameConverter;
import org.bytedeco.opencv.opencv_core.Mat;

import org.springframework.stereotype.Service;
import java.util.Map;

@Slf4j
@Service
public class VideoStreamService {
    private final Map<String, WebSocketSession> webSocketSessions = new ConcurrentHashMap<>();
    private final Map<String, AtomicBoolean> deviceRunningFlags = new ConcurrentHashMap<>(); // 每个设备独立的运行标志
    private final DataProcessingService dataProcessingService;

    public VideoStreamService(DataProcessingService dataProcessingService) {
        this.dataProcessingService = dataProcessingService;
    }

    public void configureGrabber(FFmpegFrameGrabber grabber) {
        // 基本配置
        grabber.setOption("rtsp_transport", "tcp");
        grabber.setOption("stimeout", "5000000");
        
        // 颜色空间和像素格式设置
        grabber.setPixelFormat(avutil.AV_PIX_FMT_BGR24);
        grabber.setImageMode(FrameGrabber.ImageMode.COLOR);
        
        // 缓冲和同步设置
        grabber.setOption("buffer_size", "512000");
        grabber.setOption("max_delay", "50000");
        grabber.setOption("fflags", "nobuffer+fastseek+flush_packets");
        grabber.setOption("flags", "low_delay");
        grabber.setOption("sync", "ext");
        
        // 解码器设置
        grabber.setOption("threads", "1");
        grabber.setVideoCodec(avcodec.AV_CODEC_ID_H264);
        
        // 错误恢复设置
        grabber.setOption("reconnect", "1");
        grabber.setOption("reconnect_at_eof", "1");
        grabber.setOption("reconnect_streamed", "1");
        grabber.setOption("reconnect_delay_max", "3");
        
        // GPU 加速配置
        grabber.setOption("hwaccel", "cuda");
        grabber.setOption("hwaccel_output_format", "cuda");
    }

    public void startStreamMonitor(String deviceId, FFmpegFrameGrabber grabber) {
        // 为设备创建新的运行标志
        AtomicBoolean isRunning = new AtomicBoolean(true);
        deviceRunningFlags.put(deviceId, isRunning);

        Thread monitorThread = new Thread(() -> {
            log.info("Stream monitor thread started for device: {}", deviceId);
            long lastRtspUpdateTime = System.currentTimeMillis();
            final long RTSP_UPDATE_INTERVAL = 1000;

            while (isRunning.get()) {  // 使用设备特定的运行标志
                try {
                    long currentTime = System.currentTimeMillis();
                    if (grabber != null) {
                        Frame frame = grabber.grab();
                        if (frame != null && frame.image != null) {
                            sendFrameToWebSocket(frame, deviceId);
                            dataProcessingService.incrementFrameCount();

                            // 使用更精确的时间间隔检查
                            if (currentTime - lastRtspUpdateTime >= RTSP_UPDATE_INTERVAL) {
                                dataProcessingService.updateAndForwardRtspData(deviceId);
                                lastRtspUpdateTime = currentTime;
                            }
                        }
                    }
                    Thread.sleep(40); // 25fps
                } catch (Exception e) {
                    log.error("Error in stream monitor for device {}: {}", deviceId, e.getMessage());
                }
            }
            log.info("Stream monitor thread stopped for device: {}", deviceId);
        });
        
        monitorThread.setName("StreamMonitor-" + deviceId);
        monitorThread.start();
    }

    private void sendFrameToWebSocket(Frame frame, String deviceId) {
        if (frame == null || frame.image == null || webSocketSessions.isEmpty()) {
            return;
        }

        OpenCVFrameConverter.ToMat converterToMat = null;
        Java2DFrameConverter converterToAWT = null;
        Mat mat = null;
        Frame bgrFrame = null;
        BufferedImage image = null;
        BufferedImage rgbImage = null;
        ByteArrayOutputStream baos = null;
        ImageWriter writer = null;
        ImageOutputStream ios = null;

        try {
            // 检查帧是否有效
            if (frame.imageWidth <= 0 || frame.imageHeight <= 0) {
                log.warn("Invalid frame dimensions: {}x{}", frame.imageWidth, frame.imageHeight);
                return;
            }
            
            converterToMat = new OpenCVFrameConverter.ToMat();
            mat = converterToMat.convert(frame);
            
            // 检查Mat对象是否有效
            if (mat == null || mat.isNull()) {
                log.warn("Failed to convert frame to Mat");
                return;
            }
            
            converterToAWT = new Java2DFrameConverter();
            bgrFrame = converterToMat.convert(mat);
            
            // 检查BGR帧是否有效
            if (bgrFrame == null || bgrFrame.image == null) {
                log.warn("Failed to convert Mat to BGR frame");
                return;
            }
            
            image = converterToAWT.getBufferedImage(bgrFrame, 1.0);
            
            // 检查图像是否有效
            if (image == null) {
                log.warn("Failed to convert frame to BufferedImage");
                return;
            }
            
            try {
                rgbImage = new BufferedImage(
                    image.getWidth(), 
                    image.getHeight(), 
                    BufferedImage.TYPE_3BYTE_BGR
                );
                rgbImage.getGraphics().drawImage(image, 0, 0, null);
                rgbImage.getGraphics().dispose();
            } catch (Exception e) {
                log.error("Error creating RGB image: {}", e.getMessage());
                // 如果创建RGB图像失败，继续使用原图像
                rgbImage = image;
            }
            
            try {
                baos = new ByteArrayOutputStream();
                Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
                if (!writers.hasNext()) {
                    log.error("No JPEG writers available");
                    return;
                }
                
                writer = writers.next();
                ImageWriteParam param = writer.getDefaultWriteParam();
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                // 配置压缩率
                param.setCompressionQuality(0.7f);
                
                ios = ImageIO.createImageOutputStream(baos);
                writer.setOutput(ios);
                writer.write(null, new IIOImage(rgbImage, null, null), param);
                
                // 检查生成的数据大小
                byte[] imageBytes = baos.toByteArray();
                if (imageBytes.length > 1024 * 1024) {  // 如果大于1MB，进一步压缩
                    baos.reset();
                    param.setCompressionQuality(0.5f);
                    writer.write(null, new IIOImage(rgbImage, null, null), param);
                    imageBytes = baos.toByteArray();
                }
                
                // 创建包含元数据的头部，以便客户端能识别数据
                ByteBuffer headerBuffer = ByteBuffer.allocate(32); // 32字节的头部
                
                // 设置缓冲区使用小端字节序，与前端DataView默认读取方式一致
                headerBuffer.order(java.nio.ByteOrder.LITTLE_ENDIAN);
                
                // 时间戳 8字节 - 确保使用当前系统时间
                long currentTimestamp = System.currentTimeMillis();
                headerBuffer.putLong(currentTimestamp);
                
                // 设备ID
                byte[] deviceBytes = deviceId != null ? deviceId.getBytes() : new byte[0];
                headerBuffer.put((byte)deviceBytes.length); // 设备ID长度 1字节
                
                if (deviceBytes.length > 0) {
                    headerBuffer.put(deviceBytes); // 设备ID
                }
                
                // 额外的元数据 - 使用合理的正值
                int imgWidth = image.getWidth() > 0 ? image.getWidth() : 640;
                int imgHeight = image.getHeight() > 0 ? image.getHeight() : 480;
                
                // 确保值在合理范围内
                imgWidth = Math.min(Math.max(imgWidth, 1), 4096);
                imgHeight = Math.min(Math.max(imgHeight, 1), 4096);
                
                // 写入宽高信息
                headerBuffer.putInt(imgWidth);  // 宽度 4字节
                headerBuffer.putInt(imgHeight); // 高度 4字节
                
                // 组合头部和图像数据
                ByteBuffer combined = ByteBuffer.allocate(headerBuffer.position() + imageBytes.length);
                headerBuffer.flip();
                combined.put(headerBuffer);
                combined.put(imageBytes);
                
                // 创建二进制消息并发送
                org.springframework.web.socket.BinaryMessage binaryMessage = 
                    new org.springframework.web.socket.BinaryMessage(combined.array());
                
                // 发送二进制消息
                sendBinaryMessageToAllSessions(binaryMessage);
            } catch (Exception e) {
                log.error("Error encoding image: {}", e.getMessage(), e);
            }
        } catch (Exception e) {
            log.error("Frame conversion error: {}", 
                    e.getMessage() != null ? e.getMessage() : e.getClass().getName(), e);
        } finally {
            cleanupResources(writer, ios, baos, mat, bgrFrame, image, rgbImage);
        }
    }
    
    // 添加发送二进制消息的方法
    private void sendBinaryMessageToAllSessions(org.springframework.web.socket.BinaryMessage message) {
        // 使用同步块来处理WebSocket发送
        synchronized (webSocketSessions) {
            webSocketSessions.entrySet().removeIf(entry -> {
                WebSocketSession session = entry.getValue();
                if (!session.isOpen()) {
                    log.debug("Removing closed WebSocket session: {}", entry.getKey());
                    return true;
                }
                try {
                    sendBinaryMessageSafely(session, message);
                    return false;
                } catch (Exception e) {
                    log.error("Error sending binary frame to session {}: {}", entry.getKey(), e.getMessage());
                    return true;
                }
            });
        }
    }

    // 添加安全发送二进制消息的辅助方法
    private void sendBinaryMessageSafely(WebSocketSession session, org.springframework.web.socket.BinaryMessage message) {
        try {
            if (session.isOpen()) {
                synchronized (session) {
                    // 检查消息大小
                    if (message.getPayloadLength() > 4 * 1024 * 1024) {
                        log.warn("Binary message size ({} bytes) exceeds recommended limit", message.getPayloadLength());
                    }
                    session.sendMessage(message);
                }
            }
        } catch (Exception e) {
            log.debug("Failed to send binary message: {}", e.getMessage());
            throw new RuntimeException("Failed to send binary message", e);
        }
    }

    // 清理资源
    private void cleanupResources(ImageWriter writer, ImageOutputStream ios, 
                                ByteArrayOutputStream baos, Mat mat, Frame bgrFrame, 
                                BufferedImage image, BufferedImage rgbImage) {
        try {
            if (writer != null) writer.dispose();
            if (ios != null) ios.close();
            if (baos != null) baos.close();
            if (mat != null && !mat.isNull()) mat.close();
            if (bgrFrame != null && bgrFrame.image != null) bgrFrame.image = null;
            if (image != null) image.flush();
            if (rgbImage != null && rgbImage != image) rgbImage.flush();
            
            // 强制GC（可选，根据实际情况使用）
            if (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory() > 0.8 * Runtime.getRuntime().maxMemory()) {
                System.gc();
            }
        } catch (Exception e) {
            log.error("Error cleaning up resources: {}", 
                    e.getMessage() != null ? e.getMessage() : e.getClass().getName());
        }
    }

    // 修改WebSocket会话管理方法
    public void addWebSocketSession(String sessionId, WebSocketSession session) {
        synchronized (webSocketSessions) {
            webSocketSessions.put(sessionId, session);
            log.info("Added WebSocket session {}", sessionId);
        }
    }

    public void removeWebSocketSession(String sessionId) {
        synchronized (webSocketSessions) {
            webSocketSessions.remove(sessionId);
            log.info("Removed WebSocket session {}", sessionId);
        }
    }

    public void stopStreamMonitor(String deviceId) {
        AtomicBoolean isRunning = deviceRunningFlags.get(deviceId);
        if (isRunning != null) {
            isRunning.set(false);
            deviceRunningFlags.remove(deviceId);
            log.info("Stopping stream monitor for device: {}", deviceId);
        }
    }

    // 移除全局 stop 方法，改为停止所有设备的方法
    public void stopAll() {
        deviceRunningFlags.forEach((deviceId, flag) -> {
            flag.set(false);
            log.info("Stopping stream monitor for device: {}", deviceId);
        });
        deviceRunningFlags.clear();
        log.info("All video streams stopped");
    }
}
