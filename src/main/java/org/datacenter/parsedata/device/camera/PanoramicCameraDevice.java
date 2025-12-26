package org.datacenter.parsedata.device.camera;

import lombok.extern.slf4j.Slf4j;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.datacenter.parsedata.device.AbstractDevice;
import org.datacenter.parsedata.device.DeviceType;
import org.datacenter.parsedata.device.DeviceStatus;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.datacenter.parsedata.udp.UdpData;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.web.socket.WebSocketSession;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicBoolean;
import org.datacenter.parsedata.device.camera.service.CameraStreamService;

/**
 * @author : [dou427]
 * @description : 全景摄像头推流业务实现以及状态属性转发
 */

@Slf4j
public class PanoramicCameraDevice extends AbstractDevice {
    private final String mainStreamUrl;
    private final DataForwardStrategy dataForwardStrategy;
    private final CameraStreamService cameraStreamService;
    private FFmpegFrameGrabber mainStreamGrabber;
    private final AtomicBoolean isRunning = new AtomicBoolean(false);
    
    // 添加帧计数器
    private long mainStreamFrameCount = 0;
    private LocalDateTime lastFrameTime = LocalDateTime.now();

    public PanoramicCameraDevice(String deviceId,
                                 String deviceName,
                                 String ipAddress,
                                 int port,
                                 String mainStreamUrl,
                                 CameraStreamService cameraStreamService,
                                 DataForwardStrategy dataForwardStrategy) {
        super(deviceId, deviceName, DeviceType.CAMERA, ipAddress, port, "RTSP");
        this.mainStreamUrl = mainStreamUrl;
        this.cameraStreamService = cameraStreamService;
        this.dataForwardStrategy = dataForwardStrategy;
    }
    //连接到摄像机的 RTSP 流，并启动帧抓取和状态监控线程。
    @Override
    public void connect() {
        try {
            log.info("Connecting to camera streams - Main: {}", mainStreamUrl);

            if (mainStreamUrl != null && !mainStreamUrl.isEmpty()) {
                // 使用 CameraStreamService 初始化和配置 grabber
                mainStreamGrabber = cameraStreamService.initializeGrabber(mainStreamUrl);
                isRunning.set(true);
                setStatus(DeviceStatus.ONLINE);

                // 启动帧抓取，使用回调更新计数器和时间戳
                cameraStreamService.startFrameGrabber(
                    getDeviceId(),
                    mainStreamGrabber,
                    mainStreamUrl,
                    () -> {
                        mainStreamFrameCount++;
                        lastFrameTime = LocalDateTime.now();
                    }
                );

                // 启动状态监控
                startStreamMonitor();
            } else {
                log.warn("Main stream URL is empty for device: {}", getDeviceId());
                setStatus(DeviceStatus.ERROR);
            }

            log.info("Camera device {} connected successfully", getDeviceId());
        } catch (Exception e) {
            log.error("Failed to connect camera device {}: {}", getDeviceId(), e.getMessage(), e);
            setStatus(DeviceStatus.ERROR);
        }
    }

    //启动一个线程来定期更新和转发流的状态信息。
    private void startStreamMonitor() {
        new Thread(() -> {
            while (isRunning.get()) {
                try {
                    updateAndForwardStreamData();
                    Thread.sleep(10000);
                } catch (Exception e) {
                    log.error("Error monitoring camera streams: {}", e.getMessage());
                }
            }
        }, "CameraMonitor-" + getDeviceId()).start();
    }
    //更新设备的状态信息，并通过 DataForwardStrategy 策略对象转发这些信息
    private void updateAndForwardStreamData() {
        PanoramicCameraData data = new PanoramicCameraData();
        data.setDeviceId(getDeviceId());
        data.setTimestamp(LocalDateTime.now());
        data.setStatus(getStatus());
        data.setLastFrameTime(lastFrameTime);

        // 主码流信息
        data.setMainStreamUrl(mainStreamUrl);
        data.setMainStreamStatus(isStreamActive(mainStreamGrabber));
        data.setMainStreamFrameCount(mainStreamFrameCount);

        if (mainStreamGrabber != null) {
            try {
                data.setMainStreamResolution(
                        mainStreamGrabber.getImageWidth() + "x" + mainStreamGrabber.getImageHeight()
                );
                data.setMainStreamFps((int) mainStreamGrabber.getVideoFrameRate());
                data.setMainStreamCodec(mainStreamGrabber.getVideoCodecName());
            } catch (Exception e) {
                log.warn("Error getting main stream parameters: {}", e.getMessage());
            }
        }

        

        // 封装并转发数据
        ObjectNode jsonData = PanoramicCameraDataWrapper.wrapCameraData(data);
        if (jsonData != null) {
            dataForwardStrategy.forward(jsonData);
        } else {
            log.error("Failed to wrap camera data to JSON");
        }
    }
    //检查指定的流是否活跃。
    private boolean isStreamActive(FFmpegFrameGrabber grabber) {
        if (grabber == null) return false;
        try {
            // 通过检查最后一帧时间来判断流是否活跃
            return LocalDateTime.now().minusSeconds(5).isBefore(lastFrameTime);
        } catch (Exception e) {
            log.warn("Error checking stream status for device {}: {}",
                    getDeviceId(), e.getMessage());
            return false;
        }
    }
    //断开与摄像机的连接，并清理资源。
    @Override
    public void disconnect() {
        log.info("Disconnecting camera device {}", getDeviceId());
        isRunning.set(false);

        try {
            // 停止特定设备的流监控
            cameraStreamService.stopStreamMonitor(getDeviceId());
            
            if (mainStreamGrabber != null) {
                mainStreamGrabber.close();
                mainStreamGrabber = null;
            }
            setStatus(DeviceStatus.OFFLINE);
        } catch (Exception e) {
            log.error("Error disconnecting camera device {}: {}", getDeviceId(), e.getMessage());
        }
    }
    //处理 UDP 数据（对于摄像机设备，此方法为空实现）。
    @Override
    public void handleData(UdpData data, String deviceId) {
        // 摄像头设备不处理UDP数据
    }

    @Override
    protected boolean checkConnection() {
        boolean mainStreamActive = mainStreamGrabber == null || isStreamActive(mainStreamGrabber);
        boolean deviceRunning = cameraStreamService.isDeviceRunning(getDeviceId());
       
        return isRunning.get() && mainStreamActive && deviceRunning;
    }
    // 添加WebSocket会话管理方法
    public void addWebSocketSession(String sessionId, WebSocketSession session) {
        cameraStreamService.addWebSocketSession(sessionId, session, "main");
    }
    
    public void removeWebSocketSession(String sessionId) {
        cameraStreamService.removeWebSocketSession(sessionId);
    }
    
    // 设备独立控制方法
    public boolean isStreamRunning() {
        return cameraStreamService.isDeviceRunning(getDeviceId());
    }
    
    public void stopStream() {
        log.info("Stopping stream for camera device {}", getDeviceId());
        isRunning.set(false);
        cameraStreamService.stopStreamMonitor(getDeviceId());
        setStatus(DeviceStatus.OFFLINE);
    }
    
    public void restartStream() {
        log.info("Restarting stream for camera device {}", getDeviceId());
        if (isStreamRunning()) {
            stopStream();
            try {
                Thread.sleep(1000); // 短暂等待
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        connect(); // 重新连接
    }
} 