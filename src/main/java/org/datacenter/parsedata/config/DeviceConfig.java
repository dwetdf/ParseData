package org.datacenter.parsedata.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
/**
 * @author : [dou427]
 * @description : 设备配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "device")
public class DeviceConfig {
    private List<DeviceProperties> devices;

    @Data
    public static class DeviceProperties {
        private String deviceId;
        private String deviceName;
        private String deviceType;
        private String ipAddress;
        private int port;
        private String protocolType;
        // 摄像头特有属性
        private String mainStreamUrl;
        // 光电设备特有属性
        private String visibleLightUrl;
        // 电侦设备特有属性
        private String username;      // 用户名
        private String password;      // 密码
        private String apiBaseUrl;    // API 基础 URL
    }
}
