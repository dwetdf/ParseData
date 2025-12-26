package org.datacenter.parsedata.udp;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.radar.RadarDevice;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricDevice;
import org.springframework.stereotype.Component;
import org.springframework.context.event.EventListener;
import org.datacenter.parsedata.service.event.ConfigurationChangedEvent;
import org.datacenter.parsedata.config.DeviceConfig;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationContext;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.util.Arrays;
import org.datacenter.parsedata.config.BaseCache;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.ArrayList;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.datacenter.parsedata.manager.DeviceManager;
import org.datacenter.parsedata.device.photoelectric.service.DeviceControlService;
import org.datacenter.parsedata.util.PhotoElectronicByteUtil.*;
/**
 * @author : [dou427]
 * @description : udp客户端
 */
@Slf4j
@Component
public class UdpReceiver {
    private final DeviceManager deviceManager;
    private final DeviceControlService deviceControlService;
    private final Map<Integer, DatagramSocket> receiverSockets = new ConcurrentHashMap<>();
    private final Map<Integer, Thread> receiverThreads = new ConcurrentHashMap<>();
    private final Map<Integer, AtomicBoolean> runningFlags = new ConcurrentHashMap<>();
    private static int counter = 0;
    private static int counterType = 0;  // 1: 方位操纵, 2: 俯仰操纵

    public UdpReceiver(
            DeviceManager deviceManager,
            DeviceControlService deviceControlService) {
        this.deviceManager = deviceManager;
        this.deviceControlService = deviceControlService;
    }

    @PostConstruct
    private void init() {
        // 为雷达设备创建接收器
        for (RadarDevice device : getRadarDevices()) {
            int port = device.getPort();
            if (!receiverSockets.containsKey(port)) {
                startReceiver(port);
            }
        }

        for (PhotoelectricDevice device : getPhotoelectricDevices()) {
            int port = device.getPort();
            if (!receiverSockets.containsKey(port)) {
                startReceiver(port);
            }
        }
        
        // 打印所有监听的端口
        log.info("UDP receivers started for ports: {}", 
            receiverSockets.keySet().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "))
        );
    }

    @EventListener
    public void handleConfigurationChangedEvent(ConfigurationChangedEvent event) {
        log.info("Handling configuration change for UDP receivers...");
        DeviceConfig newConfig = event.getNewConfig();
        
        // 收集所有新配置中的端口
        Set<Integer> newPorts = new HashSet<>();
        newConfig.getDevices().forEach(device -> {
            if ("RADAR".equals(device.getDeviceType()) || 
                "PHOTOELECTRIC".equals(device.getDeviceType())) {
                newPorts.add(device.getPort());
            }
        });

        // 停止不再需要的接收器
        Set<Integer> portsToRemove = receiverSockets.keySet().stream()
            .filter(port -> !newPorts.contains(port))
            .collect(Collectors.toSet());

        portsToRemove.forEach(port -> {
            log.info("Stopping UDP receiver for removed port: {}", port);
            stopReceiver(port);
        });

        // 启动新的接收器
        newPorts.forEach(port -> {
            if (!receiverSockets.containsKey(port)) {
                log.info("Starting new UDP receiver for port: {}", port);
                startReceiver(port);
            }
        });

        log.info("UDP receivers updated, active ports: {}", 
            receiverSockets.keySet().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "))
        );
    }

    private void startReceiver(int port) {
        try {
            DatagramSocket socket = new DatagramSocket(port);
            receiverSockets.put(port, socket);

            Thread receiverThread = new Thread(() -> {
                log.info("Starting UDP receiver on port {}", port);
                try {
                    byte[] buffer = new byte[8192];
                    socket.setReceiveBufferSize(65536);
                    while (!Thread.currentThread().isInterrupted()) {
                        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                        socket.receive(packet);
                        
                        String senderIp = packet.getAddress().getHostAddress();
//                        log.info("Received UDP data on port {} from {}, length: {}",
//                            port, senderIp, packet.getLength());
                        
                        byte[] data = Arrays.copyOfRange(packet.getData(), 0, packet.getLength());
                        // 打印16进制报文数据
                        // StringBuilder hexDump = new StringBuilder();
                        // for (byte b : data) {
                        //     hexDump.append(String.format("%02X ", b));
                        // }
//                        log.info("Received packet hex dump: {}", hexDump.toString());
                        
                        handleReceivedData(data, senderIp, port);
                    }
                } catch (SocketException e) {
                    if (!socket.isClosed()) {
                        log.error("Socket error on port {}", port, e);
                    }
                } catch (Exception e) {
                    log.error("Error in UDP receiver on port {}", port, e);
                }
            }, "UdpReceiver-" + port);

            receiverThread.setDaemon(true);
            receiverThread.start();
            receiverThreads.put(port, receiverThread);
            
            log.info("UDP receiver started on port {}", port);
        } catch (SocketException e) {
            log.error("Failed to start UDP receiver on port {}", port, e);
        }
    }

    private void handleReceivedData(byte[] data, String senderIp, int port) {
        try {
            // 查找匹配的雷达设备
            RadarDevice matchedRadarDevice = getRadarDevices().stream()
                .filter(device -> device.getIpAddress().equals(senderIp) && device.getPort() == port)
                .findFirst()
                .orElse(null);

                
            // 查找匹配的光电设备
            PhotoelectricDevice matchedPhotoelectricDevice = getPhotoelectricDevices().stream()
                .filter(device -> device.getIpAddress().equals(senderIp) && device.getPort() == port)
                .findFirst()
                .orElse(null);

            if (matchedRadarDevice == null && matchedPhotoelectricDevice == null) {
                //log.warn("No device found for IP:port {}:{}", senderIp, port);
                return;
            }

            // 创建UdpData对象
            UdpData udpData;
            if (matchedRadarDevice != null) {
                udpData = UdpData.builder()
                    .deviceId(matchedRadarDevice.getDeviceId())
                    .protocol(matchedRadarDevice.getProtocolType())
                    .data(data)
                    .build();

                // 验证雷达协议数据
                if (!validateRadarProtocol(udpData)) {
                    return;
                }

                matchedRadarDevice.handleData(udpData, udpData.getDeviceId());
            } else {
                String deviceId = matchedPhotoelectricDevice.getDeviceId();
                //log.info("Processing photoelectric data for device: {}", deviceId);
                udpData = UdpData.builder()
                    .deviceId(deviceId)
                    .protocol(matchedPhotoelectricDevice.getProtocolType())
                    .data(data)
                    .build();

                matchedPhotoelectricDevice.handleData(udpData, deviceId);
            }

            log.debug("Processed UDP data: deviceId={}, protocol={}, data length={}", 
                udpData.getDeviceId(), 
                udpData.getProtocol(), 
                udpData.getData().length);

            // 光电设备数据验证和处理
            if (matchedPhotoelectricDevice != null) {
                // 验证数据长度
                if (data.length == 66) {
                    // 解析消息标识
                    int messageId = ((data[0] & 0xFF) << 8) | (data[1] & 0xFF);
                    
                    if (messageId == 0x0250) {  // 验证消息标识
                        // 更新接收缓存
                        BaseCache.receiveMessage = data.clone();
                        

                    //     // 检查归零状态
                    //     int statusWord1 = ((data[2] & 0xFF) << 8) | (data[3] & 0xFF);
                    //     if ((statusWord1 & 0x0001) == 1) {  // 归零状态位为1
                    //         log.info("Device {} status: return to zero completed, updating control word", 
                    //             matchedPhotoelectricDevice.getDeviceId());
                            
                    //         // 修改控制字1，设置停托架状态
                    //         byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
                    //         int newValue = (bytesToUnsignedShort(controlWord1) & 0xFF0F) | 0x10;
                    //         BaseCache.sendContent.setControlWord1(intToBytes(newValue));
                    //         BaseCache.sendContent.setCheckSumAndRewriteContol();
                            
                    //     }

                    //     // 发送响应消息
                    //     BaseCache.sendContent.setCheckSumAndRewriteContol();
                    //     deviceControlService.sendCommand(matchedPhotoelectricDevice.getDeviceId(), senderIp, port, 
                    //         BaseCache.sendContent.getMessage());

                       
                    }
                }
            }

        } catch (Exception e) {
            //log.error("Error processing received data from {}:{}: {}", senderIp, port, e.getMessage(), e);
        }
    }

    // 验证雷达协议数据
    private boolean validateRadarProtocol(UdpData udpData) {
        if ("Protocol1".equals(udpData.getProtocol())) {
            if (!isProtocol1Data(udpData.getData())) {
                //log.error("Invalid Protocol1 data format for device {}, first bytes: {}",
//                    udpData.getDeviceId(),
//                    bytesToHex(Arrays.copyOfRange(udpData.getData(), 0, Math.min(16, udpData.getData().length))));
                    return false;
            }
        } else if ("Protocol2".equals(udpData.getProtocol())) {
            if (!isProtocol2Data(udpData.getData())) {
                //log.error("Invalid Protocol2 data format for device {}, first bytes: {}",
                   // udpData.getDeviceId(),
                   // bytesToHex(Arrays.copyOfRange(udpData.getData(), 0, Math.min(16, udpData.getData().length))));
                return false;
            }
        }
        return true;
    }

    private boolean isProtocol1Data(byte[] data) {
        if (data == null || data.length < 4) return false;
        // Protocol1 使用 0x55AAFF02 作为帧头（小端序）
        // 小端序：AA 55 02 FF
        return (data[0] & 0xFF) == 0xAA && 
               (data[1] & 0xFF) == 0x55 && 
               (data[2] & 0xFF) == 0x02 && 
               (data[3] & 0xFF) == 0xFF;
    }

    private boolean isProtocol2Data(byte[] data) {
        if (data == null || data.length < 4) return false;
        // Protocol2 使用 0xAA55 作为帧头（大端序）
        return (data[0] & 0xFF) == 0x55 && (data[1] & 0xFF) == 0xAA;
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            hexString.append(String.format("%02X ", b));
        }
        return hexString.toString().trim();
    }

    private void stopReceiver(int port) {
        // 设置停止标志
        AtomicBoolean running = runningFlags.get(port);
        if (running != null) {
            running.set(false);
        }

        // 关闭socket
        DatagramSocket socket = receiverSockets.remove(port);
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }

        // 等待线程结束
        Thread thread = receiverThreads.remove(port);
        if (thread != null) {
            try {
                thread.interrupt();
                thread.join(1000); // 等待最多1秒
            } catch (InterruptedException e) {
                log.warn("Interrupted while waiting for receiver thread to stop on port {}", port);
                Thread.currentThread().interrupt();
            }
        }

        runningFlags.remove(port);
        log.info("UDP receiver stopped on port {}", port);
    }

    @PreDestroy
    public void shutdown() {
        log.info("Shutting down all UDP receivers...");
        new ArrayList<>(receiverSockets.keySet()).forEach(this::stopReceiver);
        log.info("All UDP receivers shut down");
    }

    private List<RadarDevice> getRadarDevices() {
        return deviceManager.getRadarDevices();
    }

    private List<PhotoelectricDevice> getPhotoelectricDevices() {
        return deviceManager.getPhotoelectricDevices();
    }

    // 处理计数器逻辑
    private void handleCounter() {
        if (counter > 1) {
            log.debug("Counter decremented: {}", counter);
            counter--;
        } else {
            counter = 0;
            
            switch (counterType) {
                case 1:  // 方位操纵
                    BaseCache.sendContent.setJoystickAzimuth(0);
                    break;
                case 2:  // 俯仰操纵
                    BaseCache.sendContent.setJoystickElevation(0);
                    break;
            }
            
            if (counterType > 0) {
                BaseCache.sendContent.setCheckSumAndRewriteContol();
            }
            
            counterType = 0;
        }
    }

    private int bytesToUnsignedShort(byte[] bytes) {
        return ((bytes[0] & 0xFF) << 8) | (bytes[1] & 0xFF);
    }

    private byte[] intToBytes(int value) {
        return new byte[] {
            (byte) ((value >> 8) & 0xFF),
            (byte) (value & 0xFF)
        };
    }
} 