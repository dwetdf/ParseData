package org.datacenter.parsedata.device.photoelectric.controlword;

/**
 * @author : [dou427]
 * @description : 控制字2的位定义
 */

public class ControlWord2 {
    // 伺服微调 (b0-b2)
    public static final short SERVO_ADJUST_NONE = 0x0000;     // 不移动
    public static final short SERVO_ADJUST_MODE1 = 0x0001;    // 备用模式1
    public static final short SERVO_ADJUST_MODE2 = 0x0002;    // 备用模式2
    public static final short SERVO_ADJUST_MODE3 = 0x0003;    // 备用模式3
    public static final short SERVO_ADJUST_MODE4 = 0x0004;    // 备用模式4

    // TODO:标定检查 (b0-b1)->(b3-b4)
    public static final short CALIBRATION_VALID = 0x0008;     // TODO:标定有效   0001->0008
    public static final short CALIBRATION_SAVED = 0x0010;      // TODO:标定保存   0002->0010
}