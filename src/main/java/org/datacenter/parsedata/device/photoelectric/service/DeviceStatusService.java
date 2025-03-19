package org.datacenter.parsedata.device.photoelectric.service;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.datacenter.parsedata.device.DeviceStatus;
import org.datacenter.parsedata.device.photoelectric.parser.PhotoelectricParser;
import org.datacenter.parsedata.device.photoelectric.parser.data.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.Lock;

@Slf4j
@Service
@Getter
public class DeviceStatusService {
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private final Lock readLock = lock.readLock();
    private final Lock writeLock = lock.writeLock();

    // 设备基本状态
    private DeviceStatus status = DeviceStatus.OFFLINE;
    private boolean isAutoMode;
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

    public void updateDeviceStatus(StatusInfo statusInfo) {
        try {
            writeLock.lock();
            // 更新设备工作模式
            this.isAutoMode = statusInfo.getWorkMode().isAuto();

            // 更新电源状态
            String powerStatus = statusInfo.getPowerStatus().getDescription();
            if ("开机好".equals(powerStatus)) {
                this.status = DeviceStatus.ONLINE;
            } else if ("关机好".equals(powerStatus)) {
                this.status = DeviceStatus.OFFLINE;
            }
            
            log.debug("Updated device status: mode={}, power={}", 
                     this.isAutoMode ? "auto" : "manual", 
                     this.status);
        } finally {
            writeLock.unlock();
        }
    }

    public void updateServoStatus(ServoStatus servoStatus) {
        try {
            writeLock.lock();
            this.servoMode = servoStatus.getDescription();
            log.debug("Updated servo status: {}", this.servoMode);
        } finally {
            writeLock.unlock();
        }
    }

    public void updateTrackingStatus(StatusWord2Info status2) {
        try {
            writeLock.lock();
            this.trackingStatus = status2.getTrackStatus();
            this.trackingChannel = status2.isInfraredChannel() ? "红外" : "电视";
            this.trackingAlgorithm = status2.getTrackAlgorithm();
            
            log.debug("Updated tracking status: status={}, channel={}, algorithm={}", 
                     this.trackingStatus, 
                     this.trackingChannel, 
                     this.trackingAlgorithm);
        } finally {
            writeLock.unlock();
        }
    }

    public void updateDevicePowerStatus(StatusWord5Info status5) {
        try {
            writeLock.lock();
            // 更新各个设备的电源和就绪状态
            this.servoPowerStatus = status5.isServoPowerOn();
            this.servoReadyStatus = status5.isServoReady();
            this.gyroPowerStatus = status5.isGyroPowerOn();
            this.gyroReadyStatus = status5.isGyroReady();
            this.cameraPowerStatus = status5.isCameraPowerOn();
            this.cameraReadyStatus = status5.isCameraReady();
            this.laserPowerStatus = status5.isLaserPowerOn();
            this.laserReadyStatus = status5.isLaserReady();
            
            log.debug("Updated power status: servo={}/{}, gyro={}/{}, camera={}/{}, laser={}/{}", 
                     this.servoPowerStatus, this.servoReadyStatus,
                     this.gyroPowerStatus, this.gyroReadyStatus,
                     this.cameraPowerStatus, this.cameraReadyStatus,
                     this.laserPowerStatus, this.laserReadyStatus);
        } finally {
            writeLock.unlock();
        }
    }

    public void updateMeasurementData(PhotoelectricResponse response) {
        try {
            writeLock.lock();
            // 更新测量数据，使用转换工具方法转换原始值
            this.laserDistance = PhotoelectricParser.convertLaserDistance(response.getLaserDistance());
            this.azimuthAngle = PhotoelectricParser.convertAngle(response.getGdAzimuth());
            this.pitchAngle = PhotoelectricParser.convertAngle(response.getGdPitch());
            this.azimuthSpeed = PhotoelectricParser.convertSpeed(response.getTargetAzimuthSpeed());
            this.pitchSpeed = PhotoelectricParser.convertSpeed(response.getTargetPitchSpeed());
            this.azimuthError = PhotoelectricParser.convertError(response.getAzimuthError());
            this.pitchError = PhotoelectricParser.convertError(response.getPitchError());
            
            log.debug("Updated measurement data: distance={}, azimuth={}, pitch={}", 
                     this.laserDistance, 
                     this.azimuthAngle, 
                     this.pitchAngle);
        } finally {
            writeLock.unlock();
        }
    }

    public DeviceStatusInfo getDeviceStatusInfo() {
        try {
            readLock.lock();
            return DeviceStatusInfo.builder()
                .status(status)
                .autoMode(isAutoMode)
                .servoMode(servoMode)
                .trackingStatus(trackingStatus)
                .trackingChannel(trackingChannel)
                .trackingAlgorithm(trackingAlgorithm)
                .servoPowerStatus(servoPowerStatus)
                .servoReadyStatus(servoReadyStatus)
                .gyroPowerStatus(gyroPowerStatus)
                .gyroReadyStatus(gyroReadyStatus)
                .cameraPowerStatus(cameraPowerStatus)
                .cameraReadyStatus(cameraReadyStatus)
                .laserPowerStatus(laserPowerStatus)
                .laserReadyStatus(laserReadyStatus)
                .laserDistance(laserDistance)
                .azimuthAngle(azimuthAngle)
                .pitchAngle(pitchAngle)
                .azimuthSpeed(azimuthSpeed)
                .pitchSpeed(pitchSpeed)
                .azimuthError(azimuthError)
                .pitchError(pitchError)
                .build();
        } finally {
            readLock.unlock();
        }
    }
}
