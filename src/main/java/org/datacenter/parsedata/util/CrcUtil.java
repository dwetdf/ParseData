package org.datacenter.parsedata.util;

/**
 * @author : [wangminan]
 * @description : [一句话描述该类的功能]
 */
public class CrcUtil {
    private static final int[] auchCRCHi = { /* ... */}; // 初始化 CRC 高位表
    private static final int[] auchCRCLo = { /* ... */}; // 初始化 CRC 低位表

    public static byte[] crc16(byte[] data, int len) {
        int uchCRCHi = 0xff; // 高位初始值
        int uchCRCLo = 0xff; // 低位初始值
        int uindex;

        for (int i = 0; i < len; i++) {
            uindex = (uchCRCHi ^ (data[i] & 0xff)) & 0xff; // 计算索引并保持在 8 位范围内
            uchCRCHi = (uchCRCLo ^ auchCRCHi[uindex]) & 0xff;
            uchCRCLo = auchCRCLo[uindex] & 0xff;
        }

        // return ((uchCRCHi << 8) | uchCRCLo) & 0xffff; // 返回 16 位结果
        // 返回两byte结果
        return new byte[]{(byte) uchCRCHi, (byte) uchCRCLo};
    }

    // CRC 校验算法示例（假设 CRC16-MODBUS）
    public static boolean verifyCrc(byte[] data, short crc) {
        // TODO: 实现 CRC16-MODBUS 校验逻辑
        return true; // 目前假设校验通过
    }

    public static boolean verifyCrc(byte[] data, char crc) {
        // TODO: 实现 CRC16-MODBUS 校验逻辑
        return true; // 目前假设校验通过
    }

    public static boolean verifyCrc(byte[] data, byte crc) {
        // TODO: 实现 CRC16-MODBUS 校验逻辑
        return true; // 目前假设校验通过
    }

}
