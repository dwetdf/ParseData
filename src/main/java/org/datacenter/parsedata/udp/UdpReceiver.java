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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.ArrayList;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.datacenter.parsedata.manager.DeviceManager;
/**
 * @author : [dou427]
 * @description : udp客户端
 */
@Slf4j
@Component
public class UdpReceiver {
    private final ApplicationContext applicationContext;
    private final DeviceManager deviceManager;
    private final Map<Integer, DatagramSocket> receiverSockets = new ConcurrentHashMap<>();
    private final Map<Integer, Thread> receiverThreads = new ConcurrentHashMap<>();
    private final Map<Integer, AtomicBoolean> runningFlags = new ConcurrentHashMap<>();

    public UdpReceiver(ApplicationContext applicationContext, DeviceManager deviceManager) {
        this.applicationContext = applicationContext;
        this.deviceManager = deviceManager;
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
                    byte[] buffer = new byte[1024];
                    while (!Thread.currentThread().isInterrupted()) {
                        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                        socket.receive(packet);
                        
                        String senderIp = packet.getAddress().getHostAddress();
                        log.debug("Received UDP data on port {} from {}, length: {}", 
                            port, senderIp, packet.getLength());
                        
                        byte[] data = Arrays.copyOfRange(packet.getData(), 0, packet.getLength());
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
                log.warn("No device found for IP:port {}:{}", senderIp, port);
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
                log.debug("Processing photoelectric data for device: {}", deviceId);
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

        } catch (Exception e) {
            log.error("Error processing received data from {}:{}: {}", senderIp, port, e.getMessage(), e);
        }
    }

    // 验证雷达协议数据
    private boolean validateRadarProtocol(UdpData udpData) {
        if ("Protocol1".equals(udpData.getProtocol())) {
            if (!isProtocol1Data(udpData.getData())) {
                log.error("Invalid Protocol1 data format for device {}, first bytes: {}", 
                    udpData.getDeviceId(),
                    bytesToHex(Arrays.copyOfRange(udpData.getData(), 0, Math.min(16, udpData.getData().length))));
                return false;
            }
        } else if ("Protocol2".equals(udpData.getProtocol())) {
            if (!isProtocol2Data(udpData.getData())) {
                log.error("Invalid Protocol2 data format for device {}, first bytes: {}", 
                    udpData.getDeviceId(),
                    bytesToHex(Arrays.copyOfRange(udpData.getData(), 0, Math.min(16, udpData.getData().length))));
                return false;
            }
        }
        return true;
    }

    private boolean isProtocol1Data(byte[] data) {
        if (data == null || data.length < 4) return false;
        // Protocol1 使用 0x55AA 作为帧头（小端序）
        return (data[0] & 0xFF) == 0xAA && (data[1] & 0xFF) == 0x55;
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
} 