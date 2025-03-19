package org.datacenter.parsedata.config;

import lombok.RequiredArgsConstructor;
import org.datacenter.parsedata.udp.UdpReceiver;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.datacenter.parsedata.manager.DeviceManager;
/**
 * @author : [dou427]
 * @description : udp相关设备
 */
@Configuration
@RequiredArgsConstructor
public class UdpConfig {
    private final ApplicationContext applicationContext;
    private final DeviceManager deviceManager;

    @Bean
    @DependsOn("deviceInitializer")
    public UdpReceiver udpReceiver() {
        return new UdpReceiver(applicationContext, deviceManager);
    }
} 