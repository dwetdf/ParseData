package org.datacenter.parsedata.device.photoelectric.controlword2;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.util.ModbusCrcUtil;

/**
 * @author : [dou427]
 * @description : 光电设备第二种协议的控制命令结构
 * 
 * 协议格式：
 * - 信息报头：3字节 (0x7F, 0x7F, 0x01)
 * - 信息正文：12字节 (数据帧ID 4字节 + 数据 8字节)
 * - 检查和：2字节 (CRC16-MODBUS)
 * 总长度：17字节
 */
@Slf4j
@Data
public class ControlWordV2 {
    
    // 协议常量
    private static final byte HEADER_BYTE1 = (byte) 0x7F;
    private static final byte HEADER_BYTE2 = (byte) 0x7F;
    private static final byte HEADER_BYTE3 = (byte) 0x01;
    private static final int PACKET_SIZE = 17;
    private static final int HEADER_SIZE = 3;
    private static final int CONTENT_SIZE = 12;
    private static final int CRC_SIZE = 2;
    
    // 数据帧ID（4字节）
    private byte[] dataFrameId;
    
    // 数据部分（8字节）
    private byte[] data;

    /**
     * 默认构造函数
     */
    public ControlWordV2() {
        this.dataFrameId = new byte[4];
        this.data = new byte[8];
    }

    /**
     * 构造函数，指定数据帧ID和数据
     * 
     * @param dataFrameId 数据帧ID（4字节）
     * @param data 数据（8字节）
     */
    public ControlWordV2(byte[] dataFrameId, byte[] data) {
        if (dataFrameId == null || dataFrameId.length != 4) {
            throw new IllegalArgumentException("Data frame ID must be exactly 4 bytes");
        }
        if (data == null || data.length != 8) {
            throw new IllegalArgumentException("Data must be exactly 8 bytes");
        }
        
        this.dataFrameId = dataFrameId.clone();
        this.data = data.clone();
    }

    /**
     * 从完整的UDP报文解析控制字
     * 
     * @param udpPacket 17字节的UDP报文
     */
    public ControlWordV2(byte[] udpPacket) {
        if (udpPacket == null || udpPacket.length != PACKET_SIZE) {
            throw new IllegalArgumentException("UDP packet must be exactly 17 bytes");
        }

        // 验证CRC
        if (!ModbusCrcUtil.verifyUdpCrc(udpPacket)) {
            throw new IllegalArgumentException("UDP packet CRC verification failed");
        }

        // 验证报头
        if (udpPacket[0] != HEADER_BYTE1 || udpPacket[1] != HEADER_BYTE2 || udpPacket[2] != HEADER_BYTE3) {
            throw new IllegalArgumentException("Invalid UDP packet header");
        }

        // 提取数据帧ID和数据
        this.dataFrameId = new byte[4];
        this.data = new byte[8];
        System.arraycopy(udpPacket, 3, this.dataFrameId, 0, 4);
        System.arraycopy(udpPacket, 7, this.data, 0, 8);
    }

    /**
     * 生成完整的UDP控制命令报文
     * 
     * @return 17字节的UDP报文，包含CRC校验
     */
    public byte[] generateUdpPacket() {
        return ModbusCrcUtil.createControlPacket(this.dataFrameId, this.data);
    }

    /**
     * 设置数据帧ID
     * 
     * @param dataFrameId 4字节的数据帧ID
     */
    public void setDataFrameId(byte[] dataFrameId) {
        if (dataFrameId == null || dataFrameId.length != 4) {
            throw new IllegalArgumentException("Data frame ID must be exactly 4 bytes");
        }
        this.dataFrameId = dataFrameId.clone();
    }

    /**
     * 设置数据帧ID（使用整数）
     * 
     * @param frameId 数据帧ID整数值
     */
    public void setDataFrameId(int frameId) {
        this.dataFrameId = new byte[4];
        this.dataFrameId[0] = (byte) (frameId & 0xFF);
        this.dataFrameId[1] = (byte) ((frameId >> 8) & 0xFF);
        this.dataFrameId[2] = (byte) ((frameId >> 16) & 0xFF);
        this.dataFrameId[3] = (byte) ((frameId >> 24) & 0xFF);
    }

    /**
     * 获取数据帧ID（作为整数）
     * 
     * @return 数据帧ID的整数值
     */
    public int getDataFrameIdAsInt() {
        return ((dataFrameId[3] & 0xFF) << 24) |
               ((dataFrameId[2] & 0xFF) << 16) |
               ((dataFrameId[1] & 0xFF) << 8) |
               (dataFrameId[0] & 0xFF);
    }

    /**
     * 设置数据内容
     * 
     * @param data 8字节的数据内容
     */
    public void setData(byte[] data) {
        if (data == null || data.length != 8) {
            throw new IllegalArgumentException("Data must be exactly 8 bytes");
        }
        this.data = data.clone();
    }

    /**
     * 设置数据内容的特定字节
     * 
     * @param index 字节索引（0-7）
     * @param value 字节值
     */
    public void setDataByte(int index, byte value) {
        if (index < 0 || index >= 8) {
            throw new IndexOutOfBoundsException("Data index must be between 0 and 7");
        }
        this.data[index] = value;
    }

    /**
     * 获取数据内容的特定字节
     * 
     * @param index 字节索引（0-7）
     * @return 字节值
     */
    public byte getDataByte(int index) {
        if (index < 0 || index >= 8) {
            throw new IndexOutOfBoundsException("Data index must be between 0 and 7");
        }
        return this.data[index];
    }

    /**
     * 设置数据内容的整数值（小端序）
     * 
     * @param offset 数据偏移（0, 2, 4, 6）
     * @param value 整数值
     */
    public void setDataInt16(int offset, int value) {
        if (offset < 0 || offset > 6 || offset % 2 != 0) {
            throw new IllegalArgumentException("Offset must be 0, 2, 4, or 6");
        }
        this.data[offset] = (byte) (value & 0xFF);
        this.data[offset + 1] = (byte) ((value >> 8) & 0xFF);
    }

    /**
     * 获取数据内容的整数值（小端序）
     * 
     * @param offset 数据偏移（0, 2, 4, 6）
     * @return 整数值
     */
    public int getDataInt16(int offset) {
        if (offset < 0 || offset > 6 || offset % 2 != 0) {
            throw new IllegalArgumentException("Offset must be 0, 2, 4, or 6");
        }
        return ((data[offset + 1] & 0xFF) << 8) | (data[offset] & 0xFF);
    }

    /**
     * 设置数据内容的32位整数值（小端序）
     * 
     * @param offset 数据偏移（0, 4）
     * @param value 32位整数值
     */
    public void setDataInt32(int offset, int value) {
        if (offset != 0 && offset != 4) {
            throw new IllegalArgumentException("Offset must be 0 or 4");
        }
        this.data[offset] = (byte) (value & 0xFF);
        this.data[offset + 1] = (byte) ((value >> 8) & 0xFF);
        this.data[offset + 2] = (byte) ((value >> 16) & 0xFF);
        this.data[offset + 3] = (byte) ((value >> 24) & 0xFF);
    }

    /**
     * 获取数据内容的32位整数值（小端序）
     * 
     * @param offset 数据偏移（0, 4）
     * @return 32位整数值
     */
    public int getDataInt32(int offset) {
        if (offset != 0 && offset != 4) {
            throw new IllegalArgumentException("Offset must be 0 or 4");
        }
        return ((data[offset + 3] & 0xFF) << 24) |
               ((data[offset + 2] & 0xFF) << 16) |
               ((data[offset + 1] & 0xFF) << 8) |
               (data[offset] & 0xFF);
    }

    /**
     * 验证控制字的完整性
     * 
     * @return true表示有效，false表示无效
     */
    public boolean isValid() {
        return dataFrameId != null && dataFrameId.length == 4 &&
               data != null && data.length == 8;
    }

    /**
     * 清空控制字数据
     */
    public void clear() {
        for (int i = 0; i < 4; i++) {
            dataFrameId[i] = 0;
        }
        for (int i = 0; i < 8; i++) {
            data[i] = 0;
        }
    }

    /**
     * 复制控制字
     * 
     * @return 控制字的副本
     */
    public ControlWordV2 copy() {
        return new ControlWordV2(this.dataFrameId, this.data);
    }

    /**
     * 转换为十六进制字符串表示
     * 
     * @return 十六进制字符串
     */
    public String toHexString() {
        StringBuilder sb = new StringBuilder();
        
        // 报头
        sb.append("Header: 7F 7F 01 ");
        
        // 数据帧ID
        sb.append("FrameID: ");
        for (byte b : dataFrameId) {
            sb.append(String.format("%02X ", b));
        }
        
        // 数据
        sb.append("Data: ");
        for (byte b : data) {
            sb.append(String.format("%02X ", b));
        }
        
        // 生成完整包并显示CRC
        byte[] fullPacket = generateUdpPacket();
        sb.append("CRC: ");
        sb.append(String.format("%02X %02X", fullPacket[15], fullPacket[16]));
        
        return sb.toString().trim();
    }

    @Override
    public String toString() {
        return String.format("ControlWordV2{frameId=0x%08X, data=%s}", 
            getDataFrameIdAsInt(), bytesToHexString(data));
    }

    /**
     * 将字节数组转换为十六进制字符串
     */
    private String bytesToHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < bytes.length; i++) {
            sb.append(String.format("0x%02X", bytes[i]));
            if (i < bytes.length - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    // 常用控制命令的预定义方法

    /**
     * 创建基本控制命令
     * 
     * @param frameId 数据帧ID
     * @return 控制字实例
     */
    public static ControlWordV2 createBasicCommand(int frameId) {
        ControlWordV2 cmd = new ControlWordV2();
        cmd.setDataFrameId(frameId);
        return cmd;
    }

    /**
     * 创建伺服控制命令
     * 
     * @param enable true为开机，false为关机
     * @return 控制字实例
     */
    public static ControlWordV2 createServoControlCommand(boolean enable) {
        ControlWordV2 cmd = new ControlWordV2();
        cmd.setDataFrameId(0x01000000); // 伺服控制帧ID示例
        cmd.setDataByte(0, (byte) (enable ? 0x01 : 0x00));
        return cmd;
    }

    /**
     * 创建目标指向命令
     * 
     * @param azimuth 方位角（单位根据实际协议）
     * @param elevation 俯仰角（单位根据实际协议）
     * @return 控制字实例
     */
    public static ControlWordV2 createTargetPointingCommand(int azimuth, int elevation) {
        ControlWordV2 cmd = new ControlWordV2();
        cmd.setDataFrameId(0x02000000); // 目标指向帧ID示例
        cmd.setDataInt16(0, azimuth);
        cmd.setDataInt16(2, elevation);
        return cmd;
    }

    /**
     * 创建激光控制命令
     * 
     * @param enable true为开启激光，false为关闭激光
     * @param energy 激光能量等级
     * @return 控制字实例
     */
    public static ControlWordV2 createLaserControlCommand(boolean enable, int energy) {
        ControlWordV2 cmd = new ControlWordV2();
        cmd.setDataFrameId(0x03000000); // 激光控制帧ID示例
        cmd.setDataByte(0, (byte) (enable ? 0x01 : 0x00));
        cmd.setDataByte(1, (byte) (energy & 0xFF));
        return cmd;
    }
}
