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
import org.springframework.beans.factory.annotation.Value;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
// 添加MP4录制相关导入
import org.bytedeco.javacv.FFmpegFrameRecorder;
import org.bytedeco.ffmpeg.global.avformat;
// 添加图像翻转相关导入
import java.awt.geom.AffineTransform;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
/**
 * @author : [dou427]
 * @description : 全景摄像头推流服务
 */
@Slf4j
@Service
public class CameraStreamService {
    private final ConcurrentHashMap<String, WebSocketSessionInfo> webSocketSessions = new ConcurrentHashMap<>();

    // 添加设备独立控制功能
    private final Map<String, AtomicBoolean> deviceRunningFlags = new ConcurrentHashMap<>();
    private final Map<String, Thread> deviceThreads = new ConcurrentHashMap<>();

    @Value("${panoramic.video.storage.enabled:true}")
    private boolean videoStorageEnabled;

    @Value("${panoramic.video.storage.directory:./panoramic_video_storage}")
    private String videoStorageDirectory;

    @Value("${panoramic.video.storage.interval:10}")
    private int videoFrameStorageInterval; // 存储间隔，每N帧保存一帧

    // 记录每个设备的帧计数
    private final ConcurrentHashMap<String, Integer> deviceFrameCounter = new ConcurrentHashMap<>();

    // 添加MP4录制相关配置和管理
    @Value("${panoramic.video.mp4.enabled:false}")
    private boolean mp4RecordingEnabled;

    @Value("${panoramic.video.mp4.directory:./mp4/panoramic_mp4_storage}")
    private String mp4StorageDirectory;

    @Value("${panoramic.video.mp4.segment.duration:300}")
    private int mp4SegmentDuration; // MP4分段时长，秒

    @Value("${panoramic.video.mp4.quality:23}")
    private int mp4Quality; // CRF质量参数，18-28之间

    // MP4录制器管理
    private final Map<String, FFmpegFrameRecorder> deviceRecorders = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> recordingStartTimes = new ConcurrentHashMap<>();
    private final Map<String, AtomicBoolean> deviceRecordingFlags = new ConcurrentHashMap<>();

    // 视频帧翻转控制
    @Value("${panoramic.video.flip.enabled:true}")
    private boolean videoFlipEnabled;

    @Value("${panoramic.video.flip.degrees:180}")
    private int videoFlipDegrees; // 翻转角度：0, 90, 180, 270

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

        // 添加颜色范围设置，修复像素格式警告
        grabber.setOption("color_range", "jpeg"); // 设置为JPEG/全范围，解决像素格式警告
        grabber.setOption("color_primaries", "bt709");
        grabber.setOption("colorspace", "bt709");
        grabber.setOption("color_trc", "bt709");

        // 缓冲和同步设置
        grabber.setOption("buffer_size", "512000");
        grabber.setOption("max_delay", "50000");
        grabber.setOption("fflags", "nobuffer+fastseek+flush_packets");
        grabber.setOption("flags", "low_delay");
        grabber.setOption("sync", "ext");

        // 解码器设置
        grabber.setOption("threads", "4");
        grabber.setVideoCodec(avcodec.AV_CODEC_ID_H264);

        // 错误恢复设置
        grabber.setOption("reconnect", "1");
        grabber.setOption("reconnect_at_eof", "1");
        grabber.setOption("reconnect_streamed", "1");
        grabber.setOption("reconnect_delay_max", "3");

        // GPU 加速配置
        grabber.setOption("hwaccel", "cuda");
        grabber.setOption("hwaccel_output_format", "cuda");

        // 调整帧率和分辨率 - 将帧率从15提升到30fps
        grabber.setFrameRate(30);
        grabber.setImageWidth(640);
        grabber.setImageHeight(480);
    }

    /**
     * 启动特定设备的帧抓取器
     * @param deviceId 设备ID
     * @param grabber FFmpeg帧抓取器
     * @param streamUrl 流地址
     * @param onFrameGrabbed 帧抓取回调
     */
    public void startFrameGrabber(String deviceId, FFmpegFrameGrabber grabber, String streamUrl,
                                  Runnable onFrameGrabbed) {
        // 为设备创建新的运行标志
        AtomicBoolean isRunning = new AtomicBoolean(true);
        deviceRunningFlags.put(deviceId, isRunning);

                Thread deviceThread = new Thread(() -> {
            log.info("Frame grabber thread started for device: {}", deviceId);
            
            // MP4录制启动标志
            boolean recordingStarted = false;
            
            int errorCount = 0;
            final int MAX_ERRORS = 3;
            final int ERROR_RESET_INTERVAL = 30;
            long lastErrorTime = System.currentTimeMillis();
            
            // 性能监控变量
            int frameCount = 0;
            long fpsReportTime = System.currentTimeMillis();
            long frameStartTime = 0;
            long frameProcessTime = 0;
            
            // 设置线程优先级
            try {
                Thread.currentThread().setPriority(Thread.MAX_PRIORITY);
            } catch (Exception e) {
                log.warn("Could not set thread priority for device {}: {}", deviceId, e.getMessage());
            }

            while (isRunning.get()) {
                try {
                    frameStartTime = System.currentTimeMillis();
                    Frame frame = grabber.grab();

                                        if (frame != null && frame.image != null) {
                        frameCount++;
                        
                        // 如果MP4录制启用且尚未启动，在第一帧时启动录制
                        if (mp4RecordingEnabled && !recordingStarted && grabber != null) {
                            try {
                                // 从帧获取实际参数
                                int width = frame.imageWidth > 0 ? frame.imageWidth : 640;
                                int height = frame.imageHeight > 0 ? frame.imageHeight : 480;
                                double frameRate = grabber.getFrameRate() > 0 ? grabber.getFrameRate() : 30.0;
                                
                                log.info("Auto-starting MP4 recording for camera device {}: {}x{} @ {}fps", 
                                         deviceId, width, height, frameRate);
                                
                                // 启动录制
                                startRecording(deviceId, width, height, frameRate);
                                recordingStarted = true;
                            } catch (Exception e) {
                                log.error("Failed to auto-start MP4 recording for camera device {}: {}", deviceId, e.getMessage());
                                recordingStarted = true; // 防止重复尝试
                            }
                        }
                        
                        // 执行帧抓取回调
                        if (onFrameGrabbed != null) {
                            onFrameGrabbed.run();
                        }

                        // 发送帧到WebSocket
                        if (!webSocketSessions.isEmpty()) {
                            sendFrameToWebSocket(frame, deviceId);
                        }
                        
                        // 录制帧到MP4文件
                        if (mp4RecordingEnabled) {
                            recordFrameToMp4(frame, deviceId);
                        }

                        // 计算处理时间
                        frameProcessTime = System.currentTimeMillis() - frameStartTime;

                        // FPS 诊断日志 - 每5秒打印一次
                        if (System.currentTimeMillis() - fpsReportTime > 5000) {
                            double fps = frameCount / ((System.currentTimeMillis() - fpsReportTime) / 1000.0);
                            log.info("Camera FPS for device {}: {}, Avg. frame process time: {}ms",
                                    deviceId, String.format("%.2f", fps),
                                    frameCount > 0 ? frameProcessTime / frameCount : 0);
                            frameCount = 0;
                            fpsReportTime = System.currentTimeMillis();
                        }

                        if (System.currentTimeMillis() - lastErrorTime > ERROR_RESET_INTERVAL * 1000) {
                            errorCount = 0;
                        }
                    } else {
                        // 给CPU一点喘息的机会
                        Thread.sleep(1);
                    }
                } catch (Exception e) {
                    errorCount++;
                    lastErrorTime = System.currentTimeMillis();
                    log.warn("Error grabbing frame for device {}: {}", deviceId, e.getMessage());

                    if (errorCount >= MAX_ERRORS) {
                        reconnectStream(grabber, streamUrl, deviceId);
                        errorCount = 0;
                    }

                    try {
                        Thread.sleep(100); // 错误时短暂休眠
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
            log.info("Frame grabber thread stopped for device: {}", deviceId);
        });

        deviceThread.setName("CameraFrameGrabber-" + deviceId);
        deviceThreads.put(deviceId, deviceThread);
        deviceThread.start();
    }

    /**
     * 停止特定设备的流监控
     * @param deviceId 设备ID
     */
    public void stopStreamMonitor(String deviceId) {
        AtomicBoolean isRunning = deviceRunningFlags.get(deviceId);
        if (isRunning != null) {
            isRunning.set(false);
            deviceRunningFlags.remove(deviceId);

            // 等待线程结束
            Thread deviceThread = deviceThreads.get(deviceId);
            if (deviceThread != null) {
                try {
                    deviceThread.join(3000); // 等待最多3秒
                    if (deviceThread.isAlive()) {
                        deviceThread.interrupt();
                        log.warn("Had to interrupt thread for device: {}", deviceId);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("Interrupted while waiting for device thread to stop: {}", deviceId);
                }
                deviceThreads.remove(deviceId);
            }

            // 清理设备相关的计数器
            deviceFrameCounter.remove(deviceId);

            // 停止MP4录制
            stopRecording(deviceId);

            log.info("Stopped stream monitor for device: {}", deviceId);
        }
    }

    /**
     * 停止所有设备的流监控
     */
    public void stopAll() {
        log.info("Stopping all camera streams...");

        // 停止所有设备
        deviceRunningFlags.forEach((deviceId, flag) -> {
            flag.set(false);
            log.info("Stopping camera stream for device: {}", deviceId);
        });

        // 等待所有线程结束
        deviceThreads.forEach((deviceId, thread) -> {
            try {
                thread.join(3000);
                if (thread.isAlive()) {
                    thread.interrupt();
                    log.warn("Had to interrupt camera thread for device: {}", deviceId);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Interrupted while stopping camera thread for device: {}", deviceId);
            }
        });

        // 清理所有状态
        deviceRunningFlags.clear();
        deviceThreads.clear();
        deviceFrameCounter.clear();

        log.info("All camera streams stopped");
    }

    /**
     * 检查设备是否正在运行
     * @param deviceId 设备ID
     * @return 是否正在运行
     */
    public boolean isDeviceRunning(String deviceId) {
        AtomicBoolean flag = deviceRunningFlags.get(deviceId);
        return flag != null && flag.get();
    }

    /**
     * 获取当前运行的设备列表
     * @return 运行中的设备ID集合
     */
    public java.util.Set<String> getRunningDevices() {
        return new java.util.HashSet<>(deviceRunningFlags.keySet());
    }

    // MP4录制控制方法

    /**
     * 启用或禁用MP4录制功能
     * @param enabled 是否启用
     */
    public void setMp4RecordingEnabled(boolean enabled) {
        this.mp4RecordingEnabled = enabled;
        log.info("MP4 recording enabled: {}", enabled);

        if (!enabled) {
            // 如果禁用，停止所有设备的录制
            stopAllRecording();
        }
    }

    /**
     * 检查MP4录制是否启用
     * @return 是否启用
     */
    public boolean isMp4RecordingEnabled() {
        return mp4RecordingEnabled;
    }

    /**
     * 启动特定设备的MP4录制
     * @param deviceId 设备ID
     * @param width 视频宽度
     * @param height 视频高度
     * @param frameRate 帧率
     */
    public void startRecording(String deviceId, int width, int height, double frameRate) {
        if (!mp4RecordingEnabled) {
            log.warn("MP4 recording is disabled, cannot start recording for device: {}", deviceId);
            return;
        }

        try {
            // 停止现有录制（如果有的话）
            stopRecording(deviceId);

            // 确保存储目录存在
            Path storageDir = Paths.get(mp4StorageDirectory, "panoramic_videos", deviceId);
            if (!Files.exists(storageDir)) {
                Files.createDirectories(storageDir);
            }

            // 生成文件名
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = deviceId + "_" + timestamp + ".mp4";
            String filePath = storageDir.resolve(fileName).toString();

            // 创建录制器
            FFmpegFrameRecorder recorder = new FFmpegFrameRecorder(filePath, width, height);
            
            // 尝试配置录制器
            try {
                configureRecorder(recorder, frameRate);
                recorder.start();
            } catch (Exception configError) {
                log.warn("Failed with H.264 codec, trying fallback configuration for camera device {}: {}", 
                         deviceId, configError.getMessage());
                
                // 关闭当前录制器
                try {
                    recorder.close();
                } catch (Exception e) {
                    // 忽略关闭错误
                }
                
                // 创建新的录制器，使用备用配置
                recorder = new FFmpegFrameRecorder(filePath, width, height);
                configureRecorderFallback(recorder, frameRate);
                recorder.start();
            }

            // 存储录制器和状态
            deviceRecorders.put(deviceId, recorder);
            recordingStartTimes.put(deviceId, LocalDateTime.now());
            deviceRecordingFlags.put(deviceId, new AtomicBoolean(true));

            log.info("Started MP4 recording for device {}: {}", deviceId, filePath);
        } catch (Exception e) {
            log.error("Failed to start MP4 recording for device {}: {}", deviceId, e.getMessage(), e);
        }
    }

    /**
     * 停止特定设备的MP4录制
     * @param deviceId 设备ID
     */
    public void stopRecording(String deviceId) {
        FFmpegFrameRecorder recorder = deviceRecorders.remove(deviceId);
        if (recorder != null) {
            try {
                recorder.stop();
                recorder.close();
                log.info("Stopped MP4 recording for device: {}", deviceId);
            } catch (Exception e) {
                log.error("Error stopping MP4 recording for device {}: {}", deviceId, e.getMessage());
            }
        }

        recordingStartTimes.remove(deviceId);
        AtomicBoolean flag = deviceRecordingFlags.remove(deviceId);
        if (flag != null) {
            flag.set(false);
        }
    }

    /**
     * 停止所有设备的MP4录制
     */
    public void stopAllRecording() {
        log.info("Stopping all MP4 recordings...");
        deviceRecorders.keySet().forEach(this::stopRecording);
    }

    /**
     * 检查特定设备是否正在录制
     * @param deviceId 设备ID
     * @return 是否正在录制
     */
    public boolean isRecording(String deviceId) {
        AtomicBoolean flag = deviceRecordingFlags.get(deviceId);
        return flag != null && flag.get() && deviceRecorders.containsKey(deviceId);
    }

    /**
     * 获取所有正在录制的设备列表
     * @return 正在录制的设备ID集合
     */
    public java.util.Set<String> getRecordingDevices() {
        return new java.util.HashSet<>(deviceRecorders.keySet());
    }

    // 视频翻转控制方法

    /**
     * 设置视频帧翻转功能
     * @param enabled 是否启用翻转
     */
    public void setVideoFlipEnabled(boolean enabled) {
        this.videoFlipEnabled = enabled;
        log.info("Video flip enabled: {}", enabled);
    }

    /**
     * 设置视频翻转角度
     * @param degrees 翻转角度 (0, 90, 180, 270)
     */
    public void setVideoFlipDegrees(int degrees) {
        if (degrees == 0 || degrees == 90 || degrees == 180 || degrees == 270) {
            this.videoFlipDegrees = degrees;
            log.info("Video flip degrees set to: {}", degrees);
        } else {
            log.warn("Invalid flip degrees: {}. Valid values are: 0, 90, 180, 270", degrees);
        }
    }

    /**
     * 检查视频翻转是否启用
     * @return 是否启用翻转
     */
    public boolean isVideoFlipEnabled() {
        return videoFlipEnabled;
    }

    /**
     * 获取当前视频翻转角度
     * @return 翻转角度
     */
    public int getVideoFlipDegrees() {
        return videoFlipDegrees;
    }

    /**
     * 翻转图像
     * @param originalImage 原始图像
     * @param degrees 翻转角度
     * @return 翻转后的图像
     */
    private BufferedImage flipImage(BufferedImage originalImage, int degrees) {
        if (originalImage == null || degrees == 0) {
            return originalImage;
        }

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        
        BufferedImage flippedImage;
        Graphics2D g2d = null;
        
        try {
            // 根据旋转角度确定新图像尺寸
            if (degrees == 90 || degrees == 270) {
                // 90度或270度旋转需要交换宽高
                flippedImage = new BufferedImage(height, width, originalImage.getType());
            } else {
                // 180度旋转或其他角度保持原尺寸
                flippedImage = new BufferedImage(width, height, originalImage.getType());
            }
            
            g2d = flippedImage.createGraphics();
            
            // 设置渲染提示以提高质量
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // 创建变换矩阵
            AffineTransform transform = new AffineTransform();
            
            switch (degrees) {
                case 90:
                    // 90度顺时针旋转
                    transform.translate(height, 0);
                    transform.rotate(Math.toRadians(90));
                    break;
                case 180:
                    // 180度旋转
                    transform.translate(width, height);
                    transform.rotate(Math.toRadians(180));
                    break;
                case 270:
                    // 270度顺时针旋转（相当于90度逆时针）
                    transform.translate(0, width);
                    transform.rotate(Math.toRadians(270));
                    break;
                default:
                    log.warn("Unsupported flip degrees: {}, using original image", degrees);
                    return originalImage;
            }
            
            // 应用变换并绘制图像
            g2d.setTransform(transform);
            g2d.drawImage(originalImage, 0, 0, null);
            
            log.debug("Applied {}° flip to image: {}x{} -> {}x{}", 
                     degrees, width, height, flippedImage.getWidth(), flippedImage.getHeight());
            
            return flippedImage;
            
        } catch (Exception e) {
            log.error("Error flipping image by {} degrees: {}", degrees, e.getMessage());
            return originalImage; // 发生错误时返回原图像
        } finally {
            if (g2d != null) {
                g2d.dispose();
            }
        }
    }

        /**
     * 配置MP4录制器
     * @param recorder 录制器
     * @param frameRate 帧率
     */
    private void configureRecorder(FFmpegFrameRecorder recorder, double frameRate) {
        try {
            // 最简化的基本设置
            recorder.setFormat("mp4");
            recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);
            recorder.setFrameRate(frameRate);
            recorder.setPixelFormat(avutil.AV_PIX_FMT_YUV420P);
            
            // 使用固定比特率而不是CRF，避免参数冲突
            recorder.setVideoBitrate(2000000); // 2Mbps
            
            // 最基本的H.264设置
            recorder.setVideoOption("preset", "ultrafast"); // 最快编码
            
            // GOP设置（关键帧间隔）
            recorder.setGopSize((int)(frameRate)); // 1秒的GOP
            
            log.info("Configured MP4 recorder: {}x{} @ {}fps, bitrate: 2Mbps", 
                     recorder.getImageWidth(), recorder.getImageHeight(), frameRate);
        } catch (Exception e) {
            log.error("Error configuring MP4 recorder: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to configure MP4 recorder", e);
                }
    }
    
    /**
     * 备用录制器配置（使用更兼容的设置）
     * @param recorder 录制器
     * @param frameRate 帧率
     */
    private void configureRecorderFallback(FFmpegFrameRecorder recorder, double frameRate) {
        try {
            // 使用AVI格式作为备用，更简单的配置
            recorder.setFormat("avi");
            recorder.setVideoCodec(avcodec.AV_CODEC_ID_MJPEG); // 使用MJPEG编码器
            recorder.setFrameRate(frameRate);
            recorder.setPixelFormat(avutil.AV_PIX_FMT_YUVJ420P);
            recorder.setVideoBitrate(3000000); // 3Mbps for MJPEG
            
            log.info("Configured fallback AVI recorder: {}x{} @ {}fps (MJPEG)", 
                     recorder.getImageWidth(), recorder.getImageHeight(), frameRate);
        } catch (Exception e) {
            log.error("Error configuring fallback recorder: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to configure fallback recorder", e);
        }
    }
    
    /**
     * 录制帧到MP4文件
     * @param frame 视频帧
     * @param deviceId 设备ID
     */
    private void recordFrameToMp4(Frame frame, String deviceId) {
        if (!mp4RecordingEnabled || frame == null || frame.image == null) {
            return;
        }
        
        FFmpegFrameRecorder recorder = deviceRecorders.get(deviceId);
        AtomicBoolean recordingFlag = deviceRecordingFlags.get(deviceId);
        
        if (recorder == null || recordingFlag == null || !recordingFlag.get()) {
            return;
        }
        
        OpenCVFrameConverter.ToMat converterToMat = null;
        Mat mat = null;
        Frame convertedFrame = null;
        
        try {
            // 检查是否需要分段
            LocalDateTime startTime = recordingStartTimes.get(deviceId);
            if (startTime != null && LocalDateTime.now().isAfter(startTime.plusSeconds(mp4SegmentDuration))) {
                // 重新开始录制（分段）
                int width = recorder.getImageWidth();
                int height = recorder.getImageHeight();
                double frameRate = recorder.getFrameRate();
                
                stopRecording(deviceId);
                startRecording(deviceId, width, height, frameRate);
                
                // 重新获取录制器
                recorder = deviceRecorders.get(deviceId);
                if (recorder == null) {
                    return;
                }
            }
            
            // 颜色空间转换：BGR -> YUV420P
            converterToMat = new OpenCVFrameConverter.ToMat();
            mat = converterToMat.convert(frame);
            
            if (mat != null && !mat.isNull()) {
                // 转换回Frame，OpenCV会自动处理颜色空间
                convertedFrame = converterToMat.convert(mat);
                
                if (convertedFrame != null && convertedFrame.image != null) {
                    // 设置时间戳
                    long timestamp = System.currentTimeMillis() * 1000; // 微秒
                    convertedFrame.timestamp = timestamp;
                    
                    // 录制转换后的帧
                    recorder.record(convertedFrame);
                } else {
                    log.warn("Failed to convert frame for recording, device: {}", deviceId);
                }
            } else {
                log.warn("Failed to convert frame to Mat for recording, device: {}", deviceId);
            }
            
        } catch (Exception e) {
            log.error("Error recording frame to MP4 for device {}: {}", deviceId, e.getMessage());
            // 录制错误时停止该设备的录制
            stopRecording(deviceId);
        } finally {
            // 清理资源
            try {
                if (mat != null && !mat.isNull()) {
                    mat.close();
                }
                if (convertedFrame != null && convertedFrame.image != null) {
                    convertedFrame.image = null;
                }
            } catch (Exception e) {
                log.debug("Error cleaning up recording resources: {}", e.getMessage());
            }
        }
    }

    // 重新连接流 - 添加设备ID参数用于日志记录
    private void reconnectStream(FFmpegFrameGrabber grabber, String streamUrl, String deviceId) {
        int retryCount = 0;
        final int MAX_RETRIES = 3;

        while (retryCount < MAX_RETRIES) {
            try {
                log.info("Attempting to reconnect camera stream for device {}: {} (attempt {}/{})",
                        deviceId, streamUrl, retryCount + 1, MAX_RETRIES);

                grabber.stop();
                grabber.close();

                Thread.sleep(1000);

                grabber = new FFmpegFrameGrabber(streamUrl);
                configureGrabber(grabber);
                grabber.start();

                log.info("Successfully reconnected camera stream for device {}: {}", deviceId, streamUrl);
                return;
            } catch (Exception e) {
                retryCount++;
                log.error("Failed to reconnect camera stream for device {} (attempt {}/{}): {}",
                        deviceId, retryCount, MAX_RETRIES, e.getMessage());
                try {
                    Thread.sleep(2000 * retryCount);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
        log.error("Failed to reconnect camera stream for device {} after {} attempts", deviceId, MAX_RETRIES);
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

                // 应用视频翻转
                if (videoFlipEnabled && videoFlipDegrees != 0) {
                    image = flipImage(image, videoFlipDegrees);
                }

                rgbImage = new BufferedImage(
                        image.getWidth(),
                        image.getHeight(),
                        BufferedImage.TYPE_3BYTE_BGR
                );
                rgbImage.getGraphics().drawImage(image, 0, 0, null);
                rgbImage.getGraphics().dispose();
            } catch (Exception e) {
                log.error("Error resizing/flipping image: {}", e.getMessage());
                // 如果调整大小或翻转失败，继续使用原图像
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

                // 保存视频帧到文件
//                if (videoStorageEnabled) {
//                    saveFrameToFile(deviceId, imageBytes, currentTimestamp);
//                }

            } catch (Exception e) {
                log.error("Error encoding image: {}", e.getMessage(), e);
            }
        } catch (Exception e) {
            log.error("Frame conversion error: {}", e.getMessage() != null ? e.getMessage() : e.getClass().getName(), e);
        } finally {
            cleanupResources(writer, ios, baos, mat, bgrFrame, image, rgbImage);
        }
    }

    /**
     * 保存视频帧到文件系统
     * @param deviceId 设备ID
     * @param imageBytes 图像数据
     * @param timestamp 时间戳
     */
    private void saveFrameToFile(String deviceId, byte[] imageBytes, long timestamp) {
        // 获取当前设备的帧计数，如果不存在则初始化为0
        int frameCount = deviceFrameCounter.getOrDefault(deviceId, 0);
        deviceFrameCounter.put(deviceId, frameCount + 1);

        // 根据存储间隔决定是否保存此帧
        if (frameCount % videoFrameStorageInterval != 0) {
            return;
        }

        try {
            // 确保存储目录存在
            Path storageDir = Paths.get(videoStorageDirectory, "panoramic_frames", deviceId);
            if (!Files.exists(storageDir)) {
                Files.createDirectories(storageDir);
            }

            // 生成文件名：设备ID_时间戳.jpg
            String timeString = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
            String fileName = deviceId + "_" + timeString + ".jpg";
            String fullPath = storageDir.resolve(fileName).toString();

            // 保存图像数据到文件
            try (FileOutputStream fos = new FileOutputStream(fullPath)) {
                fos.write(imageBytes);
            }

            log.debug("Saved panoramic video frame to file: {}", fullPath);
        } catch (IOException e) {
            log.error("Failed to save panoramic video frame to file: {}", e.getMessage(), e);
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
        log.info("Shutting down CameraStreamService...");

        // 停止所有设备的流
        stopAll();

        // 停止所有MP4录制
        stopAllRecording();

        // 清理WebSocket会话
        synchronized (webSocketSessions) {
            webSocketSessions.clear();
        }

        // 清理设备状态映射
        deviceRunningFlags.clear();
        deviceThreads.clear();
        deviceFrameCounter.clear();
        deviceRecorders.clear();
        recordingStartTimes.clear();
        deviceRecordingFlags.clear();

        log.info("CameraStreamService shutdown completed");
    }
}
