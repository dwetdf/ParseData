package org.datacenter.parsedata.device.photoelectric;

import lombok.extern.slf4j.Slf4j;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.datacenter.parsedata.device.AbstractDevice;
import org.datacenter.parsedata.device.DeviceStatus;
import org.datacenter.parsedata.device.DeviceType;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.datacenter.parsedata.udp.UdpData;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.web.socket.WebSocketSession;


import org.datacenter.parsedata.device.photoelectric.service.VideoStreamService;
import org.datacenter.parsedata.device.photoelectric.service.DeviceControlService;
import org.datacenter.parsedata.device.photoelectric.service.DataProcessingService;

/**
 * @author : [dou427]
 * @description : 光电设备推流及数据解析转发，控制指令发送业务实现
 */
@Slf4j
public class PhotoelectricDevice extends AbstractDevice {
    private final String visibleLightUrl;
    private FFmpegFrameGrabber visibleLightGrabber;
    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    // 注入服务
    private final VideoStreamService videoStreamService;
    private final DeviceControlService deviceControlService;
    private final DataProcessingService dataProcessingService;


    private final DataForwardStrategy dataForwardStrategy;

    private final AtomicLong visibleLightFrameCount = new AtomicLong(0);

    private final ConcurrentHashMap<String, WebSocketSession> webSocketSessions = new ConcurrentHashMap<>();

    private boolean isAutoMode;  // 添加工作模式字段



    public PhotoelectricDevice(
            String deviceId,
            String deviceName,
            String ipAddress,
            int port,
            String visibleLightUrl,
            VideoStreamService videoStreamService,
            DeviceControlService deviceControlService,
            DataProcessingService dataProcessingService,
            DataForwardStrategy dataForwardStrategy) {
        super(deviceId, deviceName, DeviceType.PHOTOELECTRIC, ipAddress, port, "UDP");
        this.visibleLightUrl = visibleLightUrl;
        this.videoStreamService = videoStreamService;
        this.deviceControlService = deviceControlService;
        this.dataProcessingService = dataProcessingService;
        this.dataForwardStrategy = dataForwardStrategy;

        // 初始化数据处理服务
        this.dataProcessingService.initialize(deviceId, visibleLightUrl, visibleLightGrabber);
    }

    @Override
    public void connect() {
        try {
            log.info("Connecting to photoelectric device {} at {}", getDeviceId(), visibleLightUrl);

            if (visibleLightUrl != null && !visibleLightUrl.isEmpty()) {
                visibleLightGrabber = new FFmpegFrameGrabber(visibleLightUrl);
                videoStreamService.configureGrabber(visibleLightGrabber);
                visibleLightGrabber.start();
                isRunning.set(true);
                videoStreamService.startStreamMonitor(getDeviceId(), visibleLightGrabber);
            }

            status = DeviceStatus.ONLINE;
            log.info("PhotoelectricDevice {} connected successfully", getDeviceId());
        } catch (Exception e) {
            status = DeviceStatus.ERROR;
            log.error("Failed to connect PhotoelectricDevice {}: {}", getDeviceId(), e.getMessage());
        }
    }

    @Override
    public void disconnect() {
        try {
            isRunning.set(false);
            videoStreamService.stopStreamMonitor(getDeviceId());

            if (visibleLightGrabber != null) {
                visibleLightGrabber.stop();
                visibleLightGrabber.release();
            }
            status = DeviceStatus.OFFLINE;
            log.info("PhotoelectricDevice {} disconnected", getDeviceId());
        } catch (Exception e) {
            status = DeviceStatus.ERROR;
            log.error("Error disconnecting PhotoelectricDevice {}: {}", getDeviceId(), e.getMessage());
        }
    }

    @Override
    public void handleData(UdpData data, String deviceId) {
        try {
            log.debug("Starting handleData for device: {} (received deviceId: {})", getDeviceId(), deviceId);

            // 验证设备ID匹配
            if (!deviceId.equals(getDeviceId())) {
                log.warn("Device ID mismatch - expected: {}, received: {}", getDeviceId(), deviceId);
            }

            // 确保使用正确的设备ID进行数据处理
            UdpData processData = UdpData.builder()
                    .deviceId(deviceId)  // 使用原始deviceId
                    .protocol(data.getProtocol())
                    .data(data.getData())
                    .build();

            // 处理数据时传入原始deviceId
            dataProcessingService.handleData(processData, deviceId);

            log.debug("Completed handleData for device: {}", deviceId);
        } catch (Exception e) {
            log.error("Error handling data for device {}: {}", deviceId, e.getMessage(), e);
        }
    }



    // WebSocket 会话管理
    public void addWebSocketSession(String sessionId, WebSocketSession session) {
        videoStreamService.addWebSocketSession(sessionId, session);
    }

    public void removeWebSocketSession(String sessionId) {
        videoStreamService.removeWebSocketSession(sessionId);
    }


    @Override
    protected boolean checkConnection() {
        try {
            if (visibleLightGrabber != null) {
                Frame frame = visibleLightGrabber.grab();
                if (frame != null) {
                    dataProcessingService.incrementFrameCount();
                    return true;
                }
            }
            log.warn("Stream check failed for device {}", getDeviceId());
            reconnect();
            return false;
        } catch (Exception e) {
            log.error("Error checking connection: {}", e.getMessage());
            return false;
        }
    }

    private void reconnect() {
        log.info("Attempting to reconnect PhotoelectricDevice {}", getDeviceId());
        disconnect();
        connect();
    }


    // 设备控制方法

    // 设置目标参数
    public void setTargetParameters(int distance, double azimuth, double pitch) {
        try {
            deviceControlService.setTargetParameters(getDeviceId(), getIpAddress(), getPort(),
                    distance, azimuth, pitch);
            log.debug("Target parameters set for device {}: distance={}, azimuth={}, pitch={}",
                    getDeviceId(), distance, azimuth, pitch);
        } catch (Exception e) {
            log.error("Failed to set target parameters for device {}: {}", getDeviceId(), e.getMessage());
            throw e;
        }
    }

    // 设置修正量
    public void setCorrections(double azimuthCorrection, double pitchCorrection) {
        deviceControlService.setCorrections(
            getDeviceId(),
            getIpAddress(),
            getPort(),
            azimuthCorrection,
            pitchCorrection
        );
    }
// 设置航向参数
    public void setNavigationParameters(double angle, int number) {
        try {
            deviceControlService.setNavigationParameters(getDeviceId(), getIpAddress(), getPort(), angle, number);
            log.debug("Navigation parameters set for device {}: angle={}, number={}",
                    getDeviceId(), angle, number);
        } catch (Exception e) {
            log.error("Failed to set navigation parameters for device {}: {}", getDeviceId(), e.getMessage());
            throw new RuntimeException("Navigation parameters setting failed", e);
        }
    }
    // 伺服控制
    public void controlServo(boolean isOn) {
        try {
            deviceControlService.controlServo(getDeviceId(), getIpAddress(), getPort(), isOn);
            log.debug("Servo control set for device {}: isOn={}", getDeviceId(), isOn);
        } catch (Exception e) {
            log.error("Failed to control servo for device {}: {}", getDeviceId(), e.getMessage());
            throw e;
        }
    }

    // 工作模式控制
    public void setWorkMode(boolean isAuto) {
        deviceControlService.setWorkMode(getDeviceId(), getIpAddress(), getPort(), isAuto);
    }
    // 红外电源控制
    public void setIRPower(boolean isOn) {
        deviceControlService.setIRPower(getDeviceId(), getIpAddress(), getPort(), isOn);
    }

    // 激光电源控制
    public void setLaserPower(boolean isOn) {
        deviceControlService.setLaserPower(getDeviceId(), getIpAddress(), getPort(), isOn);
    }

    // 激光能量设定
    public void setLaserEnergy(int type) {
        deviceControlService.setLaserEnergy(getDeviceId(), getIpAddress(), getPort(), type);
    }


    

    // 激光发射/停止控制
    public void launchOrStop(boolean isLaunch) {
        try {
            deviceControlService.launchOrStop(getDeviceId(), getIpAddress(), getPort(), isLaunch);
            log.debug("Laser launch control set for device {}: isLaunch={}", getDeviceId(), isLaunch);
        } catch (Exception e) {
            log.error("Failed to control laser launch for device {}: {}", getDeviceId(), e.getMessage());
            throw new RuntimeException("Laser launch control failed", e);
        }
    }

    public void setZeroPosition() {
        deviceControlService.setZeroPosition(getDeviceId(), getIpAddress(), getPort());
    }

    public void setTrackingMode(boolean isTracking) {
        deviceControlService.setTrackingMode(getDeviceId(), getIpAddress(), getPort(), isTracking);
    }

    public void setCaptureMode(boolean isCapture) {
        deviceControlService.setCaptureMode(getDeviceId(), getIpAddress(), getPort(), isCapture);
    }

    public void setGuidanceMode(int targetDistance, double targetAzimuth, double targetElevation, int guidanceType) {
        deviceControlService.setGuidanceMode(getDeviceId(), getIpAddress(), getPort(),
                targetDistance, targetAzimuth, targetElevation, guidanceType);
    }

    public void cancelGuidanceMode() {
        deviceControlService.cancelGuidanceMode(getDeviceId(), getIpAddress(), getPort());
    }

    public void manipulate(int type, int pressType) {
        deviceControlService.manipulate(getDeviceId(), getIpAddress(), getPort(), type, pressType);
    }

    public void stopManipulate() {
        deviceControlService.stopManipulate(getDeviceId());
    }

    public void setChannel(boolean isTV) {
        deviceControlService.setChannel(getDeviceId(), getIpAddress(), getPort(), isTV);
    }

    public void setTargetPolarity(boolean isBlack) {
        deviceControlService.setTargetPolarity(getDeviceId(), getIpAddress(), getPort(), isBlack);
    }

    public void setIRPolarity(boolean isWhite) {
        deviceControlService.setIRPolarity(getDeviceId(), getIpAddress(), getPort(), isWhite);
    }
    
    // 变焦控制
    public void setZoom(String command) {
        try {
            deviceControlService.setZoom(getDeviceId(), getIpAddress(), getPort(), command);
            log.debug("Zoom control set for device {}: command={}", getDeviceId(), command);
        } catch (Exception e) {
            log.error("Failed to set zoom for device {}: {}", getDeviceId(), e.getMessage());
            throw new RuntimeException("Zoom control setting failed", e);
        }
    }
} 