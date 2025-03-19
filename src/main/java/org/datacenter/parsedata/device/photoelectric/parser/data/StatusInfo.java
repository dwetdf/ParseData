package org.datacenter.parsedata.device.photoelectric.parser.data;

import lombok.AllArgsConstructor;
import lombok.Data;


// 状态信息数据结构

@Data
@AllArgsConstructor
public class StatusInfo {
    private CheckStatus checkStatus;
    private ServoStatus servoStatus;
    private StatusFlags statusFlags;
    private WorkMode workMode;
    private PowerStatus powerStatus;
    private WorkStatus workStatus;
}
