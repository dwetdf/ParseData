package org.datacenter.parsedata.service.listener;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.config.DeviceConfig;
import org.datacenter.parsedata.device.AbstractDevice;
import org.datacenter.parsedata.device.DeviceType;
import org.datacenter.parsedata.factory.DeviceFactory;
import org.datacenter.parsedata.manager.DeviceManager;
import org.datacenter.parsedata.service.event.ConfigurationChangedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
/**
 * @author : [dou427]
 * @description : 配置更新后的操作
 */
@Component
@Slf4j
public class ConfigurationChangeListener {
    private final DeviceManager deviceManager;
    private final DeviceFactory deviceFactory;

    public ConfigurationChangeListener(DeviceManager deviceManager, DeviceFactory deviceFactory) {
        this.deviceManager = deviceManager;
        this.deviceFactory = deviceFactory;
    }
    
    @EventListener
    public void handleConfigurationChangedEvent(ConfigurationChangedEvent event) {
        log.info("Configuration changed event received");
        
        List<DeviceConfig.DeviceProperties> newDevices = event.getNewConfig().getDevices();
        
        // 验证新配置中的设备ID
        Set<String> duplicateIds = findDuplicateDeviceIds(newDevices);
        if (!duplicateIds.isEmpty()) {
            log.error("Duplicate device IDs found in configuration: {}", duplicateIds);
            return;
        }
        
        // 获取当前活动的设备ID集合
        Set<String> currentDeviceIds = deviceManager.getAllDevices().keySet();
        Set<String> newDeviceIds = newDevices.stream()
            .map(DeviceConfig.DeviceProperties::getDeviceId)
            .collect(Collectors.toSet());

        // 只处理新增的设备
        newDevices.stream()
            .filter(deviceConfig -> !currentDeviceIds.contains(deviceConfig.getDeviceId()))
            .forEach(deviceConfig -> {
                try {
                    log.info("Initializing new device: {}", deviceConfig.getDeviceId());
                    initializeNewDevice(deviceConfig);
                } catch (Exception e) {
                    log.error("Failed to initialize device {}: {}", 
                        deviceConfig.getDeviceId(), e.getMessage());
                }
            });

        // 只有当设备在新配置中不存在时才删除
        currentDeviceIds.stream()
            .filter(id -> !newDeviceIds.contains(id))
            .forEach(deviceId -> {
                log.info("Removing device that is no longer in configuration: {}", deviceId);
                deviceManager.removeDevice(deviceId);
            });
    }

    private Set<String> findDuplicateDeviceIds(List<DeviceConfig.DeviceProperties> devices) {
        return devices.stream()
            .map(DeviceConfig.DeviceProperties::getDeviceId)
            .map(String::trim)
            .collect(Collectors.groupingBy(id -> id, Collectors.counting()))
            .entrySet().stream()
            .filter(entry -> entry.getValue() > 1)
            .map(Map.Entry::getKey)
            .collect(Collectors.toSet());
    }

    private void initializeNewDevice(DeviceConfig.DeviceProperties config) {
        try {
            String[] streamUrls = buildStreamUrls(config);
            deviceManager.addDevice(
                config.getDeviceId(),
                config.getDeviceName(),
                config.getDeviceType(),
                DeviceType.valueOf(config.getDeviceType()),
                config.getIpAddress(),
                config.getPort(),
                config.getProtocolType(),
                deviceFactory.getDefaultDataForwardStrategy(),
                streamUrls
            );
            log.info("Successfully initialized device: {}", config.getDeviceName());
        } catch (Exception e) {
            log.error("Failed to initialize device: {}", config.getDeviceName(), e);
        }
    }

    private String[] buildStreamUrls(DeviceConfig.DeviceProperties config) {
        switch (config.getDeviceType()) {
            case "CAMERA":
                return new String[]{config.getMainStreamUrl()};
            case "PHOTOELECTRIC":
                return new String[]{config.getVisibleLightUrl()};
            case "ELECTRIC_INVESTIGATION":
                return new String[]{
                    config.getUsername(),
                    config.getPassword(),
                    config.getApiBaseUrl()
                };
            default:
                return new String[]{};
        }
    }
} 