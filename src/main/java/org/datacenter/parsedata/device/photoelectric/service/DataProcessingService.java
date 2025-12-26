package org.datacenter.parsedata.device.photoelectric.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.datacenter.parsedata.udp.UdpData;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.LocalDateTime;
import org.datacenter.parsedata.device.photoelectric.statusWord.*;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricData;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import java.util.concurrent.atomic.AtomicLong;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricDataWrapper;
import org.datacenter.parsedata.device.photoelectric.message.GdToControl;
import org.datacenter.parsedata.config.BaseCache;
import static org.datacenter.parsedata.util.PhotoElectronicByteUtil.*;
/**
 * @author : [dou427]
 * @description : 光电设备数据处理服务
 */
@Slf4j
@Service
public class DataProcessingService {
    private final DataForwardStrategy dataForwardStrategy;

    private String deviceId;
    private String visibleLightUrl;
    private FFmpegFrameGrabber visibleLightGrabber;
    private final AtomicLong visibleLightFrameCount = new AtomicLong(0);

    public DataProcessingService(DataForwardStrategy dataForwardStrategy) {
        this.dataForwardStrategy = dataForwardStrategy;
    }

    public void initialize(String deviceId, String visibleLightUrl, FFmpegFrameGrabber grabber) {
        this.deviceId = deviceId;
        this.visibleLightUrl = visibleLightUrl;
        this.visibleLightGrabber = grabber;
    }

    public void handleData(UdpData data, String originalDeviceId) {
        if (data == null || data.getData() == null) {
            log.error("Received null data for device {}", originalDeviceId);
            return;
        }

        try {
            // 更新BaseCache中的接收消息
            byte[] receivedData = data.getData();
            log.debug("Received data for device {}: {}", originalDeviceId, bytesToHexString(BaseCache.receiveMessage));
            if (receivedData.length > 0) {
                BaseCache.receiveMessage = receivedData.clone();  // 使用clone避免引用问题
                log.debug("Updated BaseCache.receiveMessage for device {}", originalDeviceId);
            }

            // 处理设备数据
            GdToControl gdResponse = new GdToControl(receivedData);
            PhotoelectricData photoData = buildPhotoelectricData(originalDeviceId, gdResponse);
            forwardData(photoData);
        } catch (Exception e) {
            log.error("Error processing data for device {}: {}", originalDeviceId, e.getMessage(), e);
        }
    }

    /**
     * 处理UDP数据并返回PhotoelectricData对象
     * @param data UDP数据包
     * @param originalDeviceId 原始设备ID
     * @return 处理后的PhotoelectricData对象，处理失败时返回null
     */
    public PhotoelectricData handleDataWithReturn(UdpData data, String originalDeviceId) {
        if (data == null || data.getData() == null) {
            log.error("Received null data for device {}", originalDeviceId);
            return null;
        }

        try {
            // 更新BaseCache中的接收消息
            byte[] receivedData = data.getData();
            log.debug("Received data for device {}: {}", originalDeviceId, bytesToHexString(BaseCache.receiveMessage));
            if (receivedData.length > 0) {
                BaseCache.receiveMessage = receivedData.clone();  // 使用clone避免引用问题
                log.debug("Updated BaseCache.receiveMessage for device {}", originalDeviceId);
            }

            // 处理设备数据
            GdToControl gdResponse = new GdToControl(receivedData);
            PhotoelectricData photoData = buildPhotoelectricData(originalDeviceId, gdResponse);
            forwardData(photoData);

            return photoData;
        } catch (Exception e) {
            log.error("Error processing data for device {}: {}", originalDeviceId, e.getMessage(), e);
            return null;
        }
    }

    public PhotoelectricData buildPhotoelectricData(String deviceId, GdToControl gdResponse) {
        PhotoelectricData data = new PhotoelectricData();

        // 基本信息
        data.setDeviceId(deviceId);
        data.setTimestamp(LocalDateTime.now());

        // 状态信息
        StatusWord1 status1 = gdResponse.getStatusWord1();
        StatusWord2 status2 = gdResponse.getStatusWord2();
        StatusWord5 status5 = gdResponse.getStatusWord5();

        // 使用现有的方法获取状态
        data.setAutoMode(status1.getWorkWay() == 0 ? "自动" : "人工");  // 0=自动，1=人工
        data.setTrackingStatus(getTrackStatusString(status2.getTrackStatus()));
        data.setTrackingChannel(status2.getTrackChannel() == 0 ? "电视" : "红外");
        data.setServoPowerStatus(status5.getPowerOnStatus()== 0 ? "关机" : "开机");
        data.setServoReadyStatus(status5.getRangingStatus() == 0 ? "停止" : "发射");

        // 添加新的状态信息0关机好 1正在开机 2开机好 3正在关机
        data.setIsCorrelation(status2.getTrackAlgorithm() == 0 ? "质心" : "相关");  // 跟踪算法
        data.setIsPolarityBlack(status2.getTargetPolarity() == 0 ? "白目标" : "黑目标");  // 目标极性
        data.setServerPowerStatus(getPowerOnStatus(status1.getPowerOnStatus()));  // 伺服电源状态
        data.setLaserEnergy(status5.getLaserFrequency());  // 激光能量

        // 测量数据
        data.setLaserDistance(gdResponse.getLaserDistance());
        data.setAzimuthAngle(gdResponse.getGdAzimuth());
        data.setPitchAngle(gdResponse.getGdPitchAngle());
        data.setAzimuthSpeed(gdResponse.getGyroAzimuthSpeed());
        data.setPitchSpeed(gdResponse.getGyroPitchAngleSpeed());
        data.setAzimuthError(gdResponse.getAzimuthTrackingError());
        data.setPitchError(gdResponse.getPitchTrackingError());

        // 视频流信息
        setVideoStreamInfo(data);

        return data;
    }

    private String getTrackStatusString(int status) {
        switch (status) {
            case 0:
                return "LOST";       // 目标丢失
            case 1:
                return "TRACKING";   // 捕获好
            case 2:
                return "SEARCHING";  // 记忆跟踪
            default:
                return "UNKNOWN";
        }
    }
    private String getPowerOnStatus(int status) {
        switch (status) {
            case 0:
                return "关机好";       // 关机好
            case 1:
                return "正在开机";   // 正在开机
            case 2:
                return "开机好";  // 开机好
            case 3:
                return "正在关机";  // 正在关机
            default:
                return "UNKNOWN";
        }
    }
    private void setVideoStreamInfo(PhotoelectricData data) {
        data.setVisibleLightUrl(visibleLightUrl);
        data.setVisibleLightStatus(isStreamActive(visibleLightGrabber));
        data.setVisibleLightFrameCount(visibleLightFrameCount.get());

        if (visibleLightGrabber != null) {
            data.setWidth(visibleLightGrabber.getImageWidth());
            data.setHeight(visibleLightGrabber.getImageHeight());
            data.setFps((int) visibleLightGrabber.getVideoFrameRate());
            data.setCodec(visibleLightGrabber.getVideoCodecName());
            data.setResolution(data.getWidth() + "x" + data.getHeight());
        }
    }

    private void forwardData(PhotoelectricData data) {
        ObjectNode jsonData = PhotoelectricDataWrapper.wrapDeviceStatusData(data);
        if (jsonData != null) {
            dataForwardStrategy.forward(jsonData);
            log.debug("Successfully forwarded data for device: {}", data.getDeviceId());
        }
    }

    /**
     * 提取方位角和俯仰角数据
     * @param data 光电设备数据
     * @return 包含方位角和俯仰角的数组 [azimuthAngle, pitchAngle]，如果提取失败返回null
     */
    public double[] extractAngleData(PhotoelectricData data) {
        try {
            ObjectNode jsonData = PhotoelectricDataWrapper.wrapDeviceStatusData(data);
            if (jsonData == null) {
                log.warn("Failed to wrap device status data for device: {}", data.getDeviceId());
                return null;
            }

            // 获取measurement节点
            ObjectNode measurementNode = (ObjectNode) jsonData.get("measurement");
            if (measurementNode == null) {
                log.warn("Measurement node not found in jsonData for device: {}", data.getDeviceId());
                return null;
            }

            // 提取azimuthAngle和pitchAngle
            double azimuthAngle = measurementNode.get("azimuthAngle").asDouble();
            double pitchAngle = measurementNode.get("pitchAngle").asDouble();

            log.debug("Extracted angles for device {}: azimuth={}, pitch={}",
                data.getDeviceId(), azimuthAngle, pitchAngle);

            return new double[]{azimuthAngle, pitchAngle};
        } catch (Exception e) {
            log.error("Error extracting angle data for device {}: {}", data.getDeviceId(), e.getMessage(), e);
            return null;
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

    public void updateAndForwardRtspData(String deviceId) {
        PhotoelectricData data = PhotoelectricData.builder()
            .deviceId(deviceId)
            .timestamp(LocalDateTime.now())
            .visibleLightUrl(visibleLightUrl)
            .visibleLightStatus(isStreamActive(visibleLightGrabber))
            .visibleLightFrameCount(visibleLightFrameCount.get())
            .build();

        setVideoStreamInfo(data);
        forwardData(data);
    }
}
