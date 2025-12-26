package org.datacenter.parsedata.device.radar.dto;

import lombok.Data;

/**
 * 搜索模式请求
 */
@Data
public class SearchModeRequest {
    private byte radarCount;                 // 1.雷达数量 1-4
    private byte[] radarIds;                 // 2.雷达ID列表
    private byte[] frequencies;              // 3.频率列表
    private byte[] controls;                 // 4.控制列表(1:收发同时工作, 2:只收工作, 3:只发工作)
    private int detectionRange;              // 5.雷达侦测里程(km)
    private int[] heightLimitsLowNear;       // 6.高度下限数组（距离小于3km）
    private int[] heightLimitsLowFar;        // 7.高度下限数组（距离大于3km）
    private int[] heightLimitsHigh;          // 8.高度上限数组
    private double[] speedLimitsHigh;        // 9.速度上限数组(m/s)
    private double[] speedLimitsLow;         // 10.速度下限数组(m/s)
    private int[] distanceLimitsHigh;        // 11.距离上限数组
    private int[] distanceLimitsLow;         // 12.距离下限数组
    private double[] azimuthOffsets;         // 13.方位补偿数组
    private double[] pitchOffsets;           // 14.俯仰补偿数组
    private double[] distanceOffsets;        // 15.距离补偿数组
    private double[] longitudes;             // 16.经度数组
    private double[] latitudes;              // 17.纬度数组
    private double[] altitudes;              // 18.高度数组
    private double[] installPitchAngles;     // 19.阵面安装仰角数组
    private double[] installRollAngles;      // 20.阵面安装横滚角数组
    private double northCalibrationAngle;    // 21.校北角
}