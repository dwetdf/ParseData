package org.datacenter.parsedata.device.photoelectric.parser;
import org.datacenter.parsedata.device.photoelectric.parser.data.*;

/**
 * @author : [dou427]
 * @description : 状态字1的位定义
 */
public class StatusWord1 {
    // 工作状态 (b0-b1)
    public  static final short MASK_WORK_STATUS = 0x0003;      // 0b11
    public static final short WORK_STATUS_NORMAL = 0x0000;    // 正常 (b0=0, b1=0)
    public  static final short WORK_STATUS_FAULT = 0x0001;     // 故障 (b0=1, b1=0)

    // 检查状态 (b2-b4)
    public  static final short MASK_CHECK_STATUS = 0x001C;     // 0b11100
    public static final short CHECK_STATUS_INVALID = 0x0000;  // 无效
    public  static final short CHECK_STATUS_STANDBY1 = 0x0004; // 备用1
    public  static final short CHECK_STATUS_STANDBY2 = 0x0008; // 备用2
    public  static final short CHECK_STATUS_CALIBRATE = 0x000C;// 标定检查
    public  static final short CHECK_STATUS_INVALID2 = 0x0010; // 无效2

    // 伺服状态 (b5-b8)
    public  static final short MASK_SERVO_STATUS = 0x01E0;     // 0b111100000
    public  static final short SERVO_STATUS_STOP_FRAME = 0x0020;   // 停托架
    public  static final short SERVO_STATUS_STOP_GROUND = 0x0040;  // 停大地
    public  static final short SERVO_STATUS_RETURN = 0x0060;       // 归零
    public  static final short SERVO_STATUS_POINT_A = 0x0080;      // 目指A
    public  static final short SERVO_STATUS_POINT_B = 0x00A0;      // 目指B
    public  static final short SERVO_STATUS_TRACK = 0x00C0;        // 跟踪
    public static final short SERVO_STATUS_NAVIGATE = 0x00E0;     // 航路
    public  static final short SERVO_STATUS_STABLE = 0x0100;       // 稳瞄

    // 状态标志位 (b9-b12)
    public  static final short MASK_STATUS_FLAGS = 0x1E00;     // 0b1111000000000
    public  static final short FLAG_RETURN_GOOD = 0x0200;      // 归零好
    public  static final short FLAG_TRACK_GOOD = 0x0400;       // 跟踪好
    public  static final short FLAG_ADJUST_POSITION = 0x0800;  // 调整到位
    public  static final short FLAG_MEMORY_TRACK = 0x1000;     // 记忆跟踪

    // 工作方式 (b13-b14)
    public  static final short MASK_WORK_MODE = 0x6000;        // 0b110000000000000
    public  static final short WORK_MODE_AUTO = 0x0000;        // 自动
    public  static final short WORK_MODE_MANUAL = 0x2000;      // 人工

    // 开机状态 (b14-b15)
    public  static final short MASK_POWER_STATUS = (short)0x8000;     // 0b1000000000000000
    public  static final short POWER_STATUS_OFF = (short)0x0000;      // 关机好
    public  static final short POWER_STATUS_STARTING = (short)0x2000; // 正在开机
    public  static final short POWER_STATUS_ON = 0x4000;       // 开机好
    public  static final short POWER_STATUS_SHUTTING = 0x6000; // 正在关机

    // 解析状态字1的所有信息
    public static StatusInfo parseStatus(short statusWord) {
        return new StatusInfo(
                parseCheckStatus(statusWord),
                parseServoStatus(statusWord),
                parseStatusFlags(statusWord),
                parseWorkMode(statusWord),
                parsePowerStatus(statusWord),
                parseWorkStatus(statusWord)
        );
    }

    private static CheckStatus parseCheckStatus(short statusWord) {
        short status = (short)(statusWord & MASK_CHECK_STATUS);
        return new CheckStatus(status);
    }

    private static ServoStatus parseServoStatus(short statusWord) {
        short status = (short)(statusWord & MASK_SERVO_STATUS);
        return new ServoStatus(status);
    }

    private static StatusFlags parseStatusFlags(short statusWord) {
        short flags = (short)(statusWord & MASK_STATUS_FLAGS);
        return new StatusFlags(
                (flags & FLAG_RETURN_GOOD) != 0,
                (flags & FLAG_TRACK_GOOD) != 0,
                (flags & FLAG_ADJUST_POSITION) != 0,
                (flags & FLAG_MEMORY_TRACK) != 0
        );
    }

    private static WorkMode parseWorkMode(short statusWord) {
        short mode = (short)(statusWord & MASK_WORK_MODE);
        return new WorkMode(mode == WORK_MODE_AUTO);
    }

    private static PowerStatus parsePowerStatus(short statusWord) {
        short status = (short)(statusWord & MASK_POWER_STATUS);
        return new PowerStatus(status);
    }

    private static WorkStatus parseWorkStatus(short statusWord) {
        short status = (short)(statusWord & MASK_WORK_STATUS);
        return new WorkStatus(status == WORK_STATUS_NORMAL);
    }
}
