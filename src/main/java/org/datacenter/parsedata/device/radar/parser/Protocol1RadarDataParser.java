package org.datacenter.parsedata.device.radar.parser;

import org.datacenter.parsedata.util.CrcUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.radar.RadarData;
import org.datacenter.parsedata.device.radar.RadarDataParserStrategy;
import org.datacenter.parsedata.device.radar.data.RadarTarget;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 协议1雷达数据解析器
 * 负责解析特定格式的雷达二进制数据包
 *
 * @author [dou427]
 */
@Slf4j
@Component
public class Protocol1RadarDataParser implements RadarDataParserStrategy {

    /**
     * 解析雷达数据
     * @param data 二进制雷达数据
     * @return 解析后的雷达数据对象
     */
    public RadarData parseData(byte[] data) {
        if (data == null || data.length == 0) {
            log.warn("Radar data is null or empty");
            return null;
        }

        ByteBuffer buffer = ByteBuffer.wrap(data);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        try {
            // 检查数据长度是否足够解析基本头部信息
            if (buffer.remaining() < 16) {
                throw new IllegalArgumentException("Data too short for radar frame header");
            }

            // 解析帧头
            int frameHeader = buffer.getInt(); // 修正：使用getInt()而不是getShort()
            if (frameHeader != 0xff0255aa) {
                log.warn("Invalid frame header: 0x{}", Integer.toHexString(frameHeader));
                throw new IllegalArgumentException("Invalid frame header");
            }

            // 解析帧计数
            int frameCount = buffer.getInt();

            // 解析内容长度
            int frameLength = buffer.getInt();

            // 验证数据长度
            if (buffer.remaining() < frameLength) {
                throw new IllegalArgumentException("Data length insufficient for declared frame length");
            }

            // 解析帧内容
            float searchDirection = buffer.getFloat();      // 搜索方位
            buffer.get();                                   // 备用字节
            byte targetFrameType = buffer.get();            // 目标帧类型
            buffer.getShort();                              // 备用字节
            int searchCycle = buffer.getInt();              // 搜索周期
            int currentPulseGroupNumber = buffer.getInt();  // 当前脉冲组号
            int targetCount = buffer.getShort() & 0xFFFF;   // 当前目标数目（无符号）
            buffer.getShort();                              // 备用字节

            log.debug("Frame header parsed - Count: {}, Length: {}, Targets: {}",
                     frameCount, frameLength, targetCount);

            // 目标解析
            List<RadarTarget> targets = new ArrayList<>();

            for (int i = 0; i < targetCount; i++) {
                // 检查剩余数据是否足够解析一个目标
                if (buffer.remaining() < 212) {
                    log.warn("Not enough data to read target {}/{}, remaining: {}",
                            i + 1, targetCount, buffer.remaining());
                    break;
                }

                RadarTarget target = parseRadarTarget(buffer);
                if (target != null && isValidTarget(target)) {
                    targets.add(target);
                }
            }

            // 解析帧尾信息
            if (buffer.remaining() >= 4) {
                byte radarFlag = buffer.get();       // 雷达标识
                byte majorVersion = buffer.get();    // 协议主版本号
                byte subVersion = buffer.get();      // 协议子版本号
                byte crc = buffer.get();             // CRC校验

                // CRC校验
                if (!CrcUtil.verifyCrc(data, crc)) {
                    log.error("CRC check failed for radar data, discarding data packet");
                    return null;
                }

                log.debug("Frame parsed successfully - Version: {}.{}, Targets found: {}",
                         majorVersion, subVersion, targets.size());
            }

            // 创建并返回雷达数据对象
            RadarData radarData = new RadarData();
            radarData.setFrameCount(frameCount);
            radarData.setSearchDirection(searchDirection);
            // 注意：如果RadarData类没有对应的setter方法，可能需要添加或使用其他方式设置
            // radarData.setTargetFrameType(targetFrameType);
            // radarData.setSearchCycle(searchCycle);
            // radarData.setCurrentPulseGroupNumber(currentPulseGroupNumber);
            radarData.setTargets(targets);
            radarData.setTimestamp(LocalDateTime.now());

            log.debug("Created RadarData with {} targets, frameCount: {}", targets.size(), frameCount);
            return radarData;

        } catch (Exception e) {
            log.error("Error parsing radar data: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 解析单个雷达目标
     * @param buffer 数据缓冲区
     * @return 雷达目标对象
     */
    private RadarTarget parseRadarTarget(ByteBuffer buffer) {
        try {
            RadarTarget target = new RadarTarget();

            // 航迹删除标识
            int deleteFlag = buffer.getShort() & 0xFFFF;
            target.setIsDelete(deleteFlag == 0x01 ? 1 : 0);

            // 航迹编号
            target.setTargetId(buffer.getShort() & 0xFFFF);

            // 跳过一些字段
            int lostCount = buffer.getShort();              // 丢失计数
            int lostReason = buffer.getShort();             // 丢失原因
            float updateTime = buffer.getFloat();           // 更新时间
            float energy = buffer.getFloat();               // 能量

            // 主要目标信息
            target.setSnr(buffer.getFloat());               // 信噪比
            target.setSpeed(buffer.getFloat());             // 速度
            target.setRange(buffer.getFloat());             // 距离
            target.setAzimuth2(buffer.getFloat());          // 方位角
            target.setPitch(buffer.getFloat());             // 俯仰角
            target.setAltitude(buffer.getFloat() + 10);     // 高度（加偏移量）
            byte targetType = buffer.get();
            target.setTargetType(targetType);// 航迹类型

            // 目标属性
            byte attribute = buffer.get();                  // 目标属性（搜索/跟踪）
            byte frontID = buffer.get();                    // 前端ID
            byte fusionAttribute = buffer.get();            // 融合属性
            byte searchDelete = buffer.get();               // 搜索航迹删除标识

            // 跳过备用字节
            buffer.position(buffer.position() + 3);

            // GPS信息
            target.setTargetLon(buffer.getDouble());        // 经度
            target.setTargetLat(buffer.getDouble());        // 纬度
            double gpsAltitude = buffer.getDouble();        // GPS高度

            // 速度分量
            target.setXSpeed(buffer.getFloat());            // X速度
            target.setYSpeed(buffer.getFloat());            // Y速度
            target.setZSpeed(buffer.getFloat());            // Z速度

            // 跳过备用字节
            buffer.position(buffer.position() + 42);

            // UTC时间信息
            int year = buffer.getShort() & 0xFFFF;
            int month = buffer.get() & 0xFF;
            int day = buffer.get() & 0xFF;
            int hour = buffer.get() & 0xFF;
            int minute = buffer.get() & 0xFF;
            int second = buffer.get() & 0xFF;
            int millisecond = buffer.get() & 0xFF;

            // 跳过剩余备用字节
            buffer.position(buffer.position() + 142);

            // 设置创建时间和状态
            target.setCreateTime(LocalDateTime.now());
            target.setStatusNum(4);
            return target;



        } catch (Exception e) {
            log.error("Error parsing radar target: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 验证目标数据是否有效
     * @param target 雷达目标
     * @return 是否有效
     */
    private boolean isValidTarget(RadarTarget target) {
        return target != null
               && target.getSnr() > 0
               && target.getTargetId() != 0
//               && (target.getTargetType() & 0x20) != 0//判断是否是无人机
               && target.getRange() > 0;
    }
}
