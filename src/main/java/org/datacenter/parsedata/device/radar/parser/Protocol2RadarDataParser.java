package org.datacenter.parsedata.device.radar.parser;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.radar.RadarData;
import org.datacenter.parsedata.device.radar.RadarDataParserStrategy;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class Protocol2RadarDataParser implements RadarDataParserStrategy {
    
    private static final short FRAME_HEADER = (short) 0xAA55;
    private static final short DATA_TYPE = (short) 0x01FF;

    @Override
    public RadarData parseData(byte[] data) {
        try {
            if (data == null || data.length < 16) {
                log.error("Invalid data length: {}", data == null ? "null" : data.length);
                return null;
            }

            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);

            // 解析帧头
            short frameHeader = buffer.getShort();
            if (frameHeader != FRAME_HEADER) {
                log.error("Invalid frame header: 0x{}", String.format("%04X", frameHeader));
                return null;
            }

            // 解析数据类型
            short dataType = buffer.getShort();
            if (dataType != DATA_TYPE) {
                log.error("Invalid data type: 0x{}", String.format("%04X", dataType));
                return null;
            }

            // 解析帧计数
            int frameCount = buffer.getInt();
            log.debug("Frame count: {}", frameCount);

            // 读取设备ID长度
            short deviceIdLength = buffer.getShort();
            if (deviceIdLength <= 0 || deviceIdLength > 100) {
                log.error("Invalid device ID length: {}", deviceIdLength);
                return null;
            }

            // 读取设备ID
            byte[] deviceIdBytes = new byte[deviceIdLength];
            buffer.get(deviceIdBytes);
            String deviceId = new String(deviceIdBytes);
            log.debug("Device ID: {} (hex: {})", deviceId, bytesToHex(deviceIdBytes));

            // 检查剩余字节数
            if (buffer.remaining() < 20) { // 至少需要5个float/int (4字节each) + 校验和(4字节)
                log.error("Insufficient remaining data: {} bytes", buffer.remaining());
                return null;
            }

            // 创建雷达数据对象
            RadarData radarData = new RadarData();
            radarData.setDeviceId(deviceId);
            radarData.setProtocolType("Protocol2");
            radarData.setTimestamp(LocalDateTime.now());

            // 读取基本数据
            float distance = buffer.getFloat();
            float azimuth = buffer.getFloat();
            float elevation = buffer.getFloat();
            float velocity = buffer.getFloat();
            int signalStrength = buffer.getInt();

            log.debug("Data values: distance={}, azimuth={}, elevation={}, velocity={}, signalStrength={}", 
                distance, azimuth, elevation, velocity, signalStrength);

            // 设置数据到雷达数据对象
            radarData.setTargets(new ArrayList<>()); // 初始化目标列表

            // 验证校验和
            if (buffer.remaining() >= 4) {
                int expectedChecksum = buffer.getInt();
                int calculatedChecksum = calculateChecksum(data, buffer.position() - 4);
                log.debug("Checksum: expected=0x{}, calculated=0x{}", 
                    String.format("%08X", expectedChecksum),
                    String.format("%08X", calculatedChecksum));
                
                if (expectedChecksum != calculatedChecksum) {
                    log.error("Checksum mismatch");
                    return null;
                }
            } else {
                log.error("Missing checksum");
                return null;
            }

            log.info("Successfully parsed Protocol2 data for device: {}", deviceId);
            return radarData;

        } catch (Exception e) {
            log.error("Error parsing Protocol2 data: {} (hex: {})", 
                e.getMessage(), 
                bytesToHex(data));
            return null;
        }
    }

    private String bytesToHex(byte[] bytes) {
        if (bytes == null) return "null";
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            hexString.append(String.format("%02X ", b));
        }
        return hexString.toString().trim();
    }

    private int calculateChecksum(byte[] data, int length) {
        int sum = 0;
        for (int i = 0; i < length; i++) {
            sum += data[i] & 0xFF;
        }
        return sum;
    }
} 