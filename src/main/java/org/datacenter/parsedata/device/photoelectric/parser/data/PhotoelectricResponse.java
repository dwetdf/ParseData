package org.datacenter.parsedata.device.photoelectric.parser.data;

import lombok.Data;
import org.datacenter.parsedata.device.photoelectric.parser.StatusWord1;
/**
 * @author : [dou427]
 * @description : 响应报文
 */
@Data
public class PhotoelectricResponse {
    private short header;          // 报文标识
    private short length;          // 报文长度
    private short sequence;        // 报文编号
    private short[] statusWords;   // 状态字1-6
    private short[] effectWords;   // 效能字1-4
    private short number;          // 编号
    private short laserDistance;   // 激光距离
    private short gdAzimuth;       // GD方位角
    private short gdPitch;         // GD俯仰角
    private short targetAzimuthSpeed;   // 舵塔方位角速度
    private short targetPitchSpeed;     // 舵塔俯仰角速度
    private short azimuthError;         // 方位跟踪误差量
    private short pitchError;           // 俯仰跟踪误差量
    private short fieldAzimuth;         // 视场方位角
    private short fieldPitch;           // 视场俯仰角
    private short azimuthPosition;      // 方位坐标
    private short pitchPosition;        // 俯仰坐标
    private short navigationDistance;    // 航路距离
    private short navigationAzimuth;     // 航路方位误差
    private short navigationPitch;       // 航路俯仰误差
    private short navigationAzimuthSpeed;// 航路方位加速度
    private short navigationPitchSpeed;  // 航路俯仰加速度
    private byte checksum;              // 校验

    // 获取状态信息
    public StatusInfo getStatus() {
        if (statusWords != null && statusWords.length > 0) {
            return StatusWord1.parseStatus(statusWords[0]);
        }
        return null;
    }
}