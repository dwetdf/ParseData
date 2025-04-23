package org.datacenter.parsedata.device.camera.service;

import lombok.extern.slf4j.Slf4j;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.ffmpeg.global.avutil;
import org.bytedeco.javacv.FrameGrabber;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.bytedeco.javacv.OpenCVFrameConverter;
import org.bytedeco.opencv.opencv_core.Mat;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.IIOImage;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.nio.ByteBuffer;
/**
 * @author : [dou427]
 * @description : 全景摄像头推流服务
 */
@Slf4j
@Service
public class CameraStreamService {
    private final ExecutorService frameGrabberExecutor = Executors.newFixedThreadPool(2);
    private final ConcurrentHashMap<String, WebSocketSessionInfo> webSocketSessions = new ConcurrentHashMap<>();

    private static class WebSocketSessionInfo {
        WebSocketSession session;
        String streamType;

        WebSocketSessionInfo(WebSocketSession session, String streamType) {
            this.session = session;
            this.streamType = streamType;
        }
    }
    // 初始化抓取器
    public FFmpegFrameGrabber initializeGrabber(String streamUrl) {
        try {
            FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(streamUrl);
            configureGrabber(grabber);
            grabber.start();
            return grabber;
        } catch (Exception e) {
            log.error("Failed to initialize grabber: {}", e.getMessage());
            throw new RuntimeException("Failed to initialize grabber", e);
        }
    }
    // 配置抓取器
    private void configureGrabber(FFmpegFrameGrabber grabber) {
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

        // 调整帧率和分辨率
        grabber.setFrameRate(15);
        grabber.setImageWidth(640);
        grabber.setImageHeight(480);
    }
    //帧抓取和发送到WebSocket
    public void startFrameGrabber(String deviceId, FFmpegFrameGrabber grabber, String streamUrl, 
                                 AtomicBoolean isRunning, Runnable onFrameGrabbed) {
        frameGrabberExecutor.submit(() -> {
            int errorCount = 0;
            final int MAX_ERRORS = 3;
            final int ERROR_RESET_INTERVAL = 30;
            long lastErrorTime = System.currentTimeMillis();

            while (isRunning.get()) {
                try {
                    Frame frame = grabber.grab();
                    if (frame != null && frame.image != null) {
                        // 执行帧抓取回调
                        onFrameGrabbed.run();

                        // 发送帧到WebSocket
                        if (!webSocketSessions.isEmpty()) {
                            sendFrameToWebSocket(frame, deviceId);
                        }

                        if (System.currentTimeMillis() - lastErrorTime > ERROR_RESET_INTERVAL * 1000) {
                            errorCount = 0;
                        }
                    }
                } catch (Exception e) {
                    errorCount++;
                    lastErrorTime = System.currentTimeMillis();
                    log.warn("Error grabbing frame for device {}: {}", deviceId, e.getMessage());

                    if (errorCount >= MAX_ERRORS) {
                        reconnectStream(grabber, streamUrl);
                        errorCount = 0;
                    }
                }
            }
        });
    }
    // 重新连接流
    private void reconnectStream(FFmpegFrameGrabber grabber, String streamUrl) {
        int retryCount = 0;
        final int MAX_RETRIES = 3;

        while (retryCount < MAX_RETRIES) {
            try {
                log.info("Attempting to reconnect to stream: {} (attempt {}/{})",
                        streamUrl, retryCount + 1, MAX_RETRIES);

                grabber.stop();
                grabber.close();

                Thread.sleep(1000);

                grabber = new FFmpegFrameGrabber(streamUrl);
                configureGrabber(grabber);
                grabber.start();

                log.info("Successfully reconnected to stream: {}", streamUrl);
                return;
            } catch (Exception e) {
                retryCount++;
                log.error("Failed to reconnect (attempt {}/{}): {}", 
                        retryCount, MAX_RETRIES, e.getMessage());
                try {
                    Thread.sleep(2000 * retryCount);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }
    // 发送帧到WebSocket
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
            
            // 降低图像分辨率，减小数据大小
            int newWidth = Math.min(image.getWidth(), 640);
            int newHeight = Math.min(image.getHeight(), 480);
            
            try {
                if (image.getWidth() > newWidth || image.getHeight() > newHeight) {
                    BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_3BYTE_BGR);
                    resizedImage.getGraphics().drawImage(image, 0, 0, newWidth, newHeight, null);
                    image = resizedImage;
                }
                
                rgbImage = new BufferedImage(
                    image.getWidth(), 
                    image.getHeight(), 
                    BufferedImage.TYPE_3BYTE_BGR
                );
                rgbImage.getGraphics().drawImage(image, 0, 0, null);
                rgbImage.getGraphics().dispose();
            } catch (Exception e) {
                log.error("Error resizing image: {}", e.getMessage());
                // 如果调整大小失败，继续使用原图像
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
                // 增加压缩率，减小数据大小
                param.setCompressionQuality(0.6f);
                
                ios = ImageIO.createImageOutputStream(baos);
                writer.setOutput(ios);
                writer.write(null, new IIOImage(rgbImage, null, null), param);
                
                // 检查生成的数据大小
                byte[] imageBytes = baos.toByteArray();
                if (imageBytes.length > 1024 * 1024) {  // 如果大于1MB，进一步压缩
                    baos.reset();
                    param.setCompressionQuality(0.4f);
                    writer.write(null, new IIOImage(rgbImage, null, null), param);
                    imageBytes = baos.toByteArray();
                }
                
                // 创建包含元数据的头部，以便客户端能识别数据
                ByteBuffer headerBuffer = ByteBuffer.allocate(32); // 增大头部缓冲区以容纳更长的设备ID和分辨率
                
                // 设置缓冲区使用小端字节序，与前端DataView默认读取方式一致
                headerBuffer.order(java.nio.ByteOrder.LITTLE_ENDIAN);
                
                // 时间戳 8字节 - 使用当前系统时间确保有效
                long currentTimestamp = System.currentTimeMillis();
                headerBuffer.putLong(currentTimestamp);
                
                byte[] deviceBytes = deviceId != null ? deviceId.getBytes() : new byte[0];
                headerBuffer.put((byte)deviceBytes.length); // 设备ID长度 1字节
                
                if (deviceBytes.length > 0) {
                    headerBuffer.put(deviceBytes); // 设备ID
                }
                
                // 添加图像宽高信息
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
            log.error("Frame conversion error: {}", e.getMessage() != null ? e.getMessage() : e.getClass().getName(), e);
        } finally {
            cleanupResources(writer, ios, baos, mat, bgrFrame, image, rgbImage);
        }
    }

    // 添加发送二进制消息的方法
    private void sendBinaryMessageToAllSessions(org.springframework.web.socket.BinaryMessage message) {
        // 使用同步块来处理WebSocket发送
        synchronized (webSocketSessions) {
            webSocketSessions.entrySet().removeIf(entry -> {
                WebSocketSessionInfo sessionInfo = entry.getValue();
                if (!sessionInfo.session.isOpen()) {
                    log.debug("Removing closed WebSocket session: {}", entry.getKey());
                    return true;
                }
                try {
                    sendBinaryMessageSafely(sessionInfo.session, message);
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

            if (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory() 
                > 0.8 * Runtime.getRuntime().maxMemory()) {
                System.gc();
            }
        } catch (Exception e) {
            log.error("Error cleaning up resources: {}", e.getMessage() != null ? e.getMessage() : e.getClass().getName());
        }
    }
    // 修改WebSocket会话管理方法
    public void addWebSocketSession(String sessionId, WebSocketSession session, String streamType) {
        synchronized (webSocketSessions) {
            webSocketSessions.put(sessionId, new WebSocketSessionInfo(session, streamType));
            log.info("Added WebSocket session: {} for stream type: {}", sessionId, streamType);
        }
    }

    public void removeWebSocketSession(String sessionId) {
        synchronized (webSocketSessions) {
            webSocketSessions.remove(sessionId);
            log.info("Removed WebSocket session: {}", sessionId);
        }
    }

    public void shutdown() {
        frameGrabberExecutor.shutdown();
    }
}
