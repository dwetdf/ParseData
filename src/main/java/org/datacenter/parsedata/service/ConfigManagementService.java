package org.datacenter.parsedata.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.databind.DeserializationFeature;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.config.DeviceConfig;
import org.datacenter.parsedata.service.exception.ConfigurationException;
import org.datacenter.parsedata.service.event.ConfigurationChangedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * @author : [dou427]
 * @description : 配置管理服务，处理配置文件的读写和更新
 */
@Service
@Slf4j
public class ConfigManagementService {
    private DeviceConfig deviceConfig;
    private final ApplicationEventPublisher eventPublisher;
    private final ReentrantReadWriteLock configLock = new ReentrantReadWriteLock();
    private final String configPath;
    private final ObjectMapper yamlMapper;

    public ConfigManagementService(
            DeviceConfig deviceConfig,
            @Value("${spring.config.import:file:./config.yml}") String configImport,
            ApplicationEventPublisher eventPublisher) {
        this.deviceConfig = deviceConfig;
        this.configPath = configImport.replace("file:", "");
        this.eventPublisher = eventPublisher;

        this.yamlMapper = new ObjectMapper(new YAMLFactory())
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true)
                .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true)
                .registerModule(new JavaTimeModule());

        log.info("Initialized with device config: {}", deviceConfig);
    }

    public DeviceConfig readConfig() {
        configLock.readLock().lock();
        try {
            log.info("Reading device configuration from: {}", configPath);
            File file = new File(configPath);
            if (!file.exists()) {
                log.error("Configuration file not found at: {}", configPath);
                throw new ConfigurationException("Configuration file not found");
            }

            // 读取整个配置文件
            Map<String, Object> fullConfig = yamlMapper.readValue(file, Map.class);

            // 只提取 device 部分
            @SuppressWarnings("unchecked")
            Map<String, Object> deviceSection = (Map<String, Object>) fullConfig.get("device");
            if (deviceSection == null) {
                throw new ConfigurationException("No device configuration found");
            }

            // 将 device 部分转换为 DeviceConfig
            DeviceConfig config = yamlMapper.convertValue(deviceSection, DeviceConfig.class);
            if (config == null || config.getDevices() == null) {
                throw new ConfigurationException("Failed to parse device configuration");
            }

            this.deviceConfig = config;
            log.debug("Read configuration: {}", config);
            return config;
        } catch (IOException e) {
            log.error("Failed to read configuration: {}", e.getMessage());
            throw new ConfigurationException("Failed to read configuration", e);
        } finally {
            configLock.readLock().unlock();
        }
    }

    public void updateConfig(DeviceConfig newConfig) {
        configLock.writeLock().lock();
        try {
            validateConfig(newConfig);
            backupConfig();

            // 1. 读取现有配置
            DeviceConfig currentConfig = readConfig();

            // 2. 创建一个新的设备列表，首先添加所有现有设备
            Map<String, DeviceConfig.DeviceProperties> mergedDevices = new HashMap<>();

            // 添加现有设备到映射
            if (currentConfig != null && currentConfig.getDevices() != null) {
                for (DeviceConfig.DeviceProperties device : currentConfig.getDevices()) {
                    mergedDevices.put(device.getDeviceId(), device);
                }
            }

            // 更新或添加新设备
            for (DeviceConfig.DeviceProperties newDevice : newConfig.getDevices()) {
                mergedDevices.put(newDevice.getDeviceId(), newDevice);
            }

            // 创建最终的配置对象
            DeviceConfig finalConfig = new DeviceConfig();
            finalConfig.setDevices(new ArrayList<>(mergedDevices.values()));

            // 3. 写入完整配置
            Map<String, Object> rootConfig = new HashMap<>();
            rootConfig.put("device", finalConfig);
            yamlMapper.writeValue(new File(configPath), rootConfig);

            // 确保在发布事件之前释放锁
            DeviceConfig finalConfigCopy = finalConfig;
            this.deviceConfig = finalConfig;

            // 将事件发布移到锁之外
            configLock.writeLock().unlock();
            publishConfigurationChangedEvent(finalConfigCopy);
            return;
        } catch (Exception e) {
            log.error("Failed to update configuration: {}", e.getMessage());
            restoreConfig();
            throw new ConfigurationException("Failed to update configuration", e);
        } finally {
            if (configLock.writeLock().isHeldByCurrentThread()) {
                configLock.writeLock().unlock();
            }
        }
    }

    private void validateConfig(DeviceConfig config) {
        if (config == null || config.getDevices() == null) {
            throw new ConfigurationException("Invalid configuration: config or devices is null");
        }

        config.getDevices().forEach(device -> {
            if (device.getDeviceId() == null || device.getDeviceId().isEmpty()) {
                throw new ConfigurationException("Invalid device configuration: deviceId is required");
            }
            if (device.getDeviceName() == null || device.getDeviceName().isEmpty()) {
                throw new ConfigurationException("Invalid device configuration: deviceName is required");
            }
            if (device.getDeviceType() == null || device.getDeviceType().isEmpty()) {
                throw new ConfigurationException("Invalid device configuration: deviceType is required");
            }
            if (device.getIpAddress() == null || device.getIpAddress().isEmpty()) {
                throw new ConfigurationException("Invalid device configuration: ipAddress is required");
            }
            if (device.getPort() <= 0) {
                throw new ConfigurationException("Invalid device configuration: port must be greater than 0");
            }
        });
    }

    private void backupConfig() {
        try {
            File configFile = new File(configPath);
            File backupFile = new File(configPath + ".backup");
            Files.copy(configFile.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("Failed to backup configuration: {}", e.getMessage());
            throw new ConfigurationException("Failed to backup configuration", e);
        }
    }

    private void restoreConfig() {
        try {
            File configFile = new File(configPath);
            File backupFile = new File(configPath + ".backup");
            Files.copy(backupFile.toPath(), configFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            log.info("Configuration restored from backup");
        } catch (IOException e) {
            log.error("Failed to restore configuration: {}", e.getMessage());
        }
    }

    private void publishConfigurationChangedEvent(DeviceConfig newConfig) {
        eventPublisher.publishEvent(new ConfigurationChangedEvent(this, newConfig));
    }

    // 添加新方法用于删除特定设备
    public void removeDevice(String deviceId) {
        configLock.writeLock().lock();
        try {
            // 1. 读取现有配置
            DeviceConfig currentConfig = readConfig();
            if (currentConfig == null || currentConfig.getDevices() == null) {
                throw new ConfigurationException("No configuration found");
            }

            // 2. 创建新的设备列表，排除要删除的设备
            List<DeviceConfig.DeviceProperties> updatedDevices = currentConfig.getDevices().stream()
                    .filter(device -> !device.getDeviceId().equals(deviceId))
                    .collect(Collectors.toList());

            // 3. 创建新的配置对象
            DeviceConfig updatedConfig = new DeviceConfig();
            updatedConfig.setDevices(updatedDevices);

            // 4. 写入更新后的配置
            Map<String, Object> rootConfig = new HashMap<>();
            rootConfig.put("device", updatedConfig);
            yamlMapper.writeValue(new File(configPath), rootConfig);

            // 5. 更新内存中的配置并发布事件
            this.deviceConfig = updatedConfig;
            publishConfigurationChangedEvent(updatedConfig);

            log.info("Device {} removed successfully", deviceId);
        } catch (Exception e) {
            log.error("Failed to remove device {}: {}", deviceId, e.getMessage());
            restoreConfig();
            throw new ConfigurationException("Failed to remove device", e);
        } finally {
            configLock.writeLock().unlock();
        }
    }
} 