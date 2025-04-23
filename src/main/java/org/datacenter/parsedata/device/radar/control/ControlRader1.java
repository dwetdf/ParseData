package org.datacenter.parsedata.device.radar.control;

import lombok.extern.slf4j.Slf4j;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.datacenter.parsedata.device.radar.data.*;
import lombok.Getter;
@Slf4j
public class ControlRader1 {
    private static final short FRAME_HEADER = (short) 0x55AA;

    // 命令标识符
    private static final short CMD_MODE = (short) 0xFF00;  // 模式命令帧

    private static final short CMD_TRACK = (short) 0xFF02;  // 跟踪参数帧

    // 工作模式定义
    private static final byte MODE_STANDBY = 0x00;  // 待机模式
    private static final byte MODE_SEARCH = 0x11;   // 搜索模式
    private static final byte MODE_TRACK = 0x22;      // 跟踪模式

    // 跟踪模式定义
    private static final byte TRACK_ENTER = 0x11;     // 进入跟踪
    private static final byte TRACK_EXIT = 0x22;      // 取消跟踪

    /**
     * 生成命令帧
     */
    private byte[] generateCommandFrame(short cmdType, byte[] content) {
        int frameLength = 16 + (content != null ? content.length : 0);
        ByteBuffer buffer = ByteBuffer.allocate(frameLength);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        // 帧头 (2字节) 0x55AA
        buffer.putShort((short)0x55AA);
        
        // 标识符 (2字节) 0xFF00-0xFF04
        buffer.putShort(cmdType);
        
        // 帧计数 (4字节) 0x00000000~0xffffffff
        buffer.putInt(0);
        
        // 帧内容长度 (4字节)
        buffer.putInt(content != null ? content.length : 0);
        
        
        
        // 帧内容
        if (content != null) {
            buffer.put(content);
        }
        // 雷达标识和协议版本号都设为0x00
        buffer.put((byte)0x00);  // 雷达标识
        buffer.put((byte)0x00);  // 协议版本号
        // 校验和
        byte[] data = buffer.array();
        data[data.length - 1] = calculateChecksum(data);

        return data;
    }

    /**
     * 生成待机模式命令
     */
    public byte[] generateStandbyModeCommand() {
        ByteBuffer content = ByteBuffer.allocate(407); // 75*4+107
        content.order(ByteOrder.LITTLE_ENDIAN);
        
        // 模式类型
        content.put(MODE_STANDBY);
        // 雷达前端数目设为0
        content.put((byte)0);
        // 填充剩余字节
        while (content.hasRemaining()) {
            content.put((byte)0);
        }
        
        return generateCommandFrame(CMD_MODE, content.array());
    }

    /**
     * 生成搜索模式命令 - 按照协议文档完善参数
     */
    public byte[] generateSearchModeCommand(
            byte radarCount,                    // 1.雷达前端数目(1-4)
            byte[] radarIds,                    // 2.雷达前端ID数组
            byte[] frequencies,                 // 3.频点数组
            byte[] controls,                    // 4.收发控制数组(1:收发同时工作, 2:只收工作, 3:只发工作)
            double detectionRange,                 // 5.雷达侦测里程(km)
            int[] heightLimitsLowNear,          // 6.高度下限数组（距离小于3km）
            int[] heightLimitsLowFar,           // 7.高度下限数组（距离大于3km）
            int[] heightLimitsHigh,             // 8.高度上限数组
            double[] speedLimitsHigh,           // 9.速度上限数组(m/s)
            double[] speedLimitsLow,            // 10.速度下限数组(m/s)
            int[] distanceLimitsHigh,           // 11.距离上限数组
            int[] distanceLimitsLow,            // 12.距离下限数组
            double[] azimuthOffsets,            // 13.方位补偿数组
            double[] pitchOffsets,              // 14.俯仰补偿数组
            double[] distanceOffsets,           // 15.距离补偿数组
            double[] longitudes,                // 16.经度数组
            double[] latitudes,                 // 17.纬度数组
            double[] altitudes,                 // 18.高度数组
            double[] installPitchAngles,        // 19.阵面安装仰角数组
            double[] installRollAngles,         // 20.阵面安装横滚角数组
            double northCalibrationAngle        // 21.校北角
    ) {
        // 根据协议文档，命令帧总长度为407字节
        ByteBuffer content = ByteBuffer.allocate(407);
        content.order(ByteOrder.LITTLE_ENDIAN);

        // 模式类型
        content.put(MODE_SEARCH);
        // 雷达前端数目
        content.put(radarCount);
        content.put((byte)0x00);  // 保留字节

        // 雷达侦测里程设置
        content.putShort((short)detectionRange); // 假设使用2字节表示

        // 校北角
        putFloat(content, (float)northCalibrationAngle);

        // 为每个雷达前端填充数据
        for (int i = 0; i < radarCount; i++) {
            // 1. 雷达前端ID和基本配置
            content.put(radarIds[i]);                 // 雷达前端ID
            content.put(frequencies[i]);              // 频点
            content.put(controls[i]);                 // 收发控制
            
            // 2. 位置信息
            putDouble(content, longitudes[i]);        // 经度
            putDouble(content, latitudes[i]);         // 纬度
            putDouble(content, altitudes[i]);         // 高度
            
            // 3. 高度限制
            content.putInt(heightLimitsLowNear[i]);   // 高度下限(<3km)
            content.putInt(heightLimitsLowFar[i]);    // 高度下限(>=3km)
            content.putInt(heightLimitsHigh[i]);      // 高度上限
            
            // 4. 速度限制
            putFloat(content, (float)speedLimitsHigh[i]);  // 速度上限
            putFloat(content, (float)speedLimitsLow[i]);   // 速度下限
            
            // 5. 距离限制
            content.putInt(distanceLimitsHigh[i]);    // 距离上限
            content.putInt(distanceLimitsLow[i]);     // 距离下限
            
            // 6. 补偿参数
            putFloat(content, (float)azimuthOffsets[i]);   // 方位补偿
            putFloat(content, (float)pitchOffsets[i]);     // 俯仰补偿
            putFloat(content, (float)distanceOffsets[i]);  // 距离补偿
            
            // 7. 安装角度
            putFloat(content, (float)installPitchAngles[i]); // 阵面安装仰角
            putFloat(content, (float)installRollAngles[i]);  // 阵面安装横滚角
            
            // 8. 预留字段，填充0
            // 计算每个雷达前端已使用的字节数，确保每个雷达配置区域大小一致
            // 基本配置(3) + 位置(24) + 高度限制(12) + 速度限制(8) + 距离限制(8) + 补偿参数(12) + 安装角度(8)
            int usedBytes = 3 + 24 + 12 + 8 + 8 + 12 + 8; // 总共75字节
            int remainingBytes = 78 - usedBytes;  // 每个雷达配置区域总共78字节
            
            // 填充预留字节
            for (int j = 0; j < remainingBytes; j++) {
                content.put((byte)0x00);
            }
            
            // 9. 工作模式 (对空:0x00, 对地:0x11)
            // 根据协议内容，可能需要根据高度或其他参数确定
            byte mode = (byte)0x00;  // 默认对空
            content.put(mode);
            
            // 10. 填充保留字段
            for (int j = 0; j < 16; j++) {
                content.put((byte)0x00);
            }
        }

        // 填充剩余字节为0
        while (content.hasRemaining()) {
            content.put((byte)0x00);
        }

        // 生成完整命令帧
        return generateCommandFrame(CMD_MODE, content.array());
    }

    // 辅助方法：将double值放入ByteBuffer
    private void putDouble(ByteBuffer buffer, double value) {
        buffer.putDouble(value);
    }

    // 辅助方法：将float值放入ByteBuffer
    private void putFloat(ByteBuffer buffer, float value) {
        buffer.putFloat(value);
    }

    /**
     * 计算校验和
     */
    private byte calculateChecksum(byte[] data) {
        byte sum = 1;
        for (int i = 0; i < data.length - 1; i++) {
            sum += data[i];
        }
        return sum;
    }

    /**
     * 生成跟踪命令
     */
    public byte[] generateTrackCommand(byte trackType, TrackTarget[] targets) {
        // 计算所需的内容长度：1(模式) + 1(跟踪类型) + 2(目标数量) + 128(备用) + 目标数据
        int contentLength = 1 + 1 + 2 + 128 + (targets.length * 38);
        ByteBuffer content = ByteBuffer.allocate(contentLength);
        content.order(ByteOrder.LITTLE_ENDIAN);

        // 模式类型
        content.put(MODE_TRACK);
        // 跟踪类型
        content.put(trackType);
        // 跟踪目标数量
        content.putShort((short)targets.length);
        // 备用128字节
        content.put(new byte[128]);

        // 写入目标信息
        for (TrackTarget target : targets) {
            content.put(new byte[15]);         // 目标备用
            content.put(target.getRadarId());  // 目标雷达ID
            content.putShort(target.getTargetId()); // 目标编号
            content.putFloat(target.getDistance()); // 距离
            content.putFloat(target.getAzimuth());  // 方位
            content.putFloat(target.getPitch());    // 俯仰
            content.putFloat(target.getHeight());   // 高度
            content.putFloat(target.getVelocity()); // 速度
        }

        // 填充剩余字节为0
        while (content.hasRemaining()) {
            content.put((byte)0);
        }

        return generateCommandFrame(CMD_TRACK, content.array());
    }

    /**
     * 目标信息类
     */
    public static class TrackTarget {
        @Getter
        private byte radarId;    
        @Getter
        private short targetId;  
        @Getter
        private float distance;  
        @Getter
        private float azimuth;   
        @Getter
        private float pitch;     
        @Getter
        private float height;    
        @Getter
        private float velocity;  

        public TrackTarget(byte radarId, short targetId, float distance, 
                          float azimuth, float pitch, float height, float velocity) {
            this.radarId = radarId;
            this.targetId = targetId;
            this.distance = distance;
            this.azimuth = azimuth;
            this.pitch = pitch;
            this.height = height;
            this.velocity = velocity;
        }

        /**
         * 从RadarTarget转换为TrackTarget
         */
        public static TrackTarget fromRadarTarget(byte radarId, RadarTarget rt) {
            return new TrackTarget(
                radarId,
                (short)rt.getTargetId(),
                (float)rt.getRange(),
                (float)rt.getAzimuth2(),
                (float)rt.getPitch(),
                (float)rt.getAltitude(),
                (float)rt.getSpeed()
            );
        }
    }

    /**
     * 进入跟踪（单目标）
     */
    public byte[] generateEnterTrackCommand(byte radarId, short targetId,
            float distance, float azimuth, float pitch, float height, float velocity) {
        // 确保参数在合理范围内
        distance = Math.max(0f, distance);  // 距离不能为负
        azimuth = Math.min(360f, Math.max(-360f, azimuth));  // 方位角范围
        pitch = Math.min(90f, Math.max(-90f, pitch));    // 俯仰角范围
        height = Math.max(0f, height);      // 高度不能为负
        velocity = Math.max(0f, velocity);  // 速度不能为负

        TrackTarget target = new TrackTarget(radarId, targetId, 
            distance,   // 距离
            azimuth,    // 方位角
            pitch,      // 俯仰角
            height,     // 高度
            velocity    // 速度
        );
        return generateTrackCommand(TRACK_ENTER, new TrackTarget[]{target});
    }

    /**
     * 取消跟踪
     */
    public byte[] generateExitTrackCommand(byte radarId, short targetId) {
        // 退出跟踪时，其他参数都设为0
        TrackTarget target = new TrackTarget(
            radarId,    // 雷达ID
            targetId,   // 目标ID
            0f,        // 距离
            0f,        // 方位角
            0f,        // 俯仰角
            0f,        // 高度
            0f         // 速度
        );
        return generateTrackCommand(TRACK_EXIT, new TrackTarget[]{target});
    }
}