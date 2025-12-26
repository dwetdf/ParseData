package org.datacenter.parsedata.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.radar.RadarDevice;
import org.datacenter.parsedata.util.ResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.datacenter.parsedata.manager.DeviceManager;
import java.util.List;
import java.util.stream.Collectors;
import org.datacenter.parsedata.util.common.*;
import org.datacenter.parsedata.device.radar.dto.SearchModeRequest;

@Slf4j
@RestController
@RequestMapping("/api/v1/radar")
@Tag(name = "雷达控制接口", description = "雷达设备控制相关接口")
public class RadarController {

    private final DeviceManager deviceManager;

    @Autowired
    public RadarController(DeviceManager deviceManager) {
        this.deviceManager = deviceManager;
    }

    @Operation(summary = "获取雷达设备列表")
    @GetMapping("/devices")
    public List<DeviceInfo> getRadarDevices() {
        List<RadarDevice> devices = deviceManager.getRadarDevices();
        return devices.stream()
                .map(device -> new DeviceInfo(device.getDeviceId(), device.getDeviceName()))
                .collect(Collectors.toList());
    }

    private RadarDevice getDevice(String deviceId) {
        return deviceManager.getRadarDevice(deviceId);
    }

    @Operation(summary = "设置待机模式")
    @PostMapping("/{deviceId}/standby")
    public ResponseDTO setStandbyMode(@PathVariable String deviceId) {
        return getDevice(deviceId).setStandbyMode();
    }

    // @Operation(summary = "设置搜索模式")
    // @PostMapping("/{deviceId}/search")
    // public ResponseDTO setSearchMode(@PathVariable String deviceId, @RequestBody SearchModeRequest request) {
    //     // 查找设备
    //     RadarDevice device = deviceManager.getRadarDevice(deviceId);
    //     if (device == null) {
    //         return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "设备不存在");
    //     }

    //     // 转换请求参数
    //     byte radarCount = request.getRadarCount();
    //     byte[] radarIds = request.getRadarIds();
    //     byte[] frequencies = request.getFrequencies();
    //     byte[] controls = request.getControls();

    //     // 使用默认值处理可能不存在的参数
    //     byte detectionRange = request.getDetectionRange();

    //     // 为各参数数组创建合适的类型和默认值
    //     int[] heightLimitsLowNear = getOrDefaultIntArray(request.getHeightLimitsLowNear(), radarCount, 50);
    //     int[] heightLimitsLowFar = getOrDefaultIntArray(request.getHeightLimitsLowFar(), radarCount, 50);
    //     int[] heightLimitsHigh = getOrDefaultIntArray(request.getHeightLimitsHigh(), radarCount, 500);

    //     double[] speedLimitsHigh = getOrDefaultDoubleArray(request.getSpeedLimitsHigh(), radarCount, 30.0);
    //     double[] speedLimitsLow = getOrDefaultDoubleArray(request.getSpeedLimitsLow(), radarCount, 0.0);

    //     int[] distanceLimitsHigh = getOrDefaultIntArray(request.getDistanceLimitsHigh(), radarCount, 8000);
    //     int[] distanceLimitsLow = getOrDefaultIntArray(request.getDistanceLimitsLow(), radarCount, 200);

    //     double[] azimuthOffsets = getOrDefaultDoubleArray(request.getAzimuthOffsets(), radarCount, 0.0);
    //     double[] pitchOffsets = getOrDefaultDoubleArray(request.getPitchOffsets(), radarCount, 0.0);
    //     double[] distanceOffsets = getOrDefaultDoubleArray(request.getDistanceOffsets(), radarCount, 0.0);

    //     double[] longitudes = request.getLongitudes();
    //     double[] latitudes = request.getLatitudes();
    //     double[] altitudes = request.getAltitudes();

    //     double[] installPitchAngles = getOrDefaultDoubleArray(request.getInstallPitchAngles(), radarCount, 0.0);
    //     double[] installRollAngles = getOrDefaultDoubleArray(request.getInstallRollAngles(), radarCount, 0.0);

    //     double northCalibrationAngle = request.getNorthCalibrationAngle();

    //     // 调用设备搜索模式
    //     return device.setSearchMode(
    //         radarCount, radarIds, frequencies, controls,
    //         detectionRange,
    //         heightLimitsLowNear, heightLimitsLowFar, heightLimitsHigh,
    //         speedLimitsHigh, speedLimitsLow,
    //         distanceLimitsHigh, distanceLimitsLow,
    //         azimuthOffsets, pitchOffsets, distanceOffsets,
    //         longitudes, latitudes, altitudes,
    //         installPitchAngles, installRollAngles,
    //         northCalibrationAngle
    //     );
    // }

    @Operation(summary = "进入跟踪模式")
    @PostMapping("/{deviceId}/track/enter")
    public ResponseDTO enterTrackMode(
            @PathVariable String deviceId,
            @RequestParam byte radarId,
            @RequestParam short targetId,
            @RequestParam float distance,
            @RequestParam float azimuth,
            @RequestParam float pitch,
            @RequestParam float height,
            @RequestParam float velocity) {
        return getDevice(deviceId).enterTrackMode(
            radarId, targetId, distance, azimuth, pitch, height, velocity
        );
    }

//    @Operation(summary = "退出跟踪模式")
//    @PostMapping("/{deviceId}/track/exit")
//    public ResponseDTO exitTrackMode(
//            @PathVariable String deviceId,
//            @RequestParam byte radarId,
//            @RequestParam short targetId) {
//        return getDevice(deviceId).exitTrackMode(radarId, targetId);
//    }

    public static class DeviceInfo {
        private String deviceId;
        private String deviceName;

        public DeviceInfo(String deviceId, String deviceName) {
            this.deviceId = deviceId;
            this.deviceName = deviceName;
        }

        // Getters
        public String getDeviceId() { return deviceId; }
        public String getDeviceName() { return deviceName; }
    }

    /**
     * 辅助方法：获取int数组，如果为空则创建指定长度的默认值数组
     */
    private int[] getOrDefaultIntArray(int[] array, int length, int defaultValue) {
        if (array == null || array.length < length) {
            int[] result = new int[length];
            for (int i = 0; i < length; i++) {
                result[i] = defaultValue;
            }
            return result;
        }
        return array;
    }

    /**
     * 辅助方法：获取double数组，如果为空则创建指定长度的默认值数组
     */
    private double[] getOrDefaultDoubleArray(double[] array, int length, double defaultValue) {
        if (array == null || array.length < length) {
            double[] result = new double[length];
            for (int i = 0; i < length; i++) {
                result[i] = defaultValue;
            }
            return result;
        }
        return array;
    }
}
