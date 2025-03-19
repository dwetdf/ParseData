package org.datacenter.parsedata.device.photoelectric.parser.data;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WorkStatus {
    private boolean isNormal;  // true: 正常, false: 故障
}
