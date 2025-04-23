package org.datacenter.parsedata.device;
/**
 * @author : [dou427]
 * @description : 设备类型
 */
public enum DeviceType {
    RADAR("雷达设备"),
    PHOTOELECTRIC("光电设备"),
    CAMERA("摄像头设备"),
    ELECTRIC_INVESTIGATION("电侦设备"),
    TALENT("诱骗设备");

    private final String description;

    DeviceType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}