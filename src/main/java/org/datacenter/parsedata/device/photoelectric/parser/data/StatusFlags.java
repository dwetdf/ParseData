package org.datacenter.parsedata.device.photoelectric.parser.data;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatusFlags {
    private boolean returnGood;      // 归零好
    private boolean trackGood;       // 跟踪好
    private boolean adjustPosition;  // 调整到位
    private boolean memoryTrack;     // 记忆跟踪
}
