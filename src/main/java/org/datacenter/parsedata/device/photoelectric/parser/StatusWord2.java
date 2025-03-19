package org.datacenter.parsedata.device.photoelectric.parser;


import org.datacenter.parsedata.device.photoelectric.parser.data.*;
/**
 * @author : [dou427]
 * @description : 状态字2的位定义
 */


public  class StatusWord2 {
    // 跟踪状态 (b0-b2)
    private static final short MASK_TRACK_STATUS = 0x0007;     // 0b111
    private static final short TRACK_TARGET_LOST = 0x0000;     // 目标丢失
    private static final short TRACK_CAPTURE_GOOD = 0x0001;    // 捕获好
    private static final short TRACK_MEMORY = 0x0002;          // 记忆跟踪

    // 校轴状态 (b3)
    private static final short MASK_AXIS_STATUS = 0x0008;      // 0b1000
    private static final short AXIS_OFF = 0x0000;              // 关
    private static final short AXIS_ON = 0x0008;               // 开

    // 跟踪通道 (b4)
    private static final short MASK_TRACK_CHANNEL = 0x0010;    // 0b10000
    private static final short CHANNEL_TV = 0x0000;            // 电视
    private static final short CHANNEL_IR = 0x0010;            // 红外

    // 跟踪算法 (b5-b6)
    private static final short MASK_TRACK_ALGORITHM = 0x0060;   // 0b1100000
    private static final short ALGORITHM_CENTROID = 0x0000;     // 质心
    private static final short ALGORITHM_CORRELATION = 0x0020;  // 相关

    // 目标极性 (b7)
    private static final short MASK_TARGET_POLARITY = 0x0080;  // 0b10000000
    private static final short POLARITY_WHITE = 0x0000;        // 白目标
    private static final short POLARITY_BLACK = 0x0080;        // 黑目标

    // 目标类型 (b8)
    private static final short MASK_TARGET_TYPE = 0x0100;      // 0b100000000
    private static final short TYPE_SEA = 0x0000;              // 对海
    private static final short TYPE_AIR = 0x0100;              // 对空

    // 海天线有无 (b9)
    private static final short MASK_SEA_ANTENNA = 0x0200;      // 0b1000000000
    private static final short SEA_ANTENNA_NO = 0x0000;        // 无
    private static final short SEA_ANTENNA_YES = 0x0200;       // 有

    // 字符显示 (b10)
    private static final short MASK_CHAR_DISPLAY = 0x0400;     // 0b10000000000
    private static final short DISPLAY_FULL = 0x0000;          // 全显示
    private static final short DISPLAY_CLEAR = 0x0400;         // 全消隐

    public static StatusWord2Info parseStatus(short word) {
        return new StatusWord2Info(
                parseTrackStatus(word),
                (word & MASK_AXIS_STATUS) == AXIS_ON,
                (word & MASK_TRACK_CHANNEL) == CHANNEL_IR,
                parseTrackAlgorithm(word),
                (word & MASK_TARGET_POLARITY) == POLARITY_BLACK,
                (word & MASK_TARGET_TYPE) == TYPE_AIR,
                (word & MASK_SEA_ANTENNA) == SEA_ANTENNA_YES,
                (word & MASK_CHAR_DISPLAY) == DISPLAY_CLEAR        // 添加字符显示状态
        );
    }

    private static TrackStatus parseTrackStatus(short word) {
        short status = (short)(word & MASK_TRACK_STATUS);
        return switch (status) {
            case TRACK_TARGET_LOST -> TrackStatus.TARGET_LOST;
            case TRACK_CAPTURE_GOOD -> TrackStatus.CAPTURE_GOOD;
            case TRACK_MEMORY -> TrackStatus.MEMORY;
            default -> TrackStatus.UNKNOWN;
        };
    }

    private static TrackAlgorithm parseTrackAlgorithm(short word) {
        short algorithm = (short)(word & MASK_TRACK_ALGORITHM);
        return switch (algorithm) {
            case ALGORITHM_CENTROID -> TrackAlgorithm.CENTROID;
            case ALGORITHM_CORRELATION -> TrackAlgorithm.CORRELATION;
            default -> TrackAlgorithm.UNKNOWN;
        };
    }

}