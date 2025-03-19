package org.datacenter.parsedata.device.photoelectric.parser;

import org.datacenter.parsedata.device.photoelectric.parser.data.StatusWord5Info;
/**
 * @author : [dou427]
 * @description : 状态字5的位定义
 */
public class StatusWord5 {
    // 各个位的掩码定义
    private static final short MASK_SERVO_POWER = 0x0001;          // b0: 伺服电源
    private static final short MASK_GYRO_POWER = 0x0002;           // b1: 陀螺电源
    private static final short MASK_CAMERA_POWER = 0x0004;         // b2: 相机电源
    private static final short MASK_LASER_POWER = 0x0008;          // b3: 激光电源
    private static final short MASK_SERVO_READY = 0x0010;          // b4: 伺服就绪
    private static final short MASK_GYRO_READY = 0x0020;           // b5: 陀螺就绪
    private static final short MASK_CAMERA_READY = 0x0040;         // b6: 相机就绪
    private static final short MASK_LASER_READY = 0x0080;          // b7: 激光就绪

    public static StatusWord5Info parseStatus(short word) {
        return new StatusWord5Info(
                (word & MASK_SERVO_POWER) != 0,     // 伺服电源状态
                (word & MASK_GYRO_POWER) != 0,      // 陀螺电源状态
                (word & MASK_CAMERA_POWER) != 0,    // 相机电源状态
                (word & MASK_LASER_POWER) != 0,     // 激光电源状态
                (word & MASK_SERVO_READY) != 0,     // 伺服就绪状态
                (word & MASK_GYRO_READY) != 0,      // 陀螺就绪状态
                (word & MASK_CAMERA_READY) != 0,    // 相机就绪状态
                (word & MASK_LASER_READY) != 0      // 激光就绪状态
        );
    }
}


