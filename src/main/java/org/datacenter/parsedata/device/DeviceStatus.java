package org.datacenter.parsedata.device;
/**
 * @author : [dou427]
 * @description : 设备状态
 */
public enum DeviceStatus {
    OFFLINE("离线"),
    ONLINE("在线"),
    ERROR("错误"),
    CONNECTING("连接中");

    private final String description;

    DeviceStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}