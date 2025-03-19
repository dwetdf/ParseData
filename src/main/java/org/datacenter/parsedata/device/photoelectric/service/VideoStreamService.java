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
                            sendFrameToWebSocket(frame);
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

    private void sendFrameToWebSocket(Frame frame) {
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
            converterToMat = new OpenCVFrameConverter.ToMat();
            converterToAWT = new Java2DFrameConverter();
            
            mat = converterToMat.convert(frame);
            bgrFrame = converterToMat.convert(mat);
            image = converterToAWT.getBufferedImage(bgrFrame, 1.0);
            
            if (image != null) {
                rgbImage = new BufferedImage(
                    image.getWidth(), 
                    image.getHeight(), 
                    BufferedImage.TYPE_3BYTE_BGR
                );
                rgbImage.getGraphics().drawImage(image, 0, 0, null);
                rgbImage.getGraphics().dispose();
                
                baos = new ByteArrayOutputStream();
                Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
                writer = writers.next();
                ImageWriteParam param = writer.getDefaultWriteParam();
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(0.9f);
                
                ios = ImageIO.createImageOutputStream(baos);
                writer.setOutput(ios);
                writer.write(null, new IIOImage(rgbImage, null, null), param);
                
                String base64Frame = Base64.getEncoder().encodeToString(baos.toByteArray());
                ObjectNode jsonMessage = JsonNodeFactory.instance.objectNode()
                    .put("image", base64Frame)
                    .put("timestamp", System.currentTimeMillis());
                
                TextMessage message = new TextMessage(jsonMessage.toString());
                
                // 使用同步块来处理WebSocket发送
                synchronized (webSocketSessions) {
                    webSocketSessions.entrySet().removeIf(entry -> {
                        WebSocketSession session = entry.getValue();
                        if (!session.isOpen()) {
                            log.debug("Removing closed WebSocket session: {}", entry.getKey());
                            return true;
                        }
                        try {
                            synchronized (session) {
                                session.sendMessage(message);
                            }
                            return false;
                        } catch (Exception e) {
                            log.debug("Error sending frame to session {}: {}", entry.getKey(), e.getMessage());
                            return true;
                        }
                    });
                }
            }
        } catch (Exception e) {
            log.error("Frame conversion error: {}", e.getMessage());
        } finally {
            // 清理所有资源
            try {
                if (writer != null) writer.dispose();
                if (ios != null) ios.close();
                if (baos != null) baos.close();
                if (mat != null) mat.close();
                if (bgrFrame != null && bgrFrame.image != null) bgrFrame.image = null;
                if (image != null) image.flush();
                if (rgbImage != null) rgbImage.flush();
                
                converterToMat = null;
                converterToAWT = null;
                
                // 强制GC（可选，根据实际情况使用）
                if (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory() > 0.8 * Runtime.getRuntime().maxMemory()) {
                    System.gc();
                }
            } catch (Exception e) {
                log.error("Error cleaning up resources: {}", e.getMessage());
            }
        }
    }

    // 添加新的方法来安全地发送消息
    private void sendMessageSafely(WebSocketSession session, TextMessage message) {
        try {
            if (session.isOpen()) {
                synchronized (session) {
                    session.sendMessage(message);
                }
            }
        } catch (Exception e) {
            log.debug("Failed to send message: {}", e.getMessage());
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
