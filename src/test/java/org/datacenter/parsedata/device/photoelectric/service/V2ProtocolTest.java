package org.datacenter.parsedata.device.photoelectric.service;

import org.datacenter.parsedata.device.photoelectric.controlword2.ControlWordV2;
import org.datacenter.parsedata.util.ModbusCrcUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

/**
 * @author : [dou427]
 * @description : 第二种光电设备协议测试类
 */
public class V2ProtocolTest {

    @Test
    public void testModbusCrc16() {
        // 测试CRC16计算
        byte[] testData = {0x01, 0x02, 0x03, 0x04, 0x05};
        int crc = ModbusCrcUtil.modbusCrc16(testData, testData.length);
        
        // CRC应该是一个有效的16位值
        Assertions.assertTrue(crc >= 0 && crc <= 0xFFFF);
        System.out.println("CRC16 for test data: 0x" + String.format("%04X", crc));
    }

    @Test
    public void testCreateUdpPacket() {
        // 测试创建UDP控制报文
        byte[] dataFrameId = {0x01, 0x00, 0x00, 0x00}; // 数据帧ID
        byte[] data = {0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08}; // 8字节数据
        
        byte[] packet = ModbusCrcUtil.createControlPacket(dataFrameId, data);
        
        // 验证报文长度
        Assertions.assertEquals(17, packet.length);
        
        // 验证报头
        Assertions.assertEquals((byte) 0x7F, packet[0]);
        Assertions.assertEquals((byte) 0x7F, packet[1]);
        Assertions.assertEquals((byte) 0x01, packet[2]);
        
        // 验证CRC
        Assertions.assertTrue(ModbusCrcUtil.verifyUdpCrc(packet));
        
        System.out.println("Created UDP packet: " + bytesToHexString(packet));
    }

    @Test
    public void testControlWordV2() {
        // 测试控制字V2类
        ControlWordV2 controlWord = new ControlWordV2();
        controlWord.setDataFrameId(0x12345678);
        
        byte[] data = {0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08};
        controlWord.setData(data);
        
        // 测试数据帧ID设置和获取
        Assertions.assertEquals(0x12345678, controlWord.getDataFrameIdAsInt());
        
        // 测试生成UDP报文
        byte[] packet = controlWord.generateUdpPacket();
        Assertions.assertEquals(17, packet.length);
        Assertions.assertTrue(ModbusCrcUtil.verifyUdpCrc(packet));
        
        System.out.println("ControlWordV2 packet: " + controlWord.toHexString());
    }

    @Test
    public void testParseUdpPacket() {
        // 测试解析UDP报文
        byte[] dataFrameId = {0x78, 0x56, 0x34, 0x12}; // 小端序
        byte[] data = {0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08};
        
        byte[] packet = ModbusCrcUtil.createControlPacket(dataFrameId, data);
        ModbusCrcUtil.UdpPacketData parsedData = ModbusCrcUtil.parseUdpPacket(packet);
        
        Assertions.assertNotNull(parsedData);
        Assertions.assertEquals(0x12345678, parsedData.getDataFrameIdAsInt()); // 转换为大端序
        Assertions.assertArrayEquals(data, parsedData.getData());
        
        System.out.println("Parsed packet data: " + parsedData.toString());
    }

    @Test
    public void testControlWordV2FromPacket() {
        // 测试从UDP报文创建控制字
        byte[] dataFrameId = {0x01, 0x02, 0x03, 0x04};
        byte[] data = {0x11, 0x22, 0x33, 0x44, 0x55, 0x66, 0x77, (byte) 0x88};
        
        byte[] packet = ModbusCrcUtil.createControlPacket(dataFrameId, data);
        ControlWordV2 controlWord = new ControlWordV2(packet);
        
        Assertions.assertEquals(0x04030201, controlWord.getDataFrameIdAsInt()); // 小端序转换
        Assertions.assertArrayEquals(data, controlWord.getData());
        
        System.out.println("Created ControlWordV2 from packet: " + controlWord.toString());
    }

    @Test
    public void testPreDefinedCommands() {
        // 测试预定义控制命令
        ControlWordV2 servoCmd = ControlWordV2.createServoControlCommand(true);
        Assertions.assertEquals(0x01000000, servoCmd.getDataFrameIdAsInt());
        Assertions.assertEquals(0x01, servoCmd.getDataByte(0));
        
        ControlWordV2 targetCmd = ControlWordV2.createTargetPointingCommand(100, 200);
        Assertions.assertEquals(0x02000000, targetCmd.getDataFrameIdAsInt());
        Assertions.assertEquals(100, targetCmd.getDataInt16(0));
        Assertions.assertEquals(200, targetCmd.getDataInt16(2));
        
        ControlWordV2 laserCmd = ControlWordV2.createLaserControlCommand(true, 5);
        Assertions.assertEquals(0x03000000, laserCmd.getDataFrameIdAsInt());
        Assertions.assertEquals(0x01, laserCmd.getDataByte(0));
        Assertions.assertEquals(0x05, laserCmd.getDataByte(1));
        
        System.out.println("Servo command: " + servoCmd.toHexString());
        System.out.println("Target command: " + targetCmd.toHexString());
        System.out.println("Laser command: " + laserCmd.toHexString());
    }

    @Test
    public void testCrcVerification() {
        // 测试CRC校验失败的情况
        byte[] invalidPacket = new byte[17];
        // 设置正确的报头
        invalidPacket[0] = (byte) 0x7F;
        invalidPacket[1] = (byte) 0x7F;
        invalidPacket[2] = (byte) 0x01;
        // 其余部分保持为0，这样CRC肯定不匹配
        
        Assertions.assertFalse(ModbusCrcUtil.verifyUdpCrc(invalidPacket));
        
        // 测试正确的报文
        byte[] validPacket = ModbusCrcUtil.createControlPacket(
            new byte[]{0x01, 0x02, 0x03, 0x04},
            new byte[]{0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0C}
        );
        Assertions.assertTrue(ModbusCrcUtil.verifyUdpCrc(validPacket));
        
        System.out.println("CRC verification test passed");
    }

    /**
     * 辅助方法：将字节数组转换为十六进制字符串
     */
    private String bytesToHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }
}
