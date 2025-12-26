package org.datacenter.parsedata.factory;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.*;
import org.datacenter.parsedata.device.radar.RadarDevice;
import org.datacenter.parsedata.device.camera.PanoramicCameraDevice;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricDevice;
import org.datacenter.parsedata.device.talent.TalentDevice;
import org.springframework.stereotype.Component;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.datacenter.parsedata.device.electricInvestigation.ElectricInvestigationDevice;
import org.springframework.beans.factory.annotation.Autowired;
import org.datacenter.parsedata.device.photoelectric.service.VideoStreamService;
import org.datacenter.parsedata.device.photoelectric.service.DeviceControlService;
import org.datacenter.parsedata.device.photoelectric.service.DeviceControlServiceV2;
import org.datacenter.parsedata.device.photoelectric.service.DataProcessingService;
import org.datacenter.parsedata.device.photoelectric.service.DataProcessingServiceV2;
import org.datacenter.parsedata.device.camera.service.CameraStreamService;
import org.springframework.beans.factory.annotation.Qualifier;
/**
 * @author : [dou427]
 * @description : 设备工厂
 */
@Slf4j
@Component
public class DeviceFactory {

    @Autowired
    private VideoStreamService videoStreamService;
    @Autowired
    private DeviceControlService deviceControlService;
    @Autowired
    private DeviceControlServiceV2 deviceControlServiceV2;
    @Autowired
    private DataProcessingService dataProcessingService;
    @Autowired
    private DataProcessingServiceV2 dataProcessingServiceV2;

    @Autowired
    private CameraStreamService cameraStreamService;
    private final DataForwardStrategy defaultDataForwardStrategy;

    public DeviceFactory(@Qualifier("defaultDataForwardStrategy") DataForwardStrategy defaultDataForwardStrategy) {
        this.defaultDataForwardStrategy = defaultDataForwardStrategy;
    }

    public DataForwardStrategy getDefaultDataForwardStrategy() {
        return defaultDataForwardStrategy;
    }

    public AbstractDevice createDevice(String deviceId,
                                     String deviceName,
                                     DeviceType deviceType,
                                     String ipAddress,
                                     int port,
                                     String protocolType,
                                     DataForwardStrategy dataForwardStrategy,
                                     String... streamUrls) {
        log.info("Creating device: {} of type {}", deviceName, deviceType);

        return switch (deviceType) {
            case RADAR -> new RadarDevice(deviceId, deviceName, ipAddress, port,
                                        protocolType, dataForwardStrategy);
            case CAMERA -> new PanoramicCameraDevice(deviceId, deviceName, ipAddress, port,
                                                   streamUrls[0], // mainStreamUrl
                                                   cameraStreamService,
                                                   dataForwardStrategy);
            case PHOTOELECTRIC -> new PhotoelectricDevice(deviceId, deviceName, ipAddress, port,
                                                        protocolType, // 新增协议类型参数
                                                        streamUrls[0], // visibleLightUrl
                                                        deviceControlService,
                                                        deviceControlServiceV2,
                                                        dataProcessingService,
                                                        dataProcessingServiceV2,
                                                        videoStreamService,
                                                        dataForwardStrategy);
            case ELECTRIC_INVESTIGATION -> new ElectricInvestigationDevice(deviceId, deviceName, ipAddress, port,
                    streamUrls[0], streamUrls[1], streamUrls[2], dataForwardStrategy);
            case TALENT -> new TalentDevice(deviceId, deviceName, ipAddress, port,
                    protocolType, streamUrls[0],dataForwardStrategy);
        };
    }
}
