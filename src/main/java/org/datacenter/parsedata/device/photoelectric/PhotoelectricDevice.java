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
import org.datacenter.parsedata.device.photoelectric.service.DeviceControlServiceV2;
import org.datacenter.parsedata.device.photoelectric.service.DataProcessingService;
import org.datacenter.parsedata.device.photoelectric.service.DataProcessingServiceV2;

/**
 * @author : [dou427]
 * @description : 光电设备推流及数据解析转发，控制指令发送业务实现
 */
@Slf4j
public class PhotoelectricDevice extends AbstractDevice {
    private final String visibleLightUrl;
    private FFmpegFrameGrabber visibleLightGrabber;
    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    private final DeviceControlService deviceControlService;
    private final DeviceControlServiceV2 deviceControlServiceV2;
    private final DataProcessingService dataProcessingService;
    private final DataProcessingServiceV2 dataProcessingServiceV2;
    private final VideoStreamService videoStreamService;

    private final DataForwardStrategy dataForwardStrategy;

    private final AtomicLong visibleLightFrameCount = new AtomicLong(0);

    private final ConcurrentHashMap<String, WebSocketSession> webSocketSessions = new ConcurrentHashMap<>();

    private boolean isAutoMode;  // 添加工作模式字段

    PhotoelectricData photoData;

    public PhotoelectricDevice(
            String deviceId,
            String deviceName,
            String ipAddress,
            int port,
            String protocolType,
            String visibleLightUrl,
            DeviceControlService deviceControlService,
            DeviceControlServiceV2 deviceControlServiceV2,
            DataProcessingService dataProcessingService,
            DataProcessingServiceV2 dataProcessingServiceV2,
            VideoStreamService videoStreamService,
            DataForwardStrategy dataForwardStrategy) {
        super(deviceId, deviceName, DeviceType.PHOTOELECTRIC, ipAddress, port, protocolType);
        this.visibleLightUrl = visibleLightUrl;
        this.deviceControlService = deviceControlService;
        this.deviceControlServiceV2 = deviceControlServiceV2;
        this.dataProcessingService = dataProcessingService;
        this.dataProcessingServiceV2 = dataProcessingServiceV2;
        this.videoStreamService = videoStreamService;
        this.dataForwardStrategy = dataForwardStrategy;
        
        // 打印协议类型参数
        log.info("PhotoelectricDevice created: deviceId={}, protocolType={}", deviceId, protocolType);

        // 初始化数据处理服务
        this.dataProcessingService.initialize(deviceId, visibleLightUrl, visibleLightGrabber);
        this.dataProcessingServiceV2.initialize(deviceId, visibleLightUrl, visibleLightGrabber);
    }

    @Override
    public void connect() {
        try {
            log.info("Connecting to photoelectric device {} at {}", getDeviceId(), visibleLightUrl);

            // 检查webrtc-streamer是否正在运行
            if (videoStreamService.isRunning()) {
                log.info("webrtc-streamer is running for device {}", getDeviceId());
                log.info("WebRTC stream will be available at webrtc-streamer service");
            } else {
                log.warn("webrtc-streamer is not running for device {}", getDeviceId());
                // 尝试启动webrtc-streamer
                videoStreamService.startWebRTCStreamer();
            }

            deviceControlService.ensureContinuousSending(getDeviceId(),getIpAddress(),0x2000);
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
            log.debug("Starting handleData for device: {} (received deviceId: {}) using protocolType: {}", 
                getDeviceId(), deviceId, getProtocolType());

            // 验证设备ID匹配
            if (!deviceId.equals(getDeviceId())) {
                log.warn("Device ID mismatch - expected: {}, received: {}", getDeviceId(), deviceId);
            }

            // 根据协议类型选择不同的数据处理方式
            switch (getProtocolType()) {
                case "UDP-V1":
                case "UDP":  // 兼容原有配置
                    handleV1Protocol(data, deviceId);
                    break;
                case "UDP-V2":
                    handleV2Protocol(data, deviceId);
                    break;
                default:
                    log.warn("Unknown protocol type: {}, using default V1 processing", getProtocolType());
                    handleV1Protocol(data, deviceId);
                    break;
            }

            log.debug("Completed handleData for device: {} using protocol: {}", deviceId, getProtocolType());
        } catch (Exception e) {
            log.error("Error handling data for device {}: {}", deviceId, e.getMessage(), e);
        }
    }
    
    /**
     * 处理UDP-V1协议数据（原有处理逻辑）
     */
    private void handleV1Protocol(UdpData data, String deviceId) {
        try {
            log.debug("Processing UDP-V1 protocol data for device: {}", deviceId);
            
            // 确保使用正确的设备ID进行数据处理
            UdpData processData = UdpData.builder()
                    .deviceId(deviceId)  // 使用原始deviceId
                    .protocol(data.getProtocol())
                    .data(data.getData())
                    .build();

            // 使用原有的数据处理服务
            photoData = dataProcessingService.handleDataWithReturn(processData, deviceId);
            
            log.debug("UDP-V1 protocol data processed successfully for device: {}", deviceId);
        } catch (Exception e) {
            log.error("Error processing UDP-V1 protocol data for device {}: {}", deviceId, e.getMessage());
        }
    }
    

    
    /**
     * 处理UDP-V2协议数据（新型设备处理逻辑）
     */
    private void handleV2Protocol(UdpData data, String deviceId) {
        try {
            log.debug("Processing UDP-V2 protocol data for device: {}", deviceId);
            
            // 确保使用正确的设备ID进行数据处理
            UdpData processData = UdpData.builder()
                    .deviceId(deviceId)  // 使用原始deviceId
                    .protocol(data.getProtocol())
                    .data(data.getData())
                    .build();

            // 使用V2数据处理服务（使用兼容方法）
            photoData = dataProcessingServiceV2.handleDataWithReturn(processData, deviceId);
            
            if (photoData != null) {
                log.debug("UDP-V2 protocol data processed successfully for device: {}", deviceId);
            } else {
                log.warn("V2 protocol data processing returned null for device: {}, fallback to V1 protocol", deviceId);
                // 处理失败时降级到V1处理
                handleV1Protocol(data, deviceId);
            }
            
        } catch (Exception e) {
            log.error("Error processing UDP-V2 protocol data for device {}: {}", deviceId, e.getMessage());
            // 发生错误时降级到V1处理
            log.info("Falling back to UDP-V1 processing for device: {}", deviceId);
            handleV1Protocol(data, deviceId);
        }
    }
    




    // WebSocket 会话管理
//    public void addWebSocketSession(String sessionId, WebSocketSession session) {
//        videoStreamService.addWebSocketSession(sessionId, session);
//    }
//
//    public void removeWebSocketSession(String sessionId) {
//        videoStreamService.removeWebSocketSession(sessionId);
//    }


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
    // 设备初始化（找北）
    public void initNorth(int azimuthdeflection) {
        try {
            // 根据协议类型选择不同的控制方式
            if("UDP-V2".equals(getProtocolType())) {
                // V2协议使用新的控制服务
                log.info("Using V2 protocol for initNorth on device {}", getDeviceId());
                deviceControlServiceV2.initNorth(getDeviceId(), getIpAddress(), getPort(), azimuthdeflection);
            } else {
                // V1协议使用原有的控制服务
                log.info("Using V1 protocol for initNorth on device {}", getDeviceId());
                deviceControlService.initNorth(getDeviceId(), getIpAddress(), getPort(), azimuthdeflection);
            }
        } catch (Exception e) {
            log.error("Failed to init for device {}: {}", getDeviceId(), e.getMessage());
            throw e;
        }
    }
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
            // 根据协议类型选择不同的控制方式
            if("UDP-V2".equals(getProtocolType())) {
                // V2协议使用新的控制服务
                log.info("Using V2 protocol for initNorth on device {}", getDeviceId());
                if(isOn){
                    deviceControlServiceV2.servoOn(getDeviceId(), getIpAddress(), getPort());
                }else{
                    deviceControlServiceV2.servoOff(getDeviceId(), getIpAddress(), getPort());
                }
            } else {
                // V1协议使用原有的控制服务
                deviceControlService.controlServo(getDeviceId(), getIpAddress(), getPort(), isOn);
                log.debug("Servo control set for device {}: isOn={}", getDeviceId(), isOn);
            }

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
    //雷达引导
    public void setRadarGuidanceMode(int targetDistance, double targetAzimuth, double targetElevation) {
        deviceControlService.setRadarGuidanceMode(getDeviceId(), getIpAddress(), getPort(),
                targetDistance, targetAzimuth, targetElevation);
    }
    //融合引导
    public void setMixGuidanceMode(int targetDistance, double targetAzimuth, double targetElevation) {
        deviceControlService.setMixGuidanceMode(getDeviceId(), getIpAddress(), getPort(),
                targetDistance, targetAzimuth, targetElevation);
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

    /**
     * 获取当前设备的方位角和俯仰角数据
     * @return 包含方位角和俯仰角的数组 [azimuthAngle, pitchAngle]，如果数据为空或提取失败返回null
     */
    public double[] getAngleData() {
        try {
            if (photoData == null) {
                log.warn("PhotoData is null for device {}", getDeviceId());
                return null;
            }

            // 调用DataProcessingService的extractAngleData方法
            double[] angles = dataProcessingService.extractAngleData(photoData);

            if (angles != null) {
                log.debug("Successfully extracted angles for device {}: azimuth={}, pitch={}",
                    getDeviceId(), angles[0], angles[1]);
            } else {
                log.warn("Failed to extract angles from photoData for device {}", getDeviceId());
            }

            return angles;
        } catch (Exception e) {
            log.error("Error extracting angle data for device {}: {}", getDeviceId(), e.getMessage(), e);
            return null;
        }
    }

}
