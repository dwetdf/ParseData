package org.datacenter.parsedata.manager;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.AbstractDevice;
import org.datacenter.parsedata.device.DeviceType;
import org.datacenter.parsedata.factory.DeviceFactory;
import org.springframework.stereotype.Component;
import org.datacenter.parsedata.device.radar.RadarDevice;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricDevice;
import org.datacenter.parsedata.device.camera.PanoramicCameraDevice;
import org.datacenter.parsedata.device.electricInvestigation.ElectricInvestigationDevice;
import org.datacenter.parsedata.device.talent.TalentDevice;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.stream.Collectors;
/**
 * @author : [dou427]
 * @description : 设备管理器
 */
@Slf4j
@Component
public class DeviceManager {
    private final Map<String, AbstractDevice> deviceMap = new ConcurrentHashMap<>();
    private final DeviceFactory deviceFactory;

    public DeviceManager(DeviceFactory deviceFactory) {
        this.deviceFactory = deviceFactory;
    }

    public void addDevice(String deviceId, 
                         String deviceName, 
                         String deviceType,
                         DeviceType type, 
                         String ipAddress, 
                         int port,
                         String protocolType, 
                         DataForwardStrategy dataForwardStrategy,
                         String... streamUrls) {
        
        if (deviceId == null || deviceId.trim().isEmpty()) {
            log.error("Device ID cannot be null or empty");
            return;
        }

        String normalizedDeviceId = deviceId.trim();

        if (deviceMap.containsKey(normalizedDeviceId)) {
            AbstractDevice existingDevice = deviceMap.get(normalizedDeviceId);
            if (!existingDevice.getDeviceName().equals(deviceName) ||
                !existingDevice.getIpAddress().equals(ipAddress) ||
                existingDevice.getPort() != port) {
                log.info("Updating existing device configuration for ID: {}", normalizedDeviceId);
                removeDevice(normalizedDeviceId);
            } else {
                log.debug("Device {} already exists with same configuration", normalizedDeviceId);
                return;
            }
        }

        AbstractDevice device = deviceFactory.createDevice(
            normalizedDeviceId,
            deviceName, 
            type, 
            ipAddress, 
            port, 
            protocolType,
            dataForwardStrategy,
            streamUrls
        );
        
        if (device != null) {
            deviceMap.put(normalizedDeviceId, device);
            device.connect();
            log.info("Added device: {} with ID: {}", deviceName, normalizedDeviceId);
        } else {
            log.error("Failed to create device: {} with ID: {}", deviceName, normalizedDeviceId);
        }
    }

    public void removeDevice(String deviceId) {
        AbstractDevice device = deviceMap.get(deviceId);
        if (device != null) {
            device.disconnect();
            deviceMap.remove(deviceId);
            log.info("Removed device: {}", device.getDeviceName());
        }
    }

    public AbstractDevice getDevice(String deviceId) {
        return deviceMap.get(deviceId);
    }

    public Map<String, AbstractDevice> getAllDevices() {
        return new ConcurrentHashMap<>(deviceMap);
    }

    public List<RadarDevice> getRadarDevices() {
        return deviceMap.values().stream()
                .filter(device -> device instanceof RadarDevice)
                .map(device -> (RadarDevice) device)
                .collect(Collectors.toList());
    }
    /**
     * 获取所有诱骗设备
     *
     * @return 诱骗设备列表
     */
    public List<TalentDevice> getTalentDevices() {
        return deviceMap.values().stream()
                .filter(device -> device instanceof TalentDevice)
                .map(device -> (TalentDevice) device)
                .collect(Collectors.toList());
    }
    public List<PhotoelectricDevice> getPhotoelectricDevices() {
        return deviceMap.values().stream()
            .filter(device -> device instanceof PhotoelectricDevice)
            .map(device -> (PhotoelectricDevice) device)
            .collect(Collectors.toList());
    }

    public PhotoelectricDevice getPhotoelectricDevice(String deviceId) {
        AbstractDevice device = deviceMap.get(deviceId);
        if (device instanceof PhotoelectricDevice) {
            return (PhotoelectricDevice) device;
        }
        return null;
    }

    public PanoramicCameraDevice getCameraDevice(String deviceId) {
        AbstractDevice device = deviceMap.get(deviceId);
        if (device instanceof PanoramicCameraDevice) {
            return (PanoramicCameraDevice) device;
        }
        return null;
    }

    public List<PanoramicCameraDevice> getCameraDevices() {
        return deviceMap.values().stream()
            .filter(device -> device instanceof PanoramicCameraDevice)
            .map(device -> (PanoramicCameraDevice) device)
            .collect(Collectors.toList());
    }

    public ElectricInvestigationDevice getElectricInvestigationDevice(String deviceId) {
        AbstractDevice device = deviceMap.get(deviceId);
        if (device instanceof ElectricInvestigationDevice) {
            return (ElectricInvestigationDevice) device;
        }
        return null;
    }

    public List<ElectricInvestigationDevice> getElectricInvestigationDevices() {
        return deviceMap.values().stream()
            .filter(device -> device instanceof ElectricInvestigationDevice)
            .map(device -> (ElectricInvestigationDevice) device)
            .collect(Collectors.toList());
    }

    public RadarDevice getRadarDevice(String deviceId) {
        AbstractDevice device = deviceMap.get(deviceId);
        if (device instanceof RadarDevice) {
            return (RadarDevice) device;
        }
        throw new IllegalArgumentException("Device not found or not a radar device: " + deviceId);
    }



    /**
     * 获取指定ID的诱骗设备
     * 
     * @param deviceId 设备ID
     * @return 诱骗设备对象，如果不存在或类型不匹配则返回null
     */
    public TalentDevice getTalentDevice(String deviceId) {
        AbstractDevice device = deviceMap.get(deviceId);
        if (device instanceof TalentDevice) {
            return (TalentDevice) device;
        }
        log.warn("Device with ID {} not found or not a talent device", deviceId);
        return null;
    }
} 