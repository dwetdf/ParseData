package org.datacenter.parsedata.device.photoelectric.parser.data;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public  class StatusWord2Info {
    private TrackStatus trackStatus;        // 跟踪状态
    private boolean axisEnabled;            // 校轴状态
    private boolean isInfraredChannel;      // 跟踪通道
    private TrackAlgorithm trackAlgorithm;  // 跟踪算法
    private boolean isBlackTarget;          // 目标极性
    private boolean isAirTarget;            // 目标类型
    private boolean hasSeaAntenna;          // 海天线有无
    private boolean isDisplayClear;         // 字符显示状态
}



