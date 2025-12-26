package org.datacenter.parsedata.device.photoelectric.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.datacenter.parsedata.udp.UdpData;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.LocalDateTime;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricData;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import java.util.concurrent.atomic.AtomicLong;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricDataWrapper;

import org.datacenter.parsedata.util.ModbusCrcUtil;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * @author : [dou427]
 * @description : 光电设备第二种协议数据处理服务
 * 基于协议文档实现17字节UDP报文格式的数据解析和处理
 */
@Slf4j
@Service
public class DataProcessingServiceV2 {
    private final DataForwardStrategy dataForwardStrategy;

    private String deviceId;
    private String visibleLightUrl;
    private FFmpegFrameGrabber visibleLightGrabber;
    private final AtomicLong visibleLightFrameCount = new AtomicLong(0);

    // 协议常量
    private static final byte HEADER_BYTE1 = (byte) 0x7F;
    private static final byte HEADER_BYTE2 = (byte) 0x7F;
    private static final byte HEADER_BYTE3 = (byte) 0x01;
    private static final int PACKET_SIZE = 17;

    public DataProcessingServiceV2(DataForwardStrategy dataForwardStrategy) {
        this.dataForwardStrategy = dataForwardStrategy;
    }

    public void initialize(String deviceId, String visibleLightUrl, FFmpegFrameGrabber grabber) {
        this.deviceId = deviceId;
        this.visibleLightUrl = visibleLightUrl;
        this.visibleLightGrabber = grabber;
        log.info("DataProcessingServiceV2 initialized for device: {} with protocol V2", deviceId);
    }

    /**
     * 验证是否为有效的第二种协议数据包
     */
    public boolean isValidV2Packet(byte[] data) {
        if (data == null || data.length != PACKET_SIZE) {
            return false;
        }

        // 验证报头
        if (data[0] != HEADER_BYTE1 || data[1] != HEADER_BYTE2 || data[2] != HEADER_BYTE3) {
            return false;
        }

        // 验证CRC校验
        return ModbusCrcUtil.verifyUdpCrc(data);
    }

    /**
     * 处理UDP数据
     */
    public void handleData(UdpData data, String originalDeviceId) {
        if (data == null || data.getData() == null) {
            log.error("Received null data for device {}", originalDeviceId);
            return;
        }

        try {
            byte[] receivedData = data.getData();
            
            // 验证第二种协议数据格式
            if (!isValidV2Packet(receivedData)) {
                log.warn("Invalid V2 protocol data received for device {}", originalDeviceId);
                return;
            }

            // 解析控制命令
            ModbusCrcUtil.UdpPacketData packetData = ModbusCrcUtil.parseUdpPacket(receivedData);
            if (packetData != null) {
                processV2Command(originalDeviceId, packetData);
            }

        } catch (Exception e) {
            log.error("Error processing V2 data for device {}: {}", originalDeviceId, e.getMessage(), e);
        }
    }

    /**
     * 处理V2协议命令
     */
    private void processV2Command(String deviceId, ModbusCrcUtil.UdpPacketData packetData) {
        int frameId = packetData.getDataFrameIdAsInt();
        byte[] data = packetData.getData();

        log.info("Processing V2 command for device {}: frameId=0x{}, data={}", 
            deviceId, String.format("%08X", frameId), bytesToHexString(data));

        // 根据数据帧ID分发处理
        switch (frameId) {
            // 稳定平台返回水平角和俯仰角 (第一帧)
            case 0x47221000 -> processAngleData1(deviceId, data);
            // 稳定平台返回水平角和俯仰角 (第二帧) 
            case 0x47221001 -> processAngleData2(deviceId, data);
            // 平台归零反馈
            case 0x5B221008 -> processZeroFeedback(deviceId, data);
            // 零位反馈
            case 0x5B221009 -> processZeroPositionFeedback(deviceId, data);
            // 单次自检反馈
            case 0x5B221010 -> processSelfCheckFeedback(deviceId, data);
            // 补零漂反馈
            case 0x5B221011 -> processDriftCompensationFeedback(deviceId, data);
            // 激光连续测距反馈
            case 0x3A700208 -> processLaserRangingFeedback(deviceId, data);
            // 载荷数据上报 (第一帧)
            case 0x7A221000 -> processPayloadData1(deviceId, data);
            // 载荷数据上报 (第二帧)
            case 0x7A221001 -> processPayloadData2(deviceId, data);
            // 载荷数据上报 (第三帧)
            case 0x7A221002 -> processPayloadData3(deviceId, data);
            // 载荷数据上报 (第四帧)
            case 0x7A221003 -> processPayloadData4(deviceId, data);
            default -> processGenericCommand(deviceId, frameId, data);
        }
    }

    /**
     * 处理稳定平台返回角度数据 (第一帧)
     */
    private void processAngleData1(String deviceId, byte[] data) {
        if (data.length < 8) return;

        try {
            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);

            // 跳过前3个字节
            buffer.position(3);
            
            // 水平角 (3字节，低8位、中8位、高3位)
            int azimuthLow = buffer.get() & 0xFF;
            int azimuthMid = buffer.get() & 0xFF;
            int azimuthHigh = buffer.get() & 0x07; // 只取低3位
            int azimuthRaw = azimuthLow | (azimuthMid << 8) | (azimuthHigh << 16);
            
            // 俯仰角低8位
            int elevationLow = buffer.get() & 0xFF;
            
            // 俯仰角中8位
            int elevationMid = buffer.get() & 0xFF;

            // 转换角度值 (-179~179, -90~120)
            double azimuth = convertAzimuthAngle(azimuthRaw);
            double elevation = convertElevationAngle((elevationMid << 8) | elevationLow);

            log.info("Angle data 1 for device {}: azimuth={}, elevation={}", 
                deviceId, azimuth, elevation);

            // 创建光电数据对象并转发
            PhotoelectricData photoData = createPhotoelectricData(deviceId);
            photoData.setAzimuthAngle(azimuth);
            photoData.setPitchAngle(elevation);
            
            forwardData(photoData);

        } catch (Exception e) {
            log.error("Error processing angle data 1 for device {}: {}", deviceId, e.getMessage());
        }
    }

    /**
     * 处理稳定平台返回角度数据 (第二帧)
     */
    private void processAngleData2(String deviceId, byte[] data) {
        if (data.length < 8) return;

        try {
            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);

            // 俯仰角高3位
            int elevationHigh = buffer.get() & 0x07;
            
            // 可见光光标坐标
            int visibleCursorX = buffer.get() & 0xFF;
            int visibleCursorY = buffer.get() & 0xFF;
            
            // 红外光标坐标
            int irCursorX = buffer.get() & 0xFF;
            int irCursorY = buffer.get() & 0xFF;
            
            // 舱状态
            int cabinStatus = buffer.get() & 0xFF;
            
            // 伺服状态
            int servoStatus = buffer.get() & 0xFF;

            log.info("Angle data 2 for device {}: elevationHigh={}, cabin={}, servo=0x{}", 
                deviceId, elevationHigh, cabinStatus, String.format("%02X", servoStatus));

            // 解析伺服状态
            boolean servoOn = (servoStatus & 0x80) == 0; // Bit7: 0为开，1为关
            
            PhotoelectricData photoData = createPhotoelectricData(deviceId);
            photoData.setServoPowerStatus(servoOn ? "开机" : "关机");
            
            forwardData(photoData);

        } catch (Exception e) {
            log.error("Error processing angle data 2 for device {}: {}", deviceId, e.getMessage());
        }
    }

    /**
     * 处理平台归零反馈
     */
    private void processZeroFeedback(String deviceId, byte[] data) {
        log.info("Platform zero feedback received for device: {}", deviceId);
        
        PhotoelectricData photoData = createPhotoelectricData(deviceId);
        photoData.setTrackingStatus("ZERO_COMPLETED");
        forwardData(photoData);
    }

    /**
     * 处理零位反馈
     */
    private void processZeroPositionFeedback(String deviceId, byte[] data) {
        log.info("Zero position feedback received for device: {}", deviceId);
        
        PhotoelectricData photoData = createPhotoelectricData(deviceId);
        photoData.setTrackingStatus("ZERO_POSITION_SET");
        forwardData(photoData);
    }

    /**
     * 处理单次自检反馈
     */
    private void processSelfCheckFeedback(String deviceId, byte[] data) {
        if (data.length < 7) return;

        try {
            int statusByte = data[6] & 0xFF;
            
            StringBuilder status = new StringBuilder("自检状态: ");
            status.append((statusByte & 0x80) != 0 ? "俯仰电机正常 " : "俯仰电机故障 ");
            status.append((statusByte & 0x40) != 0 ? "水平电机正常 " : "水平电机故障 ");
            status.append((statusByte & 0x20) != 0 ? "俯仰码盘正常 " : "俯仰码盘故障 ");
            status.append((statusByte & 0x10) != 0 ? "水平码盘正常 " : "水平码盘故障 ");
            status.append((statusByte & 0x08) != 0 ? "俯仰陀螺正常 " : "俯仰陀螺故障 ");
            status.append((statusByte & 0x04) != 0 ? "水平陀螺正常" : "水平陀螺故障");

            log.info("Self check feedback for device {}: {}", deviceId, status.toString());

            PhotoelectricData photoData = createPhotoelectricData(deviceId);
            photoData.setTrackingStatus(status.toString());
            forwardData(photoData);

        } catch (Exception e) {
            log.error("Error processing self check feedback for device {}: {}", deviceId, e.getMessage());
        }
    }

    /**
     * 处理补零漂反馈
     */
    private void processDriftCompensationFeedback(String deviceId, byte[] data) {
        log.info("Drift compensation feedback received for device: {}", deviceId);
        
        PhotoelectricData photoData = createPhotoelectricData(deviceId);
        photoData.setTrackingStatus("DRIFT_COMPENSATION_COMPLETED");
        forwardData(photoData);
    }

    /**
     * 处理激光连续测距反馈
     */
    private void processLaserRangingFeedback(String deviceId, byte[] data) {
        if (data.length < 8) return;

        try {
            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);

            buffer.position(2); // 跳过前两个字节
            
            // 测距值 (整数部分高低字节 + 小数部分)
            int rangeHigh = buffer.get() & 0xFF;
            int rangeLow = buffer.get() & 0xFF;
            int rangeDecimal = buffer.get() & 0xFF;
            
            double distance = ((rangeHigh << 8) | rangeLow) + (rangeDecimal / 10.0);
            
            // 激光多目标指示
            int multiTargetFlag = buffer.get() & 0xFF;
            // 测距状态
            int rangingStatus = buffer.get() & 0xFF;
            // 状态字
            int statusWord = buffer.get() & 0xFF;

            String targetStatus = switch (multiTargetFlag) {
                case 0 -> "单目标";
                case 1 -> "有前目标";
                case 2 -> "有后目标";
                case 3 -> "有前后目标";
                case 4 -> "测距无效";
                default -> "未知状态";
            };

            String rangingMode = (rangingStatus == 0) ? "单次测距" : "连续测距";
            String laserStatus = (statusWord == 1) ? "有激光" : "无激光";

            log.info("Laser ranging feedback for device {}: distance={}m, target={}, mode={}, laser={}", 
                deviceId, distance, targetStatus, rangingMode, laserStatus);

            PhotoelectricData photoData = createPhotoelectricData(deviceId);
            photoData.setLaserDistance(distance);
            photoData.setTrackingStatus(String.format("%s %s %s", targetStatus, rangingMode, laserStatus));
            
            forwardData(photoData);

        } catch (Exception e) {
            log.error("Error processing laser ranging feedback for device {}: {}", deviceId, e.getMessage());
        }
    }

    /**
     * 处理载荷数据上报 (第一帧)
     */
    private void processPayloadData1(String deviceId, byte[] data) {
        if (data.length < 8) return;

        try {
            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);

            buffer.position(3); // 跳过前3个字节
            
            // D0状态字节
            int statusByte = buffer.get() & 0xFF;
            
            // 可见光方位视场角
            int visibleAzimuthFov = buffer.getShort() & 0xFFFF;
            
            // 可见光俯仰视场角低字节
            int visibleElevationFovLow = buffer.get() & 0xFF;

            log.info("Payload data 1 for device {}: status=0x{}, azimuthFov={}, elevationFovLow={}", 
                deviceId, String.format("%02X", statusByte), visibleAzimuthFov, visibleElevationFovLow);

            PhotoelectricData photoData = createPhotoelectricData(deviceId);
            // 解析状态字节中的信息
            parsePayloadStatus(photoData, statusByte);
            
            forwardData(photoData);

        } catch (Exception e) {
            log.error("Error processing payload data 1 for device {}: {}", deviceId, e.getMessage());
        }
    }

    /**
     * 处理载荷数据上报 (第二帧)
     */
    private void processPayloadData2(String deviceId, byte[] data) {
        if (data.length < 8) return;

        try {
            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);

            // 可见光俯仰视场角高字节
            int visibleElevationFovHigh = buffer.get() & 0xFF;
            
            // 可见光焦距
            int visibleFocalLength = buffer.getShort() & 0xFFFF;
            
            // D1红外变倍状态
            int irZoomStatus = buffer.get() & 0xFF;
            
            // 红外焦距
            int irFocalLength = buffer.getShort() & 0xFFFF;
            
            // 红外温度值
            int irTemperature = buffer.get() & 0xFF;

            double actualVisibleFocal = visibleFocalLength / 100.0;
            double actualIrFocal = irFocalLength / 100.0;
            int actualTemperature = irTemperature - 100;

            String irZoomStatusStr = switch (irZoomStatus) {
                case 0x00 -> "1X宽视场";
                case 0x01 -> "3X窄视场";
                case 0x02 -> "6X 2倍电子变倍";
                case 0x03 -> "12X 4倍电子变倍";
                default -> "未知变倍状态";
            };

            log.info("Payload data 2 for device {}: visibleFocal={}mm, irFocal={}mm, irZoom={}, temp={}°C", 
                deviceId, actualVisibleFocal, actualIrFocal, irZoomStatusStr, actualTemperature);

            PhotoelectricData photoData = createPhotoelectricData(deviceId);
            // 这里可以设置焦距和温度等信息
            
            forwardData(photoData);

        } catch (Exception e) {
            log.error("Error processing payload data 2 for device {}: {}", deviceId, e.getMessage());
        }
    }

    /**
     * 处理载荷数据上报 (第三帧)
     */
    private void processPayloadData3(String deviceId, byte[] data) {
        if (data.length < 8) return;

        try {
            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);

            // 极性状态
            int polarityStatus = buffer.get() & 0xFF;
            
            buffer.position(4); // 跳过预留字节
            
            // 红外方位视场角
            int irAzimuthFov = buffer.getShort() & 0xFFFF;
            
            // 红外俯仰视场角
            int irElevationFov = buffer.getShort() & 0xFFFF;

            String polarityStr = (polarityStatus == 0) ? "白热" : "黑热";

            log.info("Payload data 3 for device {}: polarity={}, irAzimuthFov={}, irElevationFov={}", 
                deviceId, polarityStr, irAzimuthFov, irElevationFov);

            PhotoelectricData photoData = createPhotoelectricData(deviceId);
            photoData.setIsPolarityBlack(polarityStr);
            
            forwardData(photoData);

        } catch (Exception e) {
            log.error("Error processing payload data 3 for device {}: {}", deviceId, e.getMessage());
        }
    }

    /**
     * 处理载荷数据上报 (第四帧)
     */
    private void processPayloadData4(String deviceId, byte[] data) {
        if (data.length < 8) return;

        try {
            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);

            // 激光出光状态
            int laserOutputStatus = buffer.get() & 0xFF;
            // 激光主波状态
            int laserMainWaveStatus = buffer.get() & 0xFF;
            // 激光回波状态
            int laserEchoStatus = buffer.get() & 0xFF;
            // 白光调焦电压
            int visibleFocusVoltage = buffer.get() & 0xFF;
            // 红外调焦电压
            int irFocusVoltage = buffer.get() & 0xFF;

            String outputStatus = (laserOutputStatus == 1) ? "有出光" : "无出光";
            String mainWaveStatus = (laserMainWaveStatus == 1) ? "有主波" : "无主波";
            String echoStatus = (laserEchoStatus == 1) ? "有回波" : "无回波";

            log.info("Payload data 4 for device {}: laser={}, mainWave={}, echo={}, visibleVoltage={}, irVoltage={}", 
                deviceId, outputStatus, mainWaveStatus, echoStatus, visibleFocusVoltage, irFocusVoltage);

            PhotoelectricData photoData = createPhotoelectricData(deviceId);
            photoData.setTrackingStatus(String.format("激光: %s %s %s", outputStatus, mainWaveStatus, echoStatus));
            
            forwardData(photoData);

        } catch (Exception e) {
            log.error("Error processing payload data 4 for device {}: {}", deviceId, e.getMessage());
        }
    }

    /**
     * 处理通用命令
     */
    private void processGenericCommand(String deviceId, int frameId, byte[] data) {
        log.info("Processing generic command for device {}: frameId=0x{}, data={}", 
            deviceId, String.format("%08X", frameId), bytesToHexString(data));
    }

    /**
     * 解析载荷状态字节
     */
    private void parsePayloadStatus(PhotoelectricData photoData, int statusByte) {
        // 位0-1: 透雾状态
        int fogStatus = statusByte & 0x03;
        String fogMode = switch (fogStatus) {
            case 0 -> "透雾关闭";
            case 1 -> "光学透雾开";
            case 2 -> "电子透雾开";
            case 3 -> "光学+电子透雾开";
            default -> "未知透雾状态";
        };

        // 位2-3: 可见光数字变倍
        int digitalZoom = (statusByte >> 2) & 0x03;
        String zoomMode = switch (digitalZoom) {
            case 0 -> "关闭放大";
            case 1 -> "2倍放大";
            case 2 -> "4倍放大";
            default -> "未知放大倍数";
        };

        // 位4-6: 电子透雾等级
        int fogLevel = (statusByte >> 4) & 0x07;

        log.debug("Payload status - fog: {}, zoom: {}, fogLevel: {}", fogMode, zoomMode, fogLevel);
    }

    /**
     * 创建基础的PhotoelectricData对象
     */
    private PhotoelectricData createPhotoelectricData(String deviceId) {
        PhotoelectricData photoData = new PhotoelectricData();
        photoData.setDeviceId(deviceId);
        photoData.setTimestamp(LocalDateTime.now());
        setVideoStreamInfo(photoData);
        return photoData;
    }

    /**
     * 设置视频流信息
     */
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

    /**
     * 转发数据
     */
    private void forwardData(PhotoelectricData data) {
        ObjectNode jsonData = PhotoelectricDataWrapper.wrapDeviceStatusData(data);
        if (jsonData != null) {
            jsonData.put("protocolVersion", "V2");
            dataForwardStrategy.forward(jsonData);
            log.debug("Successfully forwarded V2 data for device: {}", data.getDeviceId());
        }
    }

    /**
     * 转换方位角 (-179~179度)
     */
    private double convertAzimuthAngle(int rawValue) {
        // 根据具体的编码规则转换
        if (rawValue > 0x7FFFFF) {
            return rawValue - 0x1000000; // 负数补码
        }
        return rawValue;
    }

    /**
     * 转换俯仰角 (-90~120度)
     */
    private double convertElevationAngle(int rawValue) {
        // 根据具体的编码规则转换
        if (rawValue > 0x7FFF) {
            return rawValue - 0x10000; // 负数补码
        }
        return rawValue;
    }

    /**
     * 检查流是否活跃
     */
    private boolean isStreamActive(FFmpegFrameGrabber grabber) {
        if (grabber == null) return false;
        try {
            return grabber.grab() != null;
        } catch (Exception e) {
            log.warn("Error checking V2 stream status: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 字节数组转十六进制字符串
     */
    private String bytesToHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }

    /**
     * 增加帧计数
     */
    public void incrementFrameCount() {
        visibleLightFrameCount.incrementAndGet();
    }

    /**
     * 处理UDP数据并返回PhotoelectricData对象（兼容V1接口）
     */
    public PhotoelectricData handleDataWithReturn(UdpData data, String originalDeviceId) {
        if (data == null || data.getData() == null) {
            log.error("Received null data for device {}", originalDeviceId);
            return null;
        }

        try {
            // 验证V2协议数据格式
            if (!isValidV2Packet(data.getData())) {
                log.warn("Invalid V2 protocol data received for device {}", originalDeviceId);
                return null;
            }

            // 处理V2数据
            handleData(data, originalDeviceId);
            
            // 返回基础的光电数据对象
            PhotoelectricData photoData = createPhotoelectricData(originalDeviceId);
            return photoData;

        } catch (Exception e) {
            log.error("Error processing V2 data for device {}: {}", originalDeviceId, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 更新并转发RTSP数据
     */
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

    /**
     * 获取协议版本
     */
    public String getProtocolVersion() {
        return "V2";
    }
}
