package org.datacenter.parsedata.controller;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.config.DeviceConfig;
import org.datacenter.parsedata.service.exception.ConfigurationException;
import org.datacenter.parsedata.service.ConfigManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/config")
@Slf4j
public class ConfigController {
    private final ConfigManagementService configService;
    private final ObjectMapper objectMapper;

    public ConfigController(ConfigManagementService configService) {
        this.configService = configService;
        // 配置 ObjectMapper 忽略 null 值
        this.objectMapper = new ObjectMapper()
            .setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    @GetMapping
    public ResponseEntity<?> getConfig() {
        try {
            DeviceConfig config = configService.readConfig();
            String jsonConfig = objectMapper.writeValueAsString(config);
            return ResponseEntity.ok(objectMapper.readValue(jsonConfig, Object.class));
        } catch (ConfigurationException e) {
            log.error("Failed to read configuration: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                .body("Failed to read configuration: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error while reading configuration: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body("Unexpected error: " + e.getMessage());
        }
    }

    @PutMapping
    public ResponseEntity<?> updateConfig(@RequestBody DeviceConfig config) {
        try {
            configService.updateConfig(config);
            return ResponseEntity.ok("Configuration updated successfully");
        } catch (ConfigurationException e) {
            log.error("Configuration update failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error while updating configuration: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body("Unexpected error: " + e.getMessage());
        }
    }

    @PostMapping("/devices")
    public ResponseEntity<?> addDevices(@RequestBody List<DeviceConfig.DeviceProperties> newDevices) {
        try {
            // 1. 读取当前配置
            DeviceConfig currentConfig = configService.readConfig();
            List<DeviceConfig.DeviceProperties> currentDevices = 
                currentConfig != null && currentConfig.getDevices() != null ? 
                currentConfig.getDevices() : new ArrayList<>();

            // 2. 验证新设备
            for (DeviceConfig.DeviceProperties device : newDevices) {
                if (device.getDeviceId() == null || device.getDeviceId().isEmpty()) {
                    return ResponseEntity.badRequest()
                        .body("Device ID is required for all devices");
                }
                // 检查设备ID是否重复
                if (currentDevices.stream()
                        .anyMatch(d -> d.getDeviceId().equals(device.getDeviceId()))) {
                    return ResponseEntity.badRequest()
                        .body("Device ID already exists: " + device.getDeviceId());
                }
            }

            // 3. 合并设备列表
            List<DeviceConfig.DeviceProperties> mergedDevices = new ArrayList<>(currentDevices);
            mergedDevices.addAll(newDevices);

            // 4. 创建新配置并更新
            DeviceConfig newConfig = new DeviceConfig();
            newConfig.setDevices(mergedDevices);
            configService.updateConfig(newConfig);

            log.info("Added {} new devices successfully", newDevices.size());
            return ResponseEntity.ok()
                .body(String.format("Successfully added %d devices", newDevices.size()));

        } catch (ConfigurationException e) {
            log.error("Failed to add devices: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error while adding devices: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body("Unexpected error: " + e.getMessage());
        }
    }

    @DeleteMapping("/devices/{deviceId}")
    public ResponseEntity<?> removeDevice(@PathVariable String deviceId) {
        try {
            configService.removeDevice(deviceId);
            return ResponseEntity.ok("Device removed successfully");
        } catch (ConfigurationException e) {
            log.error("Failed to remove device {}: {}", deviceId, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error while removing device {}: {}", deviceId, e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body("Unexpected error: " + e.getMessage());
        }
    }

    @PostMapping("/devices/{deviceId}")
    public ResponseEntity<?> addDevice(@PathVariable String deviceId, @RequestBody DeviceConfig.DeviceProperties device) {
        try {
            if (!deviceId.equals(device.getDeviceId())) {
                return ResponseEntity.badRequest().body("Device ID in path must match device ID in body");
            }
            
            DeviceConfig config = new DeviceConfig();
            config.setDevices(List.of(device));
            configService.updateConfig(config);
            return ResponseEntity.ok("Device added successfully");
        } catch (ConfigurationException e) {
            log.error("Failed to add device {}: {}", deviceId, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error while adding device {}: {}", deviceId, e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body("Unexpected error: " + e.getMessage());
        }
    }
} 