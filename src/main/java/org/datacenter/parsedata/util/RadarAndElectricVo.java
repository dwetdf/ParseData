package org.datacenter.parsedata.util;

import lombok.Data;

@Data
public class RadarAndElectricVo {
    private int targetDistance;    // 目标距离
    private double targetAzimuth;  // 目标方位角
    private double targetElevation;// 目标俯仰角
    private int type;             // 引导类型：1雷达 2电侦 3融合
    private int deflection;       // 方位角偏量修正值
} 