package org.datacenter.parsedata.device.photoelectric.controlword;
/**
 * @author : [dou427]
 * @description : 控制字6的定义（电视控制）
 */


public class ControlWord6 {
    // 基本控制命令
    public static final short CMD_NO_ACTION = 0x00;           // 无动作
    public static final short CMD_SELF_CHECK = 0x1F;          // 自检
    public static final short CMD_FIELD_DECREASE = 0x01;      // 视场减/焦距减（连续）
    public static final short CMD_FIELD_INCREASE = 0x02;      // 视场增/焦距增（连续）

    // 视场控制
    public static final short CMD_LARGE_FIELD = 0x2B;         // 大视场
    public static final short CMD_SMALL_FIELD = 0x2C;         // 小视场
    public static final short CMD_AUTO_FOCUS = 0x2F;          // 自动调焦

    // 焦距控制
    public static final short CMD_FOCUS_SPEED = 0x33;         // 调焦速度+
    public static final short CMD_FOCUS_SPEED_ADJ = 0x44;     // 调焦速度
    public static final short CMD_FOCUS_INCREASE = 0x0C;      // 调焦+
    public static final short CMD_FOCUS_DECREASE = 0x0D;      // 调焦-

    // 光谱模式
    public static final short CMD_NEAR_IR = 0x4E;            // 近红外
    public static final short CMD_VISIBLE_LIGHT = 0x4F;      // 可见光

    // 增益控制
    public static final short CMD_GAIN_AUTO = 0x03;          // 增益自动
    public static final short CMD_GAIN_INCREASE = 0x04;      // 增益+
    public static final short CMD_GAIN_DECREASE = 0x05;      // 增益-

    // 亮度控制
    public static final short CMD_BRIGHT_INCREASE = 0x1B;    // 亮度+
    public static final short CMD_BRIGHT_DECREASE = 0x1C;    // 亮度-

    // 饱和度控制
    public static final short CMD_SATURATION_SWITCH = 0x1D;  // 饱和度开关
    public static final short CMD_SATURATION_INCREASE = 0x1E; // 饱和度+
    public static final short CMD_SATURATION_DECREASE = 0x1F; // 饱和度-

    // 图像增强
    public static final short CMD_IMAGE_ENHANCE = 0x4C;      // 图像增强使能
    public static final short CMD_IMAGE_ENHANCE_OFF = 0x4D;  // 图像增强使能关

    // 测光区域控制
    public static final short CMD_METERING_CENTER = 0x80;    // 测光区域中心
    public static final short CMD_METERING_FULL = 0x81;      // 测光区域全屏
    public static final short CMD_METERING_TOP = 0x82;       // 测光区域上部
    public static final short CMD_METERING_MID = 0x83;       // 测光区域中部
    public static final short CMD_METERING_BOTTOM = 0x84;    // 测光区域下部
    public static final short CMD_METERING_LEFT = 0x85;      // 测光区域左部
    public static final short CMD_METERING_RIGHT = 0x86;     // 测光区域右部

    // 十字线控制
    public static final short CMD_CROSS_ON = 0x87;           // 十字线有
    public static final short CMD_CROSS_OFF = 0x88;          // 十字线无
    public static final short CMD_CROSS_X_INCREASE = 0x89;   // 十字线x+
    public static final short CMD_CROSS_X_DECREASE = 0x8A;   // 十字线x-
    public static final short CMD_CROSS_Y_INCREASE = 0x8B;   // 十字线y+
    public static final short CMD_CROSS_Y_DECREASE = 0x8C;   // 十字线y-

    // 设置保存
    public static final short CMD_SAVE_SETTINGS = 0x32;      // 保存设置
}
