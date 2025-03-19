package org.datacenter.parsedata.device.photoelectric.parser.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.datacenter.parsedata.device.photoelectric.parser.StatusWord1;

@Data
@AllArgsConstructor
public class PowerStatus {
    private short status;

    public String getDescription() {
        return switch (status) {
            case StatusWord1.POWER_STATUS_OFF -> "关机好";
            case StatusWord1.POWER_STATUS_STARTING -> "正在开机";
            case StatusWord1.POWER_STATUS_ON -> "开机好";
            case StatusWord1.POWER_STATUS_SHUTTING -> "正在关机";
            default -> "未知状态";
        };
    }
}
