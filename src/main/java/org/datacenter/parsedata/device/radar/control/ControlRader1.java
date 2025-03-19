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
        
        // 雷达标识 (1字节) 0x06-0x08
        buffer.put((byte)0x06);
        
        // 协议主版本号 (1字节) V1.5
        buffer.put((byte)0x15);
        
        // 帧内容
        if (content != null) {
            buffer.put(content);
        }
        
        // 校验和 (1字节)
        buffer.put(calculateChecksum(buffer.array()));

        return buffer.array();
    }

    /**
     * 生成待机模式命令
     */
    public byte[] generateStandbyModeCommand() {
        ByteBuffer content = ByteBuffer.allocate(407); // 75*4+107
        content.order(ByteOrder.LITTLE_ENDIAN);
        
        // 模式类型
        content.put(MODE_STANDBY);
        // 雷达前端数目(1-4)
        content.put((byte)1);
        // 填充剩余字节
        while (content.hasRemaining()) {
            content.put((byte)0);
        }
        
        return generateCommandFrame(CMD_MODE, content.array());
    }

    /**
     * 生成搜索模式命令
     */
    public byte[] generateSearchModeCommand(
            byte radarCount,      // 雷达前端数目(1-4)
            byte[] radarIds,      // 雷达前端ID数组
            byte[] frequencies,   // 频点数组(0-20)
            byte[] controls,      // 波控收发控制
            double[] longitudes,  // 经度数组
            double[] latitudes,   // 纬度数组
            double[] altitudes,   // 高度数组
            byte[] modes         // 模式数组(0x00:对空,0x11:对地)
    ) {
        ByteBuffer content = ByteBuffer.allocate(407); // 75*4+107
        content.order(ByteOrder.LITTLE_ENDIAN);

        // 模式类型
        content.put(MODE_SEARCH);
        // 雷达前端数目
        content.put(radarCount);

        // 为每个雷达前端填充数据
        for (int i = 0; i < radarCount; i++) {
            // 雷达前端ID
            content.put(radarIds[i]);
            // 频点
            content.put(frequencies[i]);
            // 波控收发控制
            content.put(controls[i]);
            // 备用字节
            content.put((byte)0);
            
            // 静默区角度等参数设为无效
            for (int j = 0; j < 4; j++) {
                content.putShort((short)0x7FFF);
            }
            
            // 补偿参数
            content.putShort((short)0); // 距离补偿
            content.putShort((short)0); // 方位角补偿
            content.putShort((short)0); // 俯仰角补偿
            content.putShort((short)0); // 阵面仰角
            content.putShort((short)0); // 阵面横滚角
            
            // 备用12字节
            content.put(new byte[12]);
            
            // GPS信息
            content.putDouble(longitudes[i]);
            content.putDouble(latitudes[i]);
            content.putDouble(altitudes[i]);
            
            // 模式
            content.put(modes[i]);
            
            // 备用16字节
            content.put(new byte[16]);
        }

        // 填充剩余字节
        while (content.hasRemaining()) {
            content.put((byte)0);
        }

        return generateCommandFrame(CMD_MODE, content.array());
    }

    /**
     * 计算校验和
     */
    private byte calculateChecksum(byte[] data) {
        byte sum = 0;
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