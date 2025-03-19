package org.datacenter.parsedata.device.photoelectric.controlword;
/**
 * @author : [dou427]
 * @description : 控制字1的位定义
 */

public class ControlWord1 {
    // 工作状态 (b0)
    public static final short WORK_STATE_COMBAT = 0x0000;      // 战斗
    public static final short WORK_STATE_CHECK = 0x0001;       // 检查

    // 检查模式 (b1-b3)
    public static final short CHECK_MODE_INVALID = 0x0000;     // 无效
    public static final short CHECK_MODE_STATUS = 0x0002;      // 状态检查
    public static final short CHECK_MODE_STANDARD = 0x0008;    // 标定检查

    // TODO：GRH由b3-b6改为b4-b7
    // GD指令 (b4-b7)
    public static final short GD_CMD_INVALID = 0x0000;        // 无效
    public static final short GD_CMD_STOP_BAY = 0x0010;      // TODO：停止开火改为停托架 STOP_FIRE STOP_BAY   数据也改了
    public static final short GD_CMD_STOP_GROUND = 0x0020;    // TODO：停止对地改为停大地     数据也改了
    public static final short GD_CMD_RETURN = 0x0030;         // TODO：归零 0018->0030
    public static final short GD_CMD_TARGET_A = 0x0040;       // TODO：目标A    0020->0040
    public static final short GD_CMD_TARGET_B = 0x0050;       // TODO：目标B   0028->0050
    public static final short GD_CMD_TRACK = 0x0060;          // TODO：跟踪    0030->0060
    public static final short GD_CMD_NAVIGATION = 0x0080;     // TODO：航路    0040->0080
    public static final short GD_CMD_STABLE = 0x0090;         // TODO：稳瞄    0048->0090

    // 工作方式 (b8-b9)
    public static final short WORK_MODE_AUTO = 0x0000;        // 自动
    public static final short WORK_MODE_MANUAL = 0x0100;      // 人工
    // TODO：GRH对照表格是否删除不存在的WORK_MODE_INVALID
    public static final short WORK_MODE_INVALID = 0x0000;     // 无效

    // 火控 (b10-b11)
    public static final short FIRE_CTRL_INVALID = 0x0000;     // 无效
    public static final short FIRE_CTRL_START = 0x0400;       // 开火
    public static final short FIRE_CTRL_STOP = 0x0800;        // 停火

    // 伺服开关机 (b15)
    public static final short SERVO_ON = (short) 0x8000;      // 开机
    public static final short SERVO_OFF = (short) 0x0000;     // 关机
}