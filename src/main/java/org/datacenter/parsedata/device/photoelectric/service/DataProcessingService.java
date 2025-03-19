package org.datacenter.parsedata.device.photoelectric.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.datacenter.parsedata.device.photoelectric.parser.PhotoelectricParser;
import org.datacenter.parsedata.udp.UdpData;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.LocalDateTime;
import org.datacenter.parsedata.device.photoelectric.parser.*;
import org.datacenter.parsedata.device.photoelectric.parser.data.*;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricData;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import java.util.concurrent.atomic.AtomicLong;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricDataWrapper;

/**
 * @author : [dou427]
 * @description : 光电设备数据处理服务
 */
@Slf4j
@Service
public class DataProcessingService {
    private final DataForwardStrategy dataForwardStrategy;
    private final DeviceStatusService deviceStatusService;
    
    // 设备状态数据
    private String deviceId;
    private String visibleLightUrl;
    private FFmpegFrameGrabber visibleLightGrabber;
    private final AtomicLong visibleLightFrameCount = new AtomicLong(0);

    public DataProcessingService(
            DataForwardStrategy dataForwardStrategy,
            DeviceStatusService deviceStatusService) {
        this.dataForwardStrategy = dataForwardStrategy;
        this.deviceStatusService = deviceStatusService;
    }

    public void initialize(String deviceId, String visibleLightUrl, FFmpegFrameGrabber grabber) {
        this.deviceId = deviceId;
        this.visibleLightUrl = visibleLightUrl;
        this.visibleLightGrabber = grabber;
    }

    public void handleData(UdpData data, String originalDeviceId) {
        try {
            if (data == null || data.getData() == null) {
                log.error("Received null data for device {}", originalDeviceId);
                return;
            }

            log.debug("Processing data for device: {}", originalDeviceId);

            // 解析响应数据
            PhotoelectricResponse response = PhotoelectricParser.parseResponse(data.getData());
            if (response == null) {
                log.error("Failed to parse response data for device {}", originalDeviceId);
                return;
            }

            // 更新设备状态
            updateDeviceStatus(response);
            
            // 转发UDP数据，传入原始deviceId
            updateAndForwardUdpData(originalDeviceId);

        } catch (Exception e) {
            log.error("Error handling data for device {}: {}", originalDeviceId, e.getMessage());
        }
    }

    private void updateDeviceStatus(PhotoelectricResponse response) {
        // 获取并更新状态字1信息
        StatusInfo statusInfo = response.getStatus();
        if (statusInfo != null) {
            deviceStatusService.updateDeviceStatus(statusInfo);
            deviceStatusService.updateServoStatus(statusInfo.getServoStatus());
            
            if (!statusInfo.getWorkStatus().isNormal()) {
                log.warn("Device {} is in fault state", deviceId);
            }
        }

        // 获取并更新状态字2信息
        if (response.getStatusWords().length > 1) {
            StatusWord2Info status2 = StatusWord2.parseStatus(response.getStatusWords()[1]);
            deviceStatusService.updateTrackingStatus(status2);
        }

        // 获取并更新状态字5信息
        if (response.getStatusWords().length > 4) {
            StatusWord5Info status5 = StatusWord5.parseStatus(response.getStatusWords()[4]);
            deviceStatusService.updateDevicePowerStatus(status5);
        }

        // 更新测量数据
        deviceStatusService.updateMeasurementData(response);
    }

    private void updateAndForwardUdpData(String originalDeviceId) {
        PhotoelectricData data = new PhotoelectricData();
        
        // 获取当前设备状态
        DeviceStatusInfo statusInfo = deviceStatusService.getDeviceStatusInfo();
        
        // 使用原始deviceId
        data.setDeviceId(originalDeviceId);
        data.setTimestamp(LocalDateTime.now());
        
        // 从状态服务获取并设置数据
        data.setLaserDistance(statusInfo.getLaserDistance());
        data.setAzimuthAngle(statusInfo.getAzimuthAngle());
        data.setPitchAngle(statusInfo.getPitchAngle());
        data.setAzimuthSpeed(statusInfo.getAzimuthSpeed());
        data.setPitchSpeed(statusInfo.getPitchSpeed());
        data.setAzimuthError(statusInfo.getAzimuthError());
        data.setPitchError(statusInfo.getPitchError());
        
        // 设备状态信息
        data.setAutoMode(statusInfo.isAutoMode());
        data.setServoMode(statusInfo.getServoMode());
        data.setTrackingStatus(statusInfo.getTrackingStatus().toString());
        data.setTrackingChannel(statusInfo.getTrackingChannel());
        data.setServoPowerStatus(statusInfo.isServoPowerStatus());
        data.setServoReadyStatus(statusInfo.isServoReadyStatus());
        
        // 转发数据
        ObjectNode jsonData = PhotoelectricDataWrapper.wrapDeviceStatusData(data);
        if (jsonData != null) {
            dataForwardStrategy.forward(jsonData);
        }
    }

    public void updateAndForwardRtspData(String originalDeviceId) {
        PhotoelectricData data = new PhotoelectricData();
        data.setDeviceId(originalDeviceId);
        data.setTimestamp(LocalDateTime.now());

        // 设置视频流相关参数
        data.setVisibleLightUrl(visibleLightUrl);
        data.setVisibleLightStatus(isStreamActive(visibleLightGrabber));

        if (visibleLightGrabber != null) {
            try {
                data.setWidth(visibleLightGrabber.getImageWidth());
                data.setHeight(visibleLightGrabber.getImageHeight());
                data.setFps((int) visibleLightGrabber.getVideoFrameRate());
                data.setCodec(visibleLightGrabber.getVideoCodecName());
                data.setResolution(data.getWidth() + "x" + data.getHeight());
                data.setVisibleLightFrameCount(visibleLightFrameCount.get());
            } catch (Exception e) {
                log.warn("Error getting stream parameters: {}", e.getMessage());
            }
        }

        // 转发RTSP数据
        ObjectNode jsonData = PhotoelectricDataWrapper.wrapRtspData(data);
        if (jsonData != null) {
            dataForwardStrategy.forward(jsonData);
        }
    }

    private boolean isStreamActive(FFmpegFrameGrabber grabber) {
        if (grabber == null) return false;
        try {
            return grabber.grab() != null;
        } catch (Exception e) {
            log.warn("Error checking stream status: {}", e.getMessage());
            return false;
        }
    }

    public void incrementFrameCount() {
        visibleLightFrameCount.incrementAndGet();
    }
}
