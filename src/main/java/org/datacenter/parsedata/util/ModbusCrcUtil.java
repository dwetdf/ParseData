package org.datacenter.parsedata.util;

import lombok.extern.slf4j.Slf4j;

/**
 * @author : [dou427]
 * @description : 光电设备第二种协议的ModbusCRC16校验工具类
 * 实现协议文档中描述的CRC校验算法
 */
@Slf4j
public class ModbusCrcUtil {

    /**
     * 计算ModbusCRC16校验值
     * 根据协议文档实现：
     * - 初始化CRC寄存器为0xFFFF
     * - 处理每个数据字节进行异或和移位操作
     * - 与多项式0xA001进行异或
     * 
     * @param data 待校验的数据
     * @param length 数据长度
     * @return 16位CRC校验值
     */
    public static int modbusCrc16(byte[] data, int length) {
        int crc = 0xFFFF;  // 初始值
        
        for (int i = 0; i < length; i++) {
            crc ^= (data[i] & 0xFF);  // 与数据字节异或，确保是无符号字节
            
            for (int j = 0; j < 8; j++) {
                if ((crc & 0x0001) != 0) {  // 检查最低位
                    crc >>= 1;
                    crc ^= 0xA001;  // 多项式
                } else {
                    crc >>= 1;
                }
            }
        }
        
        return crc & 0xFFFF;  // 确保返回16位值
    }

    /**
     * 计算完整UDP报文的CRC校验值
     * 根据协议文档：UDP报文总共17个字节，从第3个字节开始校验（13个字节）
     * 
     * @param udpPacket 完整的UDP数据包（17字节）
     * @return 16位CRC校验值
     */
    public static int calculateUdpCrc(byte[] udpPacket) {
        if (udpPacket == null || udpPacket.length != 17) {
            throw new IllegalArgumentException("UDP packet must be exactly 17 bytes");
        }
        
        // 从第3个字节开始校验，长度为13字节
        return modbusCrc16(udpPacket, 15);  // 校验前15个字节（跳过最后2个字节的校验和）
    }

    /**
     * 验证UDP报文的CRC校验值
     * 
     * @param udpPacket 完整的UDP数据包（17字节）
     * @return true表示校验通过，false表示校验失败
     */
    public static boolean verifyUdpCrc(byte[] udpPacket) {
        if (udpPacket == null || udpPacket.length != 17) {
            log.warn("Invalid UDP packet length: expected 17 bytes, got {}", 
                udpPacket != null ? udpPacket.length : 0);
            return false;
        }

        try {
            // 计算前15个字节的CRC
            int calculatedCrc = calculateUdpCrc(udpPacket);
            
            // 提取报文中的CRC值（小端序，最后2个字节）
            int receivedCrc = ((udpPacket[16] & 0xFF) << 8) | (udpPacket[15] & 0xFF);
            
            boolean isValid = calculatedCrc == receivedCrc;
            
            if (!isValid) {
                log.debug("CRC verification failed: calculated=0x{}, received=0x{}", 
                    String.format("%04X", calculatedCrc), 
                    String.format("%04X", receivedCrc));
            }
            
            return isValid;
        } catch (Exception e) {
            log.error("Error during CRC verification: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 为UDP报文添加CRC校验值
     * 
     * @param udpData 不包含CRC的UDP数据（15字节：报头3字节+正文12字节）
     * @return 完整的UDP报文（17字节，包含CRC校验）
     */
    public static byte[] addCrcToUdpPacket(byte[] udpData) {
        if (udpData == null || udpData.length != 15) {
            throw new IllegalArgumentException("UDP data must be exactly 15 bytes (3 header + 12 content)");
        }

        // 创建完整的17字节报文
        byte[] fullPacket = new byte[17];
        System.arraycopy(udpData, 0, fullPacket, 0, 15);
        
        // 计算CRC
        int crc = modbusCrc16(udpData, 15);
        
        // 添加CRC（小端序）
        fullPacket[15] = (byte) (crc & 0xFF);        // CRC低字节
        fullPacket[16] = (byte) ((crc >> 8) & 0xFF); // CRC高字节
        
        log.debug("Added CRC to packet: 0x{}", String.format("%04X", crc));
        
        return fullPacket;
    }

    /**
     * 创建标准的控制命令报文
     * 
     * @param dataFrameId 数据帧ID（4字节）
     * @param data 数据内容（8字节）
     * @return 完整的UDP控制命令报文（17字节）
     */
    public static byte[] createControlPacket(byte[] dataFrameId, byte[] data) {
        if (dataFrameId == null || dataFrameId.length != 4) {
            throw new IllegalArgumentException("Data frame ID must be exactly 4 bytes");
        }
        if (data == null || data.length != 8) {
            throw new IllegalArgumentException("Data must be exactly 8 bytes");
        }

        // 创建15字节的数据部分
        byte[] udpData = new byte[15];
        
        // 信息报头（3字节）
        udpData[0] = (byte) 0x7F;
        udpData[1] = (byte) 0x7F;
        udpData[2] = (byte) 0x01;
        
        // 信息正文（12字节）：数据帧ID（4字节）+ 数据（8字节）
        System.arraycopy(dataFrameId, 0, udpData, 3, 4);
        System.arraycopy(data, 0, udpData, 7, 8);
        
        // 添加CRC校验并返回完整报文
        return addCrcToUdpPacket(udpData);
    }

    /**
     * 解析UDP报文，提取数据内容
     * 
     * @param udpPacket 完整的UDP报文（17字节）
     * @return 包含数据帧ID和数据的结构，如果校验失败则返回null
     */
    public static UdpPacketData parseUdpPacket(byte[] udpPacket) {
        if (!verifyUdpCrc(udpPacket)) {
            log.warn("UDP packet CRC verification failed");
            return null;
        }

        // 验证报头
        if (udpPacket[0] != (byte) 0x7F || udpPacket[1] != (byte) 0x7F || udpPacket[2] != (byte) 0x01) {
            log.warn("Invalid UDP packet header");
            return null;
        }

        // 提取数据帧ID（4字节）
        byte[] dataFrameId = new byte[4];
        System.arraycopy(udpPacket, 3, dataFrameId, 0, 4);

        // 提取数据（8字节）
        byte[] data = new byte[8];
        System.arraycopy(udpPacket, 7, data, 0, 8);

        return new UdpPacketData(dataFrameId, data);
    }

    /**
     * UDP报文数据结构
     */
    public static class UdpPacketData {
        private final byte[] dataFrameId;
        private final byte[] data;

        public UdpPacketData(byte[] dataFrameId, byte[] data) {
            this.dataFrameId = dataFrameId;
            this.data = data;
        }

        public byte[] getDataFrameId() {
            return dataFrameId;
        }

        public byte[] getData() {
            return data;
        }

        /**
         * 将数据帧ID转换为整数
         */
        public int getDataFrameIdAsInt() {
            return ((dataFrameId[3] & 0xFF) << 24) |
                   ((dataFrameId[2] & 0xFF) << 16) |
                   ((dataFrameId[1] & 0xFF) << 8) |
                   (dataFrameId[0] & 0xFF);
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("UdpPacketData{");
            sb.append("dataFrameId=[");
            for (int i = 0; i < dataFrameId.length; i++) {
                sb.append(String.format("0x%02X", dataFrameId[i]));
                if (i < dataFrameId.length - 1) sb.append(", ");
            }
            sb.append("], data=[");
            for (int i = 0; i < data.length; i++) {
                sb.append(String.format("0x%02X", data[i]));
                if (i < data.length - 1) sb.append(", ");
            }
            sb.append("]}");
            return sb.toString();
        }
    }
}
