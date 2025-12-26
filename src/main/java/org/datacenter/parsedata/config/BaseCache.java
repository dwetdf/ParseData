package org.datacenter.parsedata.config;
import org.datacenter.parsedata.device.photoelectric.message.*;

/**
 * @author : [dou427]
 * @description : 全局缓存
 */

public class BaseCache {

    // 接收的消息体
    public static byte[] receiveMessage;

    // 发送的消息体
    public static ControlToGd sendContent = new ControlToGd();
    public static byte[] receiveMessagev2;

    public static ControlToGd2 sendContentv2 = new ControlToGd2();
    // UDP服务器类型
    public static int udpServerType = 1;  // 默认为类型1
    
    // 发送的消息体2
    public static ControlToGd sendContent2 = new ControlToGd();

    // 操纵控制计数器已移至DeviceControlService类中
    // public static int counterType = 0;  // 计数器类型：1-方位，2-俯仰
    // public static int counter = 0;      // 操作计数器：长按3000，短按4

}