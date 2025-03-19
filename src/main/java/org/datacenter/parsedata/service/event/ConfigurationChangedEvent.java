package org.datacenter.parsedata.service.event;

import lombok.Getter;
import org.datacenter.parsedata.config.DeviceConfig;
import org.springframework.context.ApplicationEvent;
/**
 * @author : [dou427]
 * @description : 配置更新事件
 */
@Getter
public class ConfigurationChangedEvent extends ApplicationEvent {
    private final DeviceConfig newConfig;

    public ConfigurationChangedEvent(Object source, DeviceConfig newConfig) {
        super(source);
        this.newConfig = newConfig;
    }
} 