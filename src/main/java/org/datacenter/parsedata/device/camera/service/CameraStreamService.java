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
                param.setCompressionQuality(0.8f);
                
                ios = ImageIO.createImageOutputStream(baos);
                writer.setOutput(ios);
                writer.write(null, new IIOImage(rgbImage, null, null), param);
                
                String base64Frame = Base64.getEncoder().encodeToString(baos.toByteArray());

                ObjectNode frameData = JsonNodeFactory.instance.objectNode()
                    .put("deviceId", deviceId)
                    .put("image", base64Frame)
                    .put("timestamp", System.currentTimeMillis());
                
                TextMessage message = new TextMessage(frameData.toString());
                
                // 使用同步块来处理WebSocket发送
                synchronized (webSocketSessions) {
                    webSocketSessions.entrySet().removeIf(entry -> {
                        WebSocketSessionInfo sessionInfo = entry.getValue();
                        if (!sessionInfo.session.isOpen()) {
                            log.debug("Removing closed WebSocket session: {}", entry.getKey());
                            return true;
                        }
                        try {
                            synchronized (sessionInfo.session) {
                                sendMessageSafely(sessionInfo.session, message);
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
            cleanupResources(writer, ios, baos, mat, bgrFrame, image, rgbImage);
        }
    }

    // 添加安全发送消息的辅助方法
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

    // 清理资源
    private void cleanupResources(ImageWriter writer, ImageOutputStream ios, 
                                ByteArrayOutputStream baos, Mat mat, Frame bgrFrame, 
                                BufferedImage image, BufferedImage rgbImage) {
        try {
            if (writer != null) writer.dispose();
            if (ios != null) ios.close();
            if (baos != null) baos.close();
            if (mat != null) mat.close();
            if (bgrFrame != null && bgrFrame.image != null) bgrFrame.image = null;
            if (image != null) image.flush();
            if (rgbImage != null) rgbImage.flush();

            if (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory() 
                > 0.8 * Runtime.getRuntime().maxMemory()) {
                System.gc();
            }
        } catch (Exception e) {
            log.error("Error cleaning up resources: {}", e.getMessage());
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
