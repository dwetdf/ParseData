package org.datacenter.parsedata.device;

import lombok.Getter;
import lombok.Setter;
import org.datacenter.parsedata.udp.UdpData;
import org.springframework.scheduling.annotation.Scheduled;
/**
 * @author : [dou427]
 * @description : 抽象设备类
 */
@Getter
@Setter
public abstract class AbstractDevice {
    protected String deviceId;
    protected String deviceName;
    protected DeviceType deviceType;
    protected DeviceStatus status;
    protected String ipAddress;
    protected int port;
    protected String protocolType;

    public AbstractDevice(String deviceId, String deviceName, DeviceType deviceType, String ipAddress, int port, String protocolType) {
        this.deviceId = deviceId;
        this.deviceName = deviceName;
        this.deviceType = deviceType;
        this.ipAddress = ipAddress;
        this.port = port;
        this.status = DeviceStatus.OFFLINE;
        this.protocolType = protocolType;
    }

    public abstract void handleData(UdpData data, String deviceId);

    public abstract void connect();
    public abstract void disconnect();

    
    @Scheduled(fixedRate = 30000) // 每30秒检查一次连接状态
    protected abstract boolean checkConnection();
}