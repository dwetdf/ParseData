package org.datacenter.parsedata.device.photoelectric.parser;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.photoelectric.parser.data.CheckStatus;
import org.datacenter.parsedata.device.photoelectric.parser.data.PhotoelectricResponse;
import org.datacenter.parsedata.device.photoelectric.parser.data.ServoStatus;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
/**
 * @author : [dou427]
 * @description : 光电设备数据解析
 */
@Slf4j
public class PhotoelectricParser {
    // 帧头定义
    private static final short FRAME_HEADER = (short) 0x0520;
    public static PhotoelectricResponse parseResponse(byte[] data) {
        if (data == null || data.length < 66) {  // 66个字节的固定长度
            log.error("Invalid response data length: {}", data == null ? 0 : data.length);
            return null;
        }

        try {
            ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
            PhotoelectricResponse response = new PhotoelectricResponse();

            // 解析报文头
            response.setHeader(buffer.getShort());
            if (response.getHeader() != FRAME_HEADER) {
                log.error("Invalid frame header: 0x{}", String.format("%04X", response.getHeader()));
                return null;
            }

            // 解析基本信息
            response.setLength(buffer.getShort());
            response.setSequence(buffer.getShort());

            // 解析状态字
            response.setStatusWords(new short[6]);
            for (int i = 0; i < 6; i++) {
                response.getStatusWords()[i] = buffer.getShort();
            }

            // 解析效能字
            response.setEffectWords(new short[4]);
            for (int i = 0; i < 4; i++) {
                response.getEffectWords()[i] = buffer.getShort();
            }

            // 解析编号
            response.setNumber(buffer.getShort());

            // 解析测量数据
            response.setLaserDistance(buffer.getShort());
            response.setGdAzimuth(buffer.getShort());
            response.setGdPitch(buffer.getShort());
            response.setTargetAzimuthSpeed(buffer.getShort());
            response.setTargetPitchSpeed(buffer.getShort());
            response.setAzimuthError(buffer.getShort());
            response.setPitchError(buffer.getShort());
            response.setFieldAzimuth(buffer.getShort());
            response.setFieldPitch(buffer.getShort());
            response.setAzimuthPosition(buffer.getShort());
            response.setPitchPosition(buffer.getShort());
            response.setNavigationDistance(buffer.getShort());
            response.setNavigationAzimuth(buffer.getShort());
            response.setNavigationPitch(buffer.getShort());
            response.setNavigationAzimuthSpeed(buffer.getShort());
            response.setNavigationPitchSpeed(buffer.getShort());

            // 校验
            response.setChecksum(buffer.get());

            // 验证校验和
            if (!validateChecksum(data)) {
                log.error("Checksum validation failed");
                return null;
            }

            log.debug("Parsed response: {}", response);
            return response;

        } catch (Exception e) {
            log.error("Error parsing response data: {}", e.getMessage());
            return null;
        }
    }

    // 校验和验证
    private static boolean validateChecksum(byte[] data) {
        if (data.length < 2) return false;
        
        byte calculatedSum = 0;
        // 除最后一个字节外的所有数据进行异或运算
        for (int i = 0; i < data.length - 1; i++) {
            calculatedSum ^= data[i];
        }
        
        return calculatedSum == data[data.length - 1];
    }

    // 工具方法：将原始数据转换为实际值
    public static double convertLaserDistance(short raw) {
        return raw * 1.0;  // 米
    }

    public static double convertAngle(short raw) {
        return raw * (180.0 / 32768.0);  // 角度转换
    }

    public static double convertSpeed(short raw) {
        return raw * (180.0 / 32768.0);  // 角速度转换
    }

    public static double convertError(short raw) {
        return raw * 0.01;  // 误差转换
    }
} 