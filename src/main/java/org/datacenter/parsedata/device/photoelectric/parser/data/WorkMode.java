package org.datacenter.parsedata.device.photoelectric.parser.data;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WorkMode {
    private boolean isAuto;  // true: 自动, false: 人工
}