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
import org.datacenter.parsedata.device.photoelectric.parser.data.*;

import org.datacenter.parsedata.device.photoelectric.service.VideoStreamService;
import org.datacenter.parsedata.device.photoelectric.service.DeviceControlService;
import org.datacenter.parsedata.device.photoelectric.service.DataProcessingService;
import org.datacenter.parsedata.device.photoelectric.service.DeviceStatusService;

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
    private final DeviceStatusService deviceStatusService;

    private final DataForwardStrategy dataForwardStrategy;

    private final AtomicLong visibleLightFrameCount = new AtomicLong(0);

    private final ConcurrentHashMap<String, WebSocketSession> webSocketSessions = new ConcurrentHashMap<>();

    private boolean isAutoMode;  // 添加工作模式字段

    // 伺服状态
    private String servoMode;

    // 跟踪状态
    private TrackStatus trackingStatus;
    private String trackingChannel;
    private TrackAlgorithm trackingAlgorithm;

    // 设备电源和就绪状态
    private boolean servoPowerStatus;
    private boolean servoReadyStatus;
    private boolean gyroPowerStatus;
    private boolean gyroReadyStatus;
    private boolean cameraPowerStatus;
    private boolean cameraReadyStatus;
    private boolean laserPowerStatus;
    private boolean laserReadyStatus;

    // 测量数据
    private double laserDistance;
    private double azimuthAngle;
    private double pitchAngle;
    private double azimuthSpeed;
    private double pitchSpeed;
    private double azimuthError;
    private double pitchError;

    public PhotoelectricDevice(
            String deviceId,
            String deviceName,
            String ipAddress,
            int port,
            String visibleLightUrl,
            VideoStreamService videoStreamService,
            DeviceControlService deviceControlService,
            DataProcessingService dataProcessingService,
            DeviceStatusService deviceStatusService,
            DataForwardStrategy dataForwardStrategy) {
        super(deviceId, deviceName, DeviceType.PHOTOELECTRIC, ipAddress, port, "UDP");
        this.visibleLightUrl = visibleLightUrl;
        this.videoStreamService = videoStreamService;
        this.deviceControlService = deviceControlService;
        this.dataProcessingService = dataProcessingService;
        this.deviceStatusService = deviceStatusService;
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



    // 设备控制方法

    // TODO:添加设置目标参数
    // 设置目标参数
    public void setTargetParameters(int distance, int azimuth, int pitch) {
        deviceControlService.setTargetParameters(getDeviceId(), getIpAddress(), getPort(), distance, azimuth, pitch);
    }

    // TODO:添加设置修正量
    // 设置修正量
    public void setCorrections(int azimuthCorrection, int pitchCorrection) {
        deviceControlService.setCorrections(getDeviceId(), getIpAddress(), getPort(), azimuthCorrection, pitchCorrection);
    }

    // TODO:添加设置航向参数
    // 设置航向参数
    public void setNavigationParameters(int angle, int number) {
        deviceControlService.setNavigationParameters(getDeviceId(), getIpAddress(), getPort(),angle, number );
    }

    // TODO:添加设置十字线控制
    // 设置十字线控制
    public void setCrossHairPosition(boolean isAzimuth, boolean isIncrease) {
        deviceControlService.setCrossHairPosition(getDeviceId(), getIpAddress(), getPort(), isAzimuth, isIncrease);
    }

    // TODO:添加视场切换（待定）
    // 视场切换
    public void switchFieldOfView(String fovCommand) {
        deviceControlService.switchFieldOfView(getDeviceId(), getIpAddress(), getPort(), fovCommand);
    }

    // 伺服开机/关机
    public void controlServo(boolean isOn) {
        deviceControlService.controlServo(getDeviceId(), getIpAddress(), getPort(), isOn);
    }

    // 跟踪通道切换：红外/电视
    public void switchTrackChannel(boolean isIR) {
        deviceControlService.switchTrackChannel(getDeviceId(), getIpAddress(), getPort(), isIR);
    }

    public void setWorkMode(boolean isAuto) {
        deviceControlService.setWorkMode(getDeviceId(), getIpAddress(), getPort(), isAuto);
    }

    public void executeGDCommand(String command) {
        deviceControlService.executeGDCommand(getDeviceId(), getIpAddress(), getPort(), command);
    }

    // TODO:添加火控指令：开火/停火
    public void controlFire(boolean isFireOn) {
        deviceControlService.controlFire(getDeviceId(), getIpAddress(), getPort(), isFireOn);
    }

    // TODO:添加检查模式指令：状态检查/标定检查
    public void setCheckMode(boolean isStatusCheck) {
        deviceControlService.setCheckMode(getDeviceId(), getIpAddress(), getPort(), isStatusCheck);
    }

    // TODO:添加伺服微调模式切换指令：不移动，备用1/2/3/4
    public void setServoAdjustMode(String mode) {
        deviceControlService.setServoAdjustMode(getDeviceId(), getIpAddress(), getPort(), mode);
    }
    // TODO:添加标定状态检查：有效/保存
    public void setCalibration(String state) {
        deviceControlService.setCalibration(getDeviceId(), getIpAddress(), getPort(), state);
    }

    // TODO:添加工作状态指令：战斗/检查
    public void setWorkState(boolean isCombat) {
        deviceControlService.setWorkState(getDeviceId(), getIpAddress(), getPort(), isCombat);
    }

    // TODO:添加跟踪器工作模式指令：跟踪/待机
    public void setTrackerWorkingMode(boolean isTracking) {
        deviceControlService.setTrackerWorkingMode(getDeviceId(), getIpAddress(), getPort(), isTracking);
    }

    // TODO:添加跟踪目标极性指令：白/黑
    public void setTargetPolarity(boolean isWhite) {
        deviceControlService.setTargetPolarity(getDeviceId(), getIpAddress(), getPort(), isWhite);
    }

    // TODO:添加跟踪模式指令：对空/备用
    public void setTrackMode(String mode) {
        deviceControlService.setTrackMode(getDeviceId(), getIpAddress(), getPort(), mode);
    }

    // TODO:添加跟踪算法指令：质心/相关
    public void setTrackAlgorithm(String algorithm) {
        deviceControlService.setTrackAlgorithm(getDeviceId(), getIpAddress(), getPort(), algorithm);
    }

    // TODO:添加校轴命令指令：左移/右移/上移/下移/保存/恢复
    public void setAxisCommand(String command) {
        deviceControlService.setAxisCommand(getDeviceId(), getIpAddress(), getPort(), command);
    }

    // TODO:添加校轴开关指令：开/关
    public void setAxisSwitch(boolean isOn) {
        deviceControlService.setAxisSwitch(getDeviceId(), getIpAddress(), getPort(), isOn);
    }

    // TODO:添加海天线开关指令：开/关
    public void setSkyLineSwitch(boolean isOn) {
        deviceControlService.setSkyLineSwitch(getDeviceId(), getIpAddress(), getPort(), isOn);
    }

    // TODO:添加跟踪器字符显示指令：全显示/全消隐
    public void setDisplayMode(String mode) {
        deviceControlService.setDisplayMode(getDeviceId(), getIpAddress(), getPort(), mode);
    }

    // TODO:添加设置激光加电状态
    public void setLaserPower(boolean isOn) {
        deviceControlService.setLaserPower(getDeviceId(), getIpAddress(), getPort(), isOn);
    }

    // TODO:添加设置激光先导距离有效性
    public void setLaserGuide(boolean isValid) {
        deviceControlService.setLaserGuide(isValid);
    }

    // TODO:添加设置激光能量
    public void setLaserEnergy(String energyMode) {
        deviceControlService.setLaserEnergy(energyMode);
    }

    // TODO:添加设置激光测距状态
    public void setLaserControl(boolean isStart) {
        deviceControlService.setLaserControl(isStart);
    }



    // WebSocket 会话管理
    public void addWebSocketSession(String sessionId, WebSocketSession session) {
        videoStreamService.addWebSocketSession(sessionId, session);
    }

    public void removeWebSocketSession(String sessionId) {
        videoStreamService.removeWebSocketSession(sessionId);
    }

    // 获取设备状态信息
    public DeviceStatusInfo getDeviceStatus() {
        return deviceStatusService.getDeviceStatusInfo();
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
} 