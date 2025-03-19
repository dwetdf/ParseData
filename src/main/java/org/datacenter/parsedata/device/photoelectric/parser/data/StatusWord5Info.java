package org.datacenter.parsedata.device.photoelectric.parser.data;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatusWord5Info {
    private boolean servoPowerOn;       // 伺服电源
    private boolean gyroPowerOn;        // 陀螺电源
    private boolean cameraPowerOn;      // 相机电源
    private boolean laserPowerOn;       // 激光电源
    private boolean servoReady;         // 伺服就绪
    private boolean gyroReady;          // 陀螺就绪
    private boolean cameraReady;        // 相机就绪
    private boolean laserReady;         // 激光就绪
}