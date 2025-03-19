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

    @Operation(summary = "设置搜索模式")
    @PostMapping("/{deviceId}/search")
    public ResponseDTO setSearchMode(
            @PathVariable String deviceId,
            @RequestParam(defaultValue = "1") byte radarCount,
            @RequestParam byte[] radarIds,
            @RequestParam byte[] frequencies,
            @RequestParam byte[] controls,
            @RequestParam double[] longitudes,
            @RequestParam double[] latitudes,
            @RequestParam double[] altitudes,
            @RequestParam byte[] modes) {
        
        // 参数验证
        if (radarCount < 1 || radarCount > 4) {
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "雷达数量必须在1-4之间");
        }
        
        return getDevice(deviceId).setSearchMode(
            radarCount, radarIds, frequencies, controls,
            longitudes, latitudes, altitudes, modes
        );
    }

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

    @Operation(summary = "退出跟踪模式")
    @PostMapping("/{deviceId}/track/exit")
    public ResponseDTO exitTrackMode(
            @PathVariable String deviceId,
            @RequestParam byte radarId,
            @RequestParam short targetId) {
        return getDevice(deviceId).exitTrackMode(radarId, targetId);
    }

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
} 