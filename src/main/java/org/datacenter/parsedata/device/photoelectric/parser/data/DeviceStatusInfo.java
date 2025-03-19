package org.datacenter.parsedata.device.photoelectric.parser.data;

import lombok.Builder;
import lombok.Data;
import org.datacenter.parsedata.device.DeviceStatus;
import org.datacenter.parsedata.device.photoelectric.parser.data.TrackStatus;
import org.datacenter.parsedata.device.photoelectric.parser.data.TrackAlgorithm;

@Data
@Builder
public class DeviceStatusInfo {
    private DeviceStatus status;
    private boolean autoMode;
    private String servoMode;
    private TrackStatus trackingStatus;
    private String trackingChannel;
    private TrackAlgorithm trackingAlgorithm;
    private boolean servoPowerStatus;
    private boolean servoReadyStatus;
    private boolean gyroPowerStatus;
    private boolean gyroReadyStatus;
    private boolean cameraPowerStatus;
    private boolean cameraReadyStatus;
    private boolean laserPowerStatus;
    private boolean laserReadyStatus;
    private double laserDistance;
    private double azimuthAngle;
    private double pitchAngle;
    private double azimuthSpeed;
    private double pitchSpeed;
    private double azimuthError;
    private double pitchError;
} 