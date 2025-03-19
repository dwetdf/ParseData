package org.datacenter.parsedata.device.photoelectric.controlword;
/**
 * @author : [dou427]
 * @description : 控制字3的位定义（视频跟踪器）
 */


public  class ControlWord3 {
    // TODO:跟踪通道选择 (b0-b1)->(b0)
    public static final short TRACK_CHANNEL_TV = 0x0000;      // 电视
    public static final short TRACK_CHANNEL_IR = 0x0001;      // 红外

    // TODO:工作模式 (b1-b2)->(b1)  添加TRACK_前缀以区分
    public static final short TRACK_WORK_MODE_WAIT = 0x0000;        // 待机
    public static final short TRACK_WORK_MODE_TRACK = 0x0002;       // 捕获

    // TODO:跟踪目标极性选择 (b2-b3)->(b2)
    public static final short TARGET_POLARITY_WHITE = 0x0000; // 白
    public static final short TARGET_POLARITY_BLACK = 0x0004; // 黑

    // TODO:跟踪模式 (b5-b6)->(b5)
    public static final short TRACK_MODE_RESERVE = 0x0000;    // 备用
    public static final short TRACK_MODE_SKY = 0x0020;        // 对空

    // TODO:跟踪算法 (b7-b8)->(b6-b7)
    public static final short TRACK_ALGO_CENTER = 0x0000;     // 质心
    public static final short TRACK_ALGO_CORRELATION = 0x0040;// TODO:相关 0080->0040

    // 校轴命令 (b8-b10)
    public static final short AXIS_CMD_NONE = 0x0000;         // 不动
    public static final short AXIS_CMD_LEFT = 0x0100;         // 左移1线
    public static final short AXIS_CMD_RIGHT = 0x0200;        // 右移1线
    public static final short AXIS_CMD_UP = 0x0300;          // 上移1线
    public static final short AXIS_CMD_DOWN = 0x0400;        // 下移1线
    public static final short AXIS_CMD_SAVE = 0x0500;        // 保存十字线
    public static final short AXIS_CMD_RESET = 0x0600;       // 恢复默认

    // 校轴开关 (b11)
    public static final short AXIS_SWITCH_OFF = 0x0000;      // 关
    public static final short AXIS_SWITCH_ON = 0x0800;         // 开

    // 海天线开关 (b13)
    public static final short SKY_LINE_OFF = 0x0000;         // 关
    public static final short SKY_LINE_ON = 0x2000;          // 开

    // 跟踪器字符显示 (b15)
    public static final short DISPLAY_ALL = 0x0000;          // 全显示
    public static final short DISPLAY_NONE = (short)0x8000;  // 全消隐
}