package org.datacenter.parsedata.config;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.DeviceType;
import org.datacenter.parsedata.manager.DeviceManager;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
/**
 * @author : [dou427]
 * @description : 设备初始化
 */

@Slf4j
@Component
public class DeviceInitializer {
    private final DeviceConfig deviceConfig;
    private final DeviceManager deviceManager;
    private final DataForwardStrategy defaultDataForwardStrategy;

    public DeviceInitializer(
        DeviceConfig deviceConfig,
        DeviceManager deviceManager,
        @Qualifier("defaultDataForwardStrategy") DataForwardStrategy defaultDataForwardStrategy
    ) {
        this.deviceConfig = deviceConfig;
        this.deviceManager = deviceManager;
        this.defaultDataForwardStrategy = defaultDataForwardStrategy;
    }

    @PostConstruct
    public void initializeDevices() {
        log.info("Initializing devices from configuration...");
        deviceConfig.getDevices().forEach(device -> {
            try {
                String[] streamUrls = null;
                DeviceType deviceType = DeviceType.valueOf(device.getDeviceType());
                
                // 根据设备类型设置不同的流地址
                switch (deviceType) {
                    case CAMERA -> streamUrls = new String[]{
                        device.getMainStreamUrl()
                    };
                    case PHOTOELECTRIC -> streamUrls = new String[]{
                        device.getVisibleLightUrl()
                    };
                    case ELECTRIC_INVESTIGATION -> streamUrls = new String[]{
                        device.getUsername(),
                        device.getPassword(),
                            device.getApiBaseUrl()
                    };
                    case TALENT -> streamUrls = new String[]{
                            device.getApiBaseUrl()
                    };
                }
                
                deviceManager.addDevice(
                    device.getDeviceId(),
                    device.getDeviceName(),
                    device.getDeviceType(),
                    deviceType,
                    device.getIpAddress(),
                    device.getPort(),
                    device.getProtocolType(),
                    defaultDataForwardStrategy,
                    streamUrls
                );
                log.info("Successfully initialized device: {}", device.getDeviceName());
            } catch (Exception e) {
                log.error("Failed to initialize device: {}", device.getDeviceName(), e);
            }
        });
    }
} 