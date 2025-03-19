package org.datacenter.parsedata.simulator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.config.DeviceConfig;
import org.datacenter.parsedata.service.event.ConfigurationChangedEvent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/**
 * @author : [dou427]
 * @description : udp模拟器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceSimulatorStarter implements CommandLineRunner {
    
    private final DeviceConfig deviceConfig;
    // 存储运行中的模拟器
    private final Map<String, DeviceSimulator> activeSimulators = new ConcurrentHashMap<>();

    @Override
    public void run(String... args) {
        log.info("Starting device simulators...");
        startSimulators(deviceConfig);
    }

    @EventListener
    public void handleConfigurationChangedEvent(ConfigurationChangedEvent event) {
        log.info("Configuration changed, updating simulators...");
        DeviceConfig newConfig = event.getNewConfig();
        
        // 停止已删除设备的模拟器
        activeSimulators.keySet().stream()
            .filter(deviceId -> newConfig.getDevices().stream()
                .noneMatch(device -> device.getDeviceId().equals(deviceId)))
            .forEach(this::stopSimulator);

        // 启动新设备的模拟器
        startSimulators(newConfig);
    }

    private void startSimulators(DeviceConfig config) {
        for (DeviceConfig.DeviceProperties device : config.getDevices()) {
            String deviceId = device.getDeviceId();
            
            // 如果模拟器已经在运行，跳过
            if (activeSimulators.containsKey(deviceId)) {
                continue;
            }

            try {
                DeviceSimulator simulator = createSimulator(device);
                if (simulator != null) {
                    simulator.startSending();
                    activeSimulators.put(deviceId, simulator);
                    log.info("Started simulator for device: {}", deviceId);
                }
            } catch (Exception e) {
                log.error("Failed to start simulator for device {}: {}", deviceId, e.getMessage());
            }
        }
    }

    private DeviceSimulator createSimulator(DeviceConfig.DeviceProperties device) {
        return switch (device.getDeviceType()) {
            case "RADAR" -> new RadarSimulator(
                device.getDeviceId(),
                device.getIpAddress(),
                device.getPort(),
                device.getProtocolType()
            );
            case "PHOTOELECTRIC" -> new PhotoelectricSimulator(
                device.getDeviceId(),
                device.getIpAddress(),
                device.getPort()
            );
            default -> {
                log.debug("No simulator available for device type: {}", device.getDeviceType());
                yield null;
            }
        };
    }

    private void stopSimulator(String deviceId) {
        DeviceSimulator simulator = activeSimulators.remove(deviceId);
        if (simulator != null) {
            simulator.stopSending();
            log.info("Stopped simulator for device: {}", deviceId);
        }
    }
} 