package org.datacenter.parsedata.device.photoelectric.controlword;
/**
 * @author : [dou427]
 * @description : 控制字4和5的定义（红外协同控制）
 */

public class ControlWord45 {
    // 控制字4命令定义
    public static final short CMD_NO_ACTION = 0x00;           // 无动作
    public static final short CMD_START_SELF_CHECK = 0x01;    // 启动自检
    public static final short CMD_POLARITY_WHITE_HOT = 0x02;  // 极性转换(白热)
    public static final short CMD_POLARITY_BLACK_HOT = 0x22;  // 极性转换(黑热)
    public static final short CMD_FOCUS_INCREASE = 0x03;      // 调焦增
    public static final short CMD_FOCUS_DECREASE = 0x23;      // 调焦减
    public static final short CMD_AUTO_FOCUS = 0x16;          // 自动调焦
    public static final short CMD_AUTO_GAIN_BRIGHT = 0xAA;    // 自动控制增益、亮度
    public static final short CMD_CONTRAST_INCREASE = 0x04;   // 对比度增
    public static final short CMD_CONTRAST_DECREASE = 0x24;   // 对比度减
    public static final short CMD_BRIGHTNESS_INCREASE = 0x14;  // 亮度增
    public static final short CMD_BRIGHTNESS_DECREASE = 0x15;  // 亮度减

    // 十字线位置控制
    public static final short CMD_CROSS_AZ_INCREASE = 0x06;   // 十字线位置方位增
    public static final short CMD_CROSS_AZ_DECREASE = 0x26;   // 十字线位置方位减
    public static final short CMD_CROSS_EL_INCREASE = 0x07;   // 十字线位置俯仰增
    public static final short CMD_CROSS_EL_DECREASE = 0x27;   // 十字线位置俯仰减
    public static final short CMD_CROSS_LOAD = 0x08;         // 十字线加载
    public static final short CMD_CROSS_HIDE = 0x28;         // 十字线消隐
    public static final short CMD_CHAR_DISPLAY = 0x09;       // 字符显示
    public static final short CMD_CHAR_HIDE = 0x29;          // 字符消隐
    public static final short CMD_SAVE = 0x0B;              // 存储命令
    public static final short CMD_INNER_CALIBRATE = 0x0C;    // 内部校正
    public static final short CMD_OUTER_CALIBRATE = 0x0D;    // 外部校正

    // 视场切换命令
    public static final short CMD_READ_ACCUMULATE_TIME = 0x0F;    // 读取累计工作时间
    public static final short CMD_ADJUST_SAVE_STATUS = 0x10;      // 调用联保状态
    public static final short CMD_SWITCH_LARGE_FOV = 0x30;        // 切换到大视场(18度)
    public static final short CMD_SWITCH_SMALL_FOV = 0x32;        // 切换到小视场(2度)
    public static final short CMD_SWITCH_MID1_FOV = 0x34;         // 切换到中1视场(8度)
    public static final short CMD_SWITCH_MID2_FOV = 0x35;         // 切换到中2视场(4度)

    // TODO:添加电子变倍(2X)
    // 变倍控制
    public static final short CMD_ELECTRONIC_ZOOM = 0x33;         // 电子变倍(2X)

    // 变焦控制
    public static final short CMD_ZOOM_STEP_INCREASE = 0x42;      // 变焦+(步进)
    public static final short CMD_ZOOM_STEP_DECREASE = 0x40;      // 变焦-(步进)
    public static final short CMD_ZOOM_CONT_INCREASE = 0x44;      // 变焦+(连续)
    public static final short CMD_ZOOM_CONT_DECREASE = 0x48;      // 变焦-(连续)
    public static final short CMD_ZOOM_STOP = 0x49;              // 变焦停止

    // 其他控制
    public static final short CMD_EDGE_ENHANCE = 0x36;           // 边缘增强
    public static final short CMD_READ_COLD_TEMP = 0x50;         // 读取制冷温度
    public static final short CMD_CLEAR_DEFECT = 0x51;           // 消除盲元
    public static final short CMD_IR_POWER = 0xFF;               // 红外加电/断电

    // 控制字5特殊值定义
    public static final short CONTROL5_DEFAULT = 0x00;           // 默认值
    public static final short CONTROL5_ZOOM_ON = 0x01;           // 开启
    public static final short CONTROL5_ZOOM_OFF = 0x02;          // 关闭
    public static final short CONTROL5_POWER_ON = 0x01;          // 加电
    public static final short CONTROL5_POWER_OFF = 0x00;         // 断电
}