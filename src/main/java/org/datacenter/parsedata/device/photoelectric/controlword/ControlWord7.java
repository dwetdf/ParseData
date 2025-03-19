package org.datacenter.parsedata.device.photoelectric.controlword;
/**
 * @author : [dou427]
 * @description : 控制字7的定义（激光控制）
 */


public class ControlWord7 {
    // 激光加电控制 (b0)
    public static final short LASER_POWER_OFF = 0x0000;      // 断电
    public static final short LASER_POWER_ON = 0x0001;       // 加电

    // 激光先导距离 (b1)
    public static final short LASER_GUIDE_VALID = 0x0000;    // 有效
    public static final short LASER_GUIDE_INVALID = 0x0002;  // 无效

    // 激光能量 (b2-b3)
    public static final short LASER_ENERGY_1HZ = 0x0000;     // 1Hz
    public static final short LASER_ENERGY_5HZ = 0x0004;     // 5Hz
    public static final short LASER_ENERGY_12_5HZ = 0x0008;  // 12.5Hz

    // 激光测距 (b4)
    public static final short LASER_RANGING_STOP = 0x0000;   // 停止
    public static final short LASER_RANGING_START = 0x0010;  // 开始

    // TODO:添加激光自检 (b5)
    // 激光自检(b5)
    public static final short LASER_SELF_CHECK_STOP = 0x0000;  // 自检停止
    public static final short LASER_SELF_CHECK_START = 0x0020; // 自检开始

    // 掩码定义
    public static final short MASK_POWER = 0x0001;          // 加电控制掩码
    public static final short MASK_GUIDE = 0x0002;          // 先导距离掩码
    public static final short MASK_ENERGY = 0x000C;         // 能量掩码
    public static final short MASK_RANGING = 0x0010;        // 测距掩码
}