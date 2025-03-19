package org.datacenter.parsedata.service.exception;
/**
 * @author : [dou427]
 * @description : 异常处理
 */
public class ConfigurationException extends RuntimeException {
    public ConfigurationException(String message) {
        super(message);
    }

    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
} 