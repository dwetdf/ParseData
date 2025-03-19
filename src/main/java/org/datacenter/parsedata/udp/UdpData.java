package org.datacenter.parsedata.udp;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UdpData {
    private String deviceId;
    private String protocol;
    private byte[] data;

    public byte[] getBytes() {
        return data;
    }
}