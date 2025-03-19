package org.datacenter.parsedata.device.photoelectric.parser.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.datacenter.parsedata.device.photoelectric.parser.StatusWord1;


/**
 * @author : [dou427]
 * @description : 状态检查
 */



@Data
@AllArgsConstructor
public class CheckStatus {
    private short status;

    public String getDescription() {
        return switch (status) {
            case StatusWord1.CHECK_STATUS_INVALID -> "无效";
            case StatusWord1.CHECK_STATUS_STANDBY1 -> "备用1";
            case StatusWord1.CHECK_STATUS_STANDBY2 -> "备用2";
            case StatusWord1.CHECK_STATUS_CALIBRATE -> "标定检查";
            case StatusWord1.CHECK_STATUS_INVALID2 -> "无效2";
            default -> "未知状态";
        };
    }
}