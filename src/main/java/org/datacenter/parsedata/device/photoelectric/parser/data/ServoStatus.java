package org.datacenter.parsedata.device.photoelectric.parser.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.datacenter.parsedata.device.photoelectric.parser.StatusWord1;

@Data
@AllArgsConstructor
public class ServoStatus {
    private short status;

    public String getDescription() {
        return switch (status) {
            case StatusWord1.SERVO_STATUS_STOP_FRAME -> "停托架";
            case StatusWord1.SERVO_STATUS_STOP_GROUND -> "停大地";
            case StatusWord1.SERVO_STATUS_RETURN -> "归零";
            case StatusWord1.SERVO_STATUS_POINT_A -> "目指A";
            case StatusWord1.SERVO_STATUS_POINT_B -> "目指B";
            case StatusWord1.SERVO_STATUS_TRACK -> "跟踪";
            case StatusWord1.SERVO_STATUS_NAVIGATE -> "航路";
            case StatusWord1.SERVO_STATUS_STABLE -> "稳瞄";
            default -> "未知状态";
        };
    }
}