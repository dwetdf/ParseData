package org.datacenter.parsedata.device.radar.parser;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.radar.RadarData;
import org.datacenter.parsedata.device.radar.RadarDataParserStrategy;
import org.datacenter.parsedata.device.radar.data.RadarTarget;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class Protocol1RadarDataParser implements RadarDataParserStrategy {
    
    private static final int FRAME_HEADER_FULL = 0xFF0255AA;  // 修正为实际的字节顺序
    private static final short FRAME_HEADER = (short) 0x55AA;
    private static final short TARGET_INFO = (short) 0xFF02;

    @Override
    public RadarData parseData(byte[] data) {
        try {
            if (data == null || data.length < 16) {
                log.error("Invalid data length: {}", data == null ? "null" : data.length);
                return null;
            }

            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);

            // 解析完整帧头（4字节）
            int frameHeaderFull = buffer.getInt();
            if (frameHeaderFull != FRAME_HEADER_FULL) {
                log.error("Invalid frame header: 0x{}, expected: 0x{}", 
                    String.format("%08X", frameHeaderFull),
                    String.format("%08X", FRAME_HEADER_FULL));
                return null;
            }

            // 解析帧计数和内容长度
            int frameCount = buffer.getInt();
            int frameLength = buffer.getInt();

            // Check if the buffer has enough data for the expected frame length
            if (buffer.remaining() < frameLength) {
                log.error("Not enough data for the expected frame length: {}, remaining bytes: {}", frameLength, buffer.remaining());
                return null;
            }

            // 帧内容解析
            float searchDirection = buffer.getFloat();    // 搜索方位
            buffer.get();                                // 备用
            byte targetFrameType = buffer.get();         // 目标帧类型
            buffer.getShort();                          // 备用
            int searchCycle = buffer.getInt();          // 搜索周期
            int currentPulseGroupNumber = buffer.getInt(); // 当前脉冲组号
            short targetCount = buffer.getShort();      // 当前目标数目
            buffer.getShort();                          // 备用

            // 创建雷达数据对象
            RadarData radarData = new RadarData();
            radarData.setTimestamp(LocalDateTime.now());
            List<RadarTarget> targets = new ArrayList<>();

            // 解析目标数据
            for (int i = 0; i < targetCount; i++) {
                if (buffer.remaining() < 212) {
                    log.error("Not enough data for target {}, remaining bytes: {}", i, buffer.remaining());
                    break;
                }

                RadarTarget target = new RadarTarget();
                
                // 基本信息
                int deleteFlag = buffer.getShort();
                target.setIsDelete(deleteFlag == 0x01 ? 1 : 0);
                target.setTargetId(buffer.getShort() & 0xFFFF);
                buffer.getShort(); // 丢失计数
                buffer.getShort(); // 丢失原因
                buffer.getInt();   // 更新时间
                buffer.getFloat(); // 能量
                target.setSnr(buffer.getFloat()); // 信噪比
                target.setSpeed(buffer.getFloat()); // 速度
                target.setRange(buffer.getFloat()); // 距离
                target.setAzimuth2(buffer.getFloat()); // 方位角(正北0度为基准)
                target.setPitch(buffer.getFloat()); // 俯仰角
                target.setAltitude(buffer.getFloat() + 10); // 高度，加10米
                target.setTargetType(buffer.get()); // 目标类型

                // 属性信息
                target.setSelectionFlag(buffer.get()); // 目标属性
                buffer.get();  // 前端id
                buffer.get();  // 融合属性
                buffer.get();  // 搜索航迹删除标识
                buffer.position(buffer.position() + 3);  // 跳过3个备用字节

                // 位置信息
                target.setTargetLon(buffer.getDouble()); // 经度
                target.setTargetLat(buffer.getDouble()); // 纬度
                buffer.getDouble(); // GPS高度信息
                target.setXSpeed(buffer.getFloat()); // X速度
                target.setYSpeed(buffer.getFloat()); // Y速度
                target.setZSpeed(buffer.getFloat()); // Z速度

                // 跳过42个备用字节
                buffer.position(buffer.position() + 42);

                // 时间信息
                int year = buffer.getShort();
                int month = buffer.get();
                int day = buffer.get();
                int hour = buffer.get();
                int minute = buffer.get();
                int second = buffer.get();
                int millisecond = buffer.get();

                // 设置目标时间
                try {
                    target.setCreateTime(LocalDateTime.of(
                        Math.max(2000, year),
                        Math.max(1, Math.min(12, month)),
                        Math.max(1, Math.min(31, day)),
                        Math.max(0, Math.min(23, hour)),
                        Math.max(0, Math.min(59, minute)),
                        Math.max(0, Math.min(59, second)),
                        millisecond * 10_000_000
                    ));
                } catch (Exception e) {
                    log.warn("Invalid datetime values, using current time");
                    target.setCreateTime(LocalDateTime.now());
                }

                // 跳过剩余142个备用字节
                buffer.position(buffer.position() + 142);

                // 只添加有效目标（信噪比>0且航迹编号不为0）
                if (target.getSnr() > 0 && target.getTargetId() != 0) {
                    targets.add(target);
                    log.debug("Added target: {}", target);
                } else {
                    log.debug("Ignored target: {}", target);
                }
            }

            radarData.setTargets(targets);
            log.info("Successfully parsed Protocol1 data ");
            return radarData;

        } catch (Exception e) {
            log.error("Error parsing radar data: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 解析状态帧并获取俯仰角信息
     *
     * @param statusFrame 状态帧的字节数组
     * @return 俯仰角信息数组（每个雷达前端一个俯仰角）
     */
    public static float[] parseStatusFrameAndGetElevationAngles(byte[] statusFrame) {
        // 状态帧的结构参考协议文档
        // 假设每个雷达前端的状态信息长度为 297 字节
        // 俯仰角信息在雷达前端状态信息中的偏移位置为 16 字节（从0开始计数）
        // 俯仰角数据类型为 float，占用 4 字节

        // 创建ByteBuffer，小端模式
        ByteBuffer buffer = ByteBuffer.wrap(statusFrame);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        // 跳过帧头和其他固定字段，直接定位到雷达前端状态信息
        // 假设帧头和其他固定字段总长度为 16 字节
        buffer.position(16);

        // 获取雷达前端数目
        int frontendCount = buffer.get() & 0xFF; // 读取1字节，雷达前端数目

        float[] elevationAngles = new float[frontendCount];

        // 遍历每个雷达前端的状态信息
        for (int i = 0; i < frontendCount; i++) {
            // 跳过前面的字段，直接定位到俯仰角字段
            buffer.position(buffer.position() + 16); // 俯仰角字段偏移16字节
            elevationAngles[i] = buffer.getFloat(); // 读取4字节的浮点数
            buffer.position(buffer.position() + 281); // 跳过当前前端的其余字段
        }

        return elevationAngles;
    }
}