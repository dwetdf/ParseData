package org.datacenter.parsedata.device.photoelectric.command;

/**
 * @author : [dou427]
 * @description : 光电设备控制命令相关常量定义
 */
public class CommandConstants {
    // 消息长度和头部定义
    public static final int MESSAGE_LENGTH = 86;
    public static final short MESSAGE_HEADER = (short) 0x0520;

    // 2. 字段偏移量定义（每个字段2字节）
    public static class Offset {
        public static final int MESSAGE_IDENTIFIER = 0;     // 报文标识
        public static final int MESSAGE_LENGTH = 2;         // 报文长度
        public static final int MESSAGE_SEQUENCE = 4;       // 报文编号
        public static final int CONTROL_WORD_1 = 6;         // 控制字1
        public static final int CONTROL_WORD_2 = 8;         // 控制字2
        public static final int CONTROL_WORD_3 = 10;        // 控制字3
        public static final int CONTROL_WORD_4 = 12;        // 控制字4
        public static final int CONTROL_WORD_5 = 14;        // 控制字5
        public static final int CONTROL_WORD_6 = 16;        // 控制字6
        public static final int CONTROL_WORD_7 = 18;        // 控制字7
        public static final int CONTROL_WORD_8 = 20;        // 控制字8
        public static final int CONTROL_WORD_9 = 22;        // 控制字9
        public static final int CONTROL_WORD_10 = 24;       // 控制字10
        public static final int RESERVED_BYTES1 = 26;        // 备用字节1
        public static final int TARGET_DISTANCE = 28;       // 目标距离
        public static final int TARGET_AZIMUTH = 30;        // 目标方位角
        public static final int TARGET_PITCH = 32;          // 目标俯仰角
        public static final int RESERVED_BYTES2 = 34;        // 备用字节2
        public static final int AZIMUTH_CORRECTION = 36;    // 标定方位修正量
        public static final int PITCH_CORRECTION = 38;      // 标定俯仰修正量
        public static final int NAVIGATION_ANGLE = 40;      // 航向角
        public static final int RESERVED_BYTES3 = 42;        // 备用字节3
        public static final int JOYSTICK_AZIMUTH = 56;      // 操纵杆方位量
        public static final int JOYSTICK_ELEVATION = 58;     // 操纵杆俯仰量
        public static final int ANALOG_TARGET_DISTANCE = 60; // 模拟目标距离
        public static final int RESERVED_BYTES4 = 62;        // 备用字节4
        public static final int NAVIGATION_NUMBER = 76;     // 航路编号
        public static final int RESERVED_BYTES5 = 78;        // 备用字节5
        public static final int CHECKSUM = 85;              // 校验（最后1字节）
    }

    // 3. 参数范围定义
    public static class Range {
        public static final int TARGET_DISTANCE_MIN = 200;
        public static final int TARGET_DISTANCE_MAX = 30000;
        public static final int AZIMUTH_MIN = -180;
        public static final int AZIMUTH_MAX = 180;
        public static final int PITCH_MIN = -25;
        public static final int PITCH_MAX = 85;
        public static final int AZIMUTH_CORRECTION_MIN = -2;
        public static final int AZIMUTH_CORRECTION_MAX = 2;
        public static final int PITCH_CORRECTION_MIN = -2;
        public static final int PITCH_CORRECTION_MAX = 2;
        public static final int NAVIGATION_ANGLE_MIN = 0;
        public static final int NAVIGATION_ANGLE_MAX = 360;
        public static final int JOYSTICK_AZIMUTH_MIN = -2048;
        public static final int JOYSTICK_AZIMUTH_MAX = 2047;
        public static final int JOYSTICK_PITCH_MIN = -2048;
        public static final int JOYSTICK_PITCH_MAX = 2047;
        public static final int ANALOG_TARGET_DISTANCE_MIN = 200;
        public static final int ANALOG_TARGET_DISTANCE_MAX = 14000;
        public static final int NAVIGATION_NUMBER_MIN = 0;
        public static final int NAVIGATION_NUMBER_MAX = 65535;
    }
}

// TODO：GRH在此处补完了部分参数范围定义和字段偏移量定义