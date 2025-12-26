package org.datacenter.parsedata.device.photoelectric.service;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.config.BaseCache;
import org.datacenter.parsedata.device.photoelectric.controlword.ControlWord2;
import org.datacenter.parsedata.device.photoelectric.controlword.ControlWord45;
import org.datacenter.parsedata.device.photoelectric.message.ControlToGd;
import org.datacenter.parsedata.device.photoelectric.message.GdToControl;
import org.datacenter.parsedata.udp.UdpData;
import org.opencv.tracking.Tracking;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import static org.datacenter.parsedata.util.PhotoElectronicByteUtil.*;

/**
 * @author : [dou427]
 * @description : 光电设备控制服务
 */
@Slf4j
@Service
public class DeviceControlService {
    private final DataProcessingService dataProcessingService;
    private short sequenceNumber = 0;

    // 添加持续发送相关的成员变量
    private final ScheduledExecutorService scheduler; // 使用配置的线程池
    private ScheduledFuture<?> continuousSendingTask;
    private final AtomicBoolean isContinuousSendingActive = new AtomicBoolean(false);
    private String activeDeviceId;
    private String activeIpAddress;
    private int activePort;
    private static final int DEFAULT_SEND_INTERVAL_MS = 20; // 默认每20ms发送一次

    // 添加计数器变量（原本在UdpReceiver中）
    private static int counter = 0;
    private static int counterType = 0;  // 1: 方位操纵, 2: 俯仰操纵
    private boolean IfClear=false;
    // 添加跟踪状态变量，用于控制跟踪模式的切换
    private boolean isTracking = false;
    // 添加捕获状态变量，用于控制捕获与待机模式的切换
    private boolean isCapture = false;
    
    // 添加设备级别的锁，解决共享资源竞争问题
    private final ConcurrentHashMap<String, ReentrantLock> deviceLocks = new ConcurrentHashMap<>();
    
    public DeviceControlService(DataProcessingService dataProcessingService,
                               @Qualifier("deviceControlScheduler") ScheduledExecutorService scheduler) {
        this.dataProcessingService = dataProcessingService;
        this.scheduler = scheduler;
    }
    
    /**
     * 获取设备专用锁，确保同一设备的操作串行执行
     */
    private ReentrantLock getDeviceLock(String deviceId) {
        return deviceLocks.computeIfAbsent(deviceId, k -> new ReentrantLock());
    }
    
    /**
     * 安全地执行需要访问 BaseCache.sendContent 的操作
     * @param deviceId 设备ID
     * @param operation 要执行的操作
     * @param operationName 操作名称（用于日志）
     * @param timeoutSeconds 超时时间（秒），默认5秒
     */
    private void safeExecuteWithLock(String deviceId, Runnable operation, String operationName, int timeoutSeconds) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        boolean acquired = false;
        
        try {
            acquired = deviceLock.tryLock(timeoutSeconds, TimeUnit.SECONDS);
            if (!acquired) {
                log.error("Failed to acquire lock for device {} within {} seconds for operation: {}", 
                    deviceId, timeoutSeconds, operationName);
                throw new RuntimeException("Lock acquisition timeout for device: " + deviceId);
            }
            
            log.debug("Lock acquired for device: {} [THREAD: {}] [OPERATION: {}]", 
                deviceId, Thread.currentThread().getName(), operationName);
            
            // 执行操作
            operation.run();
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Thread interrupted while waiting for lock for device: {}", deviceId);
            throw new RuntimeException("Thread interrupted", e);
        } finally {
            if (acquired) {
                deviceLock.unlock();
                log.debug("Lock released for device: {} [THREAD: {}] [OPERATION: {}]", 
                    deviceId, Thread.currentThread().getName(), operationName);
            }
        }
    }



    /**
     * 开始持续发送BaseCache.sendContent内容的任务
     */
    public void startContinuousSending(String deviceId, String ipAddress, int port) {
        // 如果已有任务在运行，先停止
        stopContinuousSending();

        // 保存当前设备信息
        this.activeDeviceId = deviceId;
        this.activeIpAddress = ipAddress;
        this.activePort = port;

        //log.info("Starting continuous sending to device {}:{}", ipAddress, port);

        // 设置状态为活跃
        isContinuousSendingActive.set(true);

        // 创建定时任务，定期发送最新的BaseCache.sendContent内容
        continuousSendingTask = scheduler.scheduleAtFixedRate(() -> {
            if (isContinuousSendingActive.get()) {
                // 使用锁机制保护对 BaseCache.sendContent 的访问
                safeExecuteWithLock(deviceId, () -> {
                    try {
                        // 处理计数器逻辑，实现自动归零
                        handleCounter(deviceId, ipAddress, 0x2000);

                        // 每次都获取最新的消息内容
                        byte[] latestCommand = BaseCache.sendContent.getMessage();
                        sendCommand(activeDeviceId, activeIpAddress, 0x2000, latestCommand);
                        
                        // 根据IfClear标志执行清除操作
                        if (IfClear) {
                            clearControlWords();
                            IfClear = false;
                            log.info("控制字4和5已清除为00");
                        }
                        log.debug("Continuous sending: Latest command sent to {}:{}", activeIpAddress, activePort);
                    } catch (Exception e) {
                        log.error("Error in continuous sending inner operation: {}", e.getMessage(), e);
                    }
                }, "continuous_sending", 1); // 1秒超时，因为这是高频操作
            }
        }, 0, DEFAULT_SEND_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    /**
     * 停止持续发送任务
     */
    public void stopContinuousSending() {
        if (continuousSendingTask != null && !continuousSendingTask.isCancelled()) {
            continuousSendingTask.cancel(false);
            isContinuousSendingActive.set(false);
            log.info("Stopped continuous sending to device {}:{}", activeIpAddress, activePort);
        }
    }

    /**
     * 检查是否正在持续发送
     */
    public boolean isContinuouslySending() {
        return isContinuousSendingActive.get();
    }

    @PreDestroy
    public void shutdown() {
        log.info("Shutting down DeviceControlService");
        stopContinuousSending();
        // 不再关闭scheduler，因为它是共享的配置线程池，由ThreadPoolConfig管理
        log.info("DeviceControlService shutdown completed");
    }

    // 发送控制命令的通用方法
    public void sendCommand(String deviceId, String ipAddress, int port, byte[] commandData) {
        try (DatagramSocket socket = new DatagramSocket()) {
            // 打印命令数据和目标设备信息
            StringBuilder hexString = new StringBuilder();
            for (byte b : commandData) {
                hexString.append(String.format("%02X ", b));
            }
            //log.info("Sending command to device {} at {}:{}: {}",
//                    deviceId,
//                    ipAddress,
//                    port,
//                    hexString.toString()
//            );

            // 发送UDP命令
            InetAddress targetAddress = InetAddress.getByName(ipAddress);
            log.debug("Target address resolved: {}", targetAddress);

            DatagramPacket packet = new DatagramPacket(
                    commandData,
                    commandData.length,
                    targetAddress,
                    port
            );

            socket.send(packet);
            log.debug("Command sent successfully");

//            // 更新接收消息体
//            BaseCache.receiveMessage = commandData;

            // 通过DataProcessingService更新设备状态
            UdpData mockResponse = new UdpData();
            mockResponse.setDeviceId(deviceId);
            mockResponse.setData(commandData);
            dataProcessingService.handleData(mockResponse, deviceId);

        } catch (Exception e) {
            log.error("Error sending command to device {} at {}:{}: {}",
                    deviceId,
                    ipAddress,
                    port,
                    e.getMessage()
            );
            throw new RuntimeException("Command send failed", e);
        }
    }

    private synchronized short getNextSequence() {
        return ++sequenceNumber;
    }

    // 设置目标参数：目标距离，方位角，俯仰角
    public void setTargetParameters(String deviceId, String ipAddress, int port, int distance, double azimuth, double pitch) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting target parameters for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            BaseCache.sendContent.setTargetDistance(distance);
            BaseCache.sendContent.setTargetAzimuth(azimuth);
            BaseCache.sendContent.setTargetElevation(pitch);
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 如果持续发送已经激活，不需要单独发送，任务会自动发送最新内容
            if (!isContinuouslySending()) {
                sendCommand(deviceId, ipAddress, port, BaseCache.sendContent.getMessage());
            }

            //log.info("Target parameters set: deviceId={}, distance={}, azimuth={}, pitch={}",
              //  deviceId, distance, azimuth, pitch);

            // 打印发送内容
            logSendContent("setTargetParameters");
        } catch (Exception e) {
            log.error("Failed to set target parameters for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Target parameters setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 设置修正量：标定方位修正量，标定俯仰修正量
    public void setCorrections(String deviceId, String ipAddress, int port, double azimuthCorrection, double pitchCorrection) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting corrections for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            log.info("Input values - azimuth: {}, pitch: {}", azimuthCorrection, pitchCorrection);

            // 检查 BaseCache.sendContent 是否为空
            if (BaseCache.sendContent == null) {
                log.warn("BaseCache.sendContent is null, initializing new ControlToGd");
                BaseCache.sendContent = new ControlToGd();
            }

            // 1. 设置方位修正
            double originalAzimuth = BaseCache.sendContent.getAzimuthCorrection();
            BaseCache.sendContent.setAzimuthCorrection(azimuthCorrection);
            double newAzimuth = BaseCache.sendContent.getAzimuthCorrection();
            log.info("Azimuth correction changed from {} to {}",
                originalAzimuth, newAzimuth);

            // 2. 设置俯仰修正
            double originalPitch = BaseCache.sendContent.getElevationCorrection();
            BaseCache.sendContent.setElevationCorrection(pitchCorrection);
            double newPitch = BaseCache.sendContent.getElevationCorrection();
            log.info("Pitch correction changed from {} to {}",
                originalPitch, newPitch);

            // 3. 更新消息和校验和
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 4. 获取并检查最终消息
            byte[] message = BaseCache.sendContent.getMessage();
            log.info("Final message azimuth bytes at 36-37: [{}, {}]",
                String.format("%02X", message[36]), String.format("%02X", message[37]));
            log.info("Final message pitch bytes at 38-39: [{}, {}]",
                String.format("%02X", message[38]), String.format("%02X", message[39]));

            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Corrections set: deviceId={}, azimuthCorrection={}, pitchCorrection={}",
                deviceId, azimuthCorrection, pitchCorrection);
            logSendContent("setCorrections");
        } catch (Exception e) {
            log.error("Failed to set corrections for device {}: {}", deviceId, e.getMessage(), e);
            throw new RuntimeException("Corrections setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 设置航向参数
    public void setNavigationParameters(String deviceId, String ipAddress, int port, double angle, int number) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting navigation parameters for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            log.debug("Setting navigation parameters - angle: {}, number: {}", angle, number);

            if (BaseCache.sendContent == null) {
                log.warn("BaseCache.sendContent is null, initializing new ControlToGd");
                BaseCache.sendContent = new ControlToGd();
            }

            // 设置航向角（使用 double）
            BaseCache.sendContent.setHeadingAngle(angle);
            BaseCache.sendContent.setRouteNumber(number);
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            byte[] message = BaseCache.sendContent.getMessage();
            log.debug("Final message heading angle bytes: [{}, {}]",
                String.format("%02X", message[40]), String.format("%02X", message[41]));

            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Navigation parameters set: deviceId={}, angle={}, number={}",
                deviceId, angle, number);
            logSendContent("setNavigationParameters");
        } catch (Exception e) {
            log.error("Failed to set navigation parameters for device {}: {}", deviceId, e.getMessage(), e);
            throw new RuntimeException("Navigation parameters setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }
    // 控制接口方法：伺服开机/关机
    public void controlServo(String deviceId, String ipAddress, int port, boolean isOn) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Controlling servo for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            // 获取缓存的控制字1
            byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
            int currentValue = bytesToUnsignedShort(controlWord1);

            // 修改伺服控制位（最高位）
            int newValue = isOn
                    ? (currentValue | 0x8000)  // 设置最高位为1
                    : (currentValue & 0x7fff); // 清除最高位

            // 更新控制字1
            BaseCache.sendContent.setControlWord1(intToBytes(newValue));
            // 重新计算校验和
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Servo control command updated: deviceId={}, isOn={}", deviceId, isOn);
            logSendContent("controlServo");
        } catch (Exception e) {
            log.error("Failed to control servo for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Servo control failed", e);
        } finally {
            deviceLock.unlock();
        }
    }
    // 工作类型控制：手动/自动
    public void setWorkType(String deviceId, String ipAddress, int port, boolean isAuto) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting work type for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
            int currentValue = bytesToUnsignedShort(controlWord1);

            // 修改工作类型位
            int newValue = isAuto
                ? (currentValue | 0x4000)  // 设置自动模式
                : (currentValue & 0xBFFF); // 设置手动模式

            BaseCache.sendContent.setControlWord1(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Work type set: deviceId={}, isAuto={}", deviceId, isAuto);
            logSendContent("setWorkType");
        } catch (Exception e) {
            log.error("Failed to set work type for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Work type setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 火控控制
    public void setFireControl(String deviceId, String ipAddress, int port, String fireCommand) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting fire control for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
            int currentValue = bytesToUnsignedShort(controlWord1);

            switch (fireCommand) {
                case "开火" -> currentValue |= 0x1000;
                case "停火" -> currentValue |= 0x0800;
                case "无效" -> {} // 保持清除状态
                default -> throw new IllegalStateException("Unexpected fire command: " + fireCommand);
            }

            BaseCache.sendContent.setControlWord1(intToBytes(currentValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Fire control set: deviceId={}, command={}", deviceId, fireCommand);
            logSendContent("setFireControl");
        } catch (Exception e) {
            log.error("Failed to set fire control for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Fire control setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 标定检查控制
    public void setCalibrationCheck(String deviceId, String ipAddress, int port, String command) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting calibration check for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord2 = BaseCache.sendContent.getControlWord2();
            int currentValue = bytesToUnsignedShort(controlWord2);

            switch (command) {
                case "标定有效" -> currentValue |= 0x8000;
                case "标定保存" -> currentValue |= 0x4000;
                default -> throw new IllegalStateException("Unexpected calibration command: " + command);
            }

            BaseCache.sendContent.setControlWord2(intToBytes(currentValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Calibration check set: deviceId={}, command={}", deviceId, command);
            logSendContent("setCalibrationCheck");
        } catch (Exception e) {
            log.error("Failed to set calibration check for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Calibration check setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 组合标定检查控制（同时设置有效和保存状态）
    public void setCalibrationCheckCombined(String deviceId, String ipAddress, int port,
                                          boolean isValid, boolean isSave) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting combined calibration check for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            // 这里需要保留原来的逻辑，因为它创建了新的ControlToGd对象
            ControlToGd controlToGd = new ControlToGd();
            ControlWord2 controlWord2 = new ControlWord2();

            if (isValid) {
                controlWord2.setCalibrationCheck_CalibrationValid();
            }
            if (isSave) {
                controlWord2.setCalibrationCheck_CalibrationSave();
            }

            // 更新BaseCache.sendContent而非创建新的控制对象
            BaseCache.sendContent.setControlWord2(controlWord2.getControlWordInBytes());
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Combined calibration check set: deviceId={}, isValid={}, isSave={}",
                deviceId, isValid, isSave);
            logSendContent("setCalibrationCheckCombined");
        } catch (Exception e) {
            log.error("Failed to set combined calibration for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Combined calibration setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 自检控制
    public void setSelfCheck(String deviceId, String ipAddress, int port) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting self check for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());

            ControlWord45 controlWord45 = new ControlWord45();

            controlWord45.startSelfCheck();
            byte[] controlWord4 = controlWord45.getControlWordInBytes();
            byte[] controlWord5 = controlWord45.getAnotherControlWordInBytes();

            BaseCache.sendContent.setControlWord4(controlWord4);
            BaseCache.sendContent.setControlWord5(controlWord5);
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Self check command sent: deviceId={}", deviceId);
            logSendContent("setSelfCheck");
        } catch (Exception e) {
            log.error("Failed to set self check for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Self check setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 通道控制
    public void setChannel(String deviceId, String ipAddress, int port, boolean isTV) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting channel for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord3 = BaseCache.sendContent.getControlWord3();
            int currentValue = bytesToUnsignedShort(controlWord3);

            // 设置通道 (电视0x0, 红外0x1)
            int newValue = (currentValue & 0xFFFE) | (isTV ? 0x0 : 0x1);

            BaseCache.sendContent.setControlWord3(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Channel set: deviceId={}, isTV={}", deviceId, isTV);
            logSendContent("setChannel");
        } catch (Exception e) {
            log.error("Failed to set channel for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Channel setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 目标极性控制
    public void setTargetPolarity(String deviceId, String ipAddress, int port, boolean isBlack) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting target polarity for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord3 = BaseCache.sendContent.getControlWord3();
            int currentValue = bytesToUnsignedShort(controlWord3);

            // 设置目标极性 (黑0x4, 白0x0)
            int newValue = (currentValue & 0xFFFB) | (isBlack ? 0x4 : 0x0);

            BaseCache.sendContent.setControlWord3(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Target polarity set: deviceId={}, isBlack={}", deviceId, isBlack);
            logSendContent("setTargetPolarity");
        } catch (Exception e) {
            log.error("Failed to set target polarity for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Target polarity setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 红外极性控制
    public void setIRPolarity(String deviceId, String ipAddress, int port, boolean isWhite) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting IR polarity for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            // 设置红外极性 (白热0x02/0x00, 黑热0x22/0x00)
            BaseCache.sendContent.setControlWord4(intToBytes(isWhite ? 0x02 : 0x22));
            BaseCache.sendContent.setControlWord5(intToBytes(0x00));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("IR polarity set: deviceId={}, isWhite={}", deviceId, isWhite);
            logSendContent("setIRPolarity");
        } catch (Exception e) {
            log.error("Failed to set IR polarity for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("IR polarity setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 调焦控制
    public void setFocus(String deviceId, String ipAddress, int port, String command) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting focus for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord4 = BaseCache.sendContent.getControlWord4();
            int currentValue = bytesToUnsignedShort(controlWord4);

            // 清除原有调焦位
            currentValue &= 0xFFF8; // 清除调焦相关位

            // 设置新的调焦状态
            switch (command) {
                case "增加":
                    currentValue |= 0x0001;
                    break;
                case "减小":
                    currentValue |= 0x0002;
                    break;
                case "自动":
                    currentValue |= 0x0004;
                    break;
                default:
                    throw new IllegalStateException("Unexpected focus command: " + command);
            }

            BaseCache.sendContent.setControlWord4(intToBytes(currentValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Focus control set: deviceId={}, command={}", deviceId, command);
            logSendContent("setFocus");
        } catch (Exception e) {
            log.error("Failed to set focus for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Focus control setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 亮度对比度控制
    public void setBrightnessContrast(String deviceId, String ipAddress, int port, String type, boolean isIncrease) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting brightness/contrast for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord4 = BaseCache.sendContent.getControlWord4();
            int currentValue = bytesToUnsignedShort(controlWord4);

            // 清除原有亮度/对比度位
            currentValue &= 0xFFCF; // 清除亮度对比度相关位

            // 设置新的亮度/对比度状态
            if ("亮度".equals(type)) {
                currentValue |= isIncrease ? 0x0010 : 0x0020;
            } else if ("对比度".equals(type)) {
                currentValue |= isIncrease ? 0x0040 : 0x0080;
            } else {
                throw new IllegalStateException("Unexpected adjustment type: " + type);
            }

            BaseCache.sendContent.setControlWord4(intToBytes(currentValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("{} control set: deviceId={}, isIncrease={}", type, deviceId, isIncrease);
            logSendContent("setBrightnessContrast");
        } catch (Exception e) {
            log.error("Failed to set brightness/contrast for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Brightness/contrast setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 红外电源控制
    public void setIRPower(String deviceId, String ipAddress, int port, boolean isOn) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting IR power for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            BaseCache.sendContent.setControlWord4(intToBytes(0xff));
            BaseCache.sendContent.setControlWord5(intToBytes(isOn ? 0x01 : 0x00));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("IR power control set: deviceId={}, isOn={}", deviceId, isOn);
            logSendContent("setIRPower");
        } catch (Exception e) {
            log.error("Failed to set IR power for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("IR power setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 激光电源控制
    public void setLaserPower(String deviceId, String ipAddress, int port, boolean isOn) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting laser power for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord7 = BaseCache.sendContent.getControlWord7();
            int currentValue = bytesToUnsignedShort(controlWord7);

            // 设置激光电源 (开0x1, 关0x0)
            int newValue = (currentValue & 0xFFFE) | (isOn ? 0x1 : 0x0);

            BaseCache.sendContent.setControlWord7(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Laser power control set: deviceId={}, isOn={}", deviceId, isOn);
            logSendContent("setLaserPower");
        } catch (Exception e) {
            log.error("Failed to set laser power for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Laser power setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 激光发射/停止控制
    public void launchOrStop(String deviceId, String ipAddress, int port, boolean isLaunch) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting laser launch control for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord7 = BaseCache.sendContent.getControlWord7();
            int currentValue = bytesToUnsignedShort(controlWord7);

            // 清除原有位并设置新状态 (0x10为发射，0x0为停止)
            int newValue = isLaunch
                ? (currentValue | 0x10)    // 设置发射状态
                : (currentValue & 0xFFEF);  // 设置停止状态

            BaseCache.sendContent.setControlWord7(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Laser launch control set: deviceId={}, isLaunch={}", deviceId, isLaunch);
            logSendContent("launchOrStop");
        } catch (Exception e) {
            log.error("Failed to control laser launch for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Laser launch control failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 激光能量设定
    public void setLaserEnergy(String deviceId, String ipAddress, int port, int type) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting laser energy for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            // 1Hz: 0x0, 5Hz: 0x4, 12.5Hz: 0x8
            int energyValue = switch (type) {
                case 1 -> 0x0;  // 1Hz
                case 2 -> 0x4;  // 5Hz
                case 3 -> 0x8;  // 12.5Hz
                default -> throw new IllegalArgumentException("Invalid laser energy type");
            };

            byte[] controlWord7 = BaseCache.sendContent.getControlWord7();
            int currentValue = bytesToUnsignedShort(controlWord7);
            int newValue = (currentValue & 0xFFF3) | energyValue;

            BaseCache.sendContent.setControlWord7(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Laser energy set: deviceId={}, type={}", deviceId, type);
            logSendContent("setLaserEnergy");
        } catch (Exception e) {
            log.error("Failed to set laser energy for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Laser energy setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 变焦控制
    public void setZoom(String deviceId, String ipAddress, int port, String command) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting zoom for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord4 = BaseCache.sendContent.getControlWord4();
            int currentValue = bytesToUnsignedShort(controlWord4);

            // 清除原有变焦位
            currentValue &= 0xF1FF; // 清除变焦相关位

            // 设置新的变焦状态
            switch (command) {
                case "1":
                    currentValue |= 0x0200;
                    break;
                case "2":
                    currentValue |= 0x0400;
                    break;
                case "3":
                    currentValue |= 0x0600;
                    break;
                case "4":
                    currentValue |= 0x0800;
                    break;
                case "5":
                    // 保持清除状态
                    break;
                default:
                    throw new IllegalStateException("Unexpected zoom command: " + command);
            }

            BaseCache.sendContent.setControlWord4(intToBytes(currentValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Zoom control set: deviceId={}, command={}", deviceId, command);
            logSendContent("setZoom");
        } catch (Exception e) {
            log.error("Failed to set zoom for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Zoom control setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 跟踪器工作模式控制：跟踪/待机
    public void setTrackerWorkingMode(String deviceId, String ipAddress, int port, boolean isTracking) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting tracker working mode for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord2 = BaseCache.sendContent.getControlWord2();
            int currentValue = bytesToUnsignedShort(controlWord2);

            // 修改跟踪器工作模式位
            int newValue = isTracking
                ? (currentValue | 0x2000)  // 设置跟踪模式
                : (currentValue & 0xDFFF); // 设置待机模式

            BaseCache.sendContent.setControlWord2(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Tracker working mode set: deviceId={}, isTracking={}", deviceId, isTracking);
            logSendContent("setTrackerWorkingMode");
        } catch (Exception e) {
            log.error("Failed to set tracker mode for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Tracker mode setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 归零控制
    public void setZeroPositionAndStopCarriage(String deviceId, String ipAddress, int port) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting zero position and stop carriage for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
            controlWord1 = intToBytes((bytesToUnsignedShort(controlWord1) & 0xFF0F) | 0x30);
            BaseCache.sendContent.setControlWord1(controlWord1);
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            sendCommand(deviceId, ipAddress, 0x2000, BaseCache.sendContent.getMessage());

            log.info("Zero position command sent: deviceId={}", deviceId);
            logSendContent("setZeroPosition");
        } catch (Exception e) {
            log.error("Failed to set zero position for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Zero position setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 归零并设置停托架（归零完成后自动设置为停托架状态）
    public void setZeroPosition(String deviceId, String ipAddress, int port) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting zero position for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            // 第一步：发送归零命令
            log.info("Sending zero position command: deviceId={}", deviceId);
            byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
            controlWord1 = intToBytes((bytesToUnsignedShort(controlWord1) & 0xFF0F) | 0x30);
            BaseCache.sendContent.setControlWord1(controlWord1);
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            log.info("Zero position command sent, will set stop carriage in 2 seconds: deviceId={}", deviceId);
        } catch (Exception e) {
            log.error("Failed to execute zero position command for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Zero position command failed", e);
        } finally {
            deviceLock.unlock();
        }

        // 第二步：使用异步任务在归零完成后设置停托架（在锁外执行，避免长时间占用锁）
        scheduler.schedule(() -> {
            ReentrantLock asyncDeviceLock = getDeviceLock(deviceId);
            asyncDeviceLock.lock();
            try {
                log.info("Setting stop carriage after zero position completion: deviceId={}", deviceId);
                byte[] controlWord1After = BaseCache.sendContent.getControlWord1();
                controlWord1After = intToBytes((bytesToUnsignedShort(controlWord1After) & 0xFF0F) | 0x10);
                BaseCache.sendContent.setControlWord1(controlWord1After);
                BaseCache.sendContent.setCheckSumAndRewriteContol();

                log.info("Zero position and stop carriage sequence completed: deviceId={}", deviceId);
                logSendContent("setZeroPositionAndStopCarriage");
            } catch (Exception e) {
                log.error("Failed to set stop carriage after zero position for device {}: {}", deviceId, e.getMessage());
            } finally {
                asyncDeviceLock.unlock();
            }
        }, 2, TimeUnit.SECONDS); // 等待2秒让归零操作完成
    }

    // 工作方式控制：自动/手动
    public void setWorkMode(String deviceId, String ipAddress, int port, boolean isAuto) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting work mode for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
            int currentValue = bytesToUnsignedShort(controlWord1);

            // 修改工作方式位 (自动0x0, 手动0x100)
            int newValue = isAuto
                ? (currentValue & 0xFCFF)      // 设置自动模式
                : (currentValue & 0xFCFF) | 0x100;  // 设置手动模式

            BaseCache.sendContent.setControlWord1(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

//            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Work mode set: deviceId={}, isAuto={}", deviceId, isAuto);
            logSendContent("setWorkMode");
        } catch (Exception e) {
            log.error("Failed to set work mode for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Work mode setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 跟踪控制
    public void setTrackingMode(String deviceId, String ipAddress, int port, boolean isTracking) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting tracking mode for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
            int currentValue = bytesToUnsignedShort(controlWord1);

            // 设置跟踪控制位 (跟踪0x60, 停托架0x10)
            int newValue;
            if (isTracking) {
                newValue = (currentValue & 0xFF0F) | 0x60;  // 设置跟踪
            } else {
//                // 检查当前跟踪状态

//                if (new GdToControl(BaseCache.receiveMessage).getStatusWord2().getTrackStatus() == 1) {
//                    // 如果是捕获好状态，需要设置捕获为待机
//                    byte[] controlWord3 = BaseCache.sendContent.getControlWord3();
//                    int controlWord3Value = bytesToUnsignedShort(controlWord3);
//                    BaseCache.sendContent.setControlWord3(intToBytes((controlWord3Value & 0xFFFE)));
//                }
                newValue = (currentValue & 0xFF0F) | 0x10;  // 设置停托架
            }

            BaseCache.sendContent.setControlWord1(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

//            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Tracking mode set: deviceId={}, isTracking={}", deviceId, isTracking);
            logSendContent("setTrackingMode");
        } catch (Exception e) {
            log.error("Failed to set tracking mode for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Tracking mode setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 捕获/待机控制
    public void setCaptureMode(String deviceId, String ipAddress, int port, boolean isCapture) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting capture mode for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            if (isCapture) {
                // 检查当前跟踪状态
                if (new GdToControl(BaseCache.receiveMessage).getStatusWord1().getServoStatus() == 6) {
                    // 如果当前在跟踪，需要先设置停托架
                    byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
                    int controlWord1Value = bytesToUnsignedShort(controlWord1);
                    BaseCache.sendContent.setControlWord1(intToBytes((controlWord1Value & 0xFF0F) | 0x10));
                }
            }

            // 设置捕获/待机状态 - 仅操作第1位，保留其他位（包括通道状态第0位、目标极性第2位等）
            byte[] controlWord3 = BaseCache.sendContent.getControlWord3();
            int currentValue = bytesToUnsignedShort(controlWord3);

            if (isCapture) {
                // 捕获模式：仅设置第1位为1，保留所有其他位
                currentValue = (currentValue & 0xFFFD) | 0x2;
            } else {
                // 待机模式：仅清除第1位为0，保留所有其他位
                currentValue = currentValue & 0xFFFD;
            }

            BaseCache.sendContent.setControlWord3(intToBytes(currentValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);

            log.info("Capture mode set: deviceId={}, isCapture={} ", deviceId, isCapture);
            logSendContent("setCaptureMode");
        } catch (Exception e) {
            log.error("Failed to set capture mode for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Capture mode setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }
    //光电设备初始化（找北）
    public void initNorth(String deviceId, String ipAddress, int port, int azimuthdeflection){
        log.debug("Initializing north for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
        
        try {
            // 先执行归零操作（已有锁保护）
            setZeroPosition(deviceId, ipAddress, port);
            
            // 设备已归零，调整方向角（需要锁保护）
            ReentrantLock deviceLock = getDeviceLock(deviceId);
            deviceLock.lock();
            try {
                log.info("Setting north direction with deflection angle: {}", azimuthdeflection);
                BaseCache.sendContent.setJoystickAzimuth(azimuthdeflection);
                // 更新校验和和控制字
                BaseCache.sendContent.setCheckSumAndRewriteContol();

                // 确保持续发送任务正在运行
//                ensureContinuousSending(deviceId, ipAddress, 0x2000);

                log.info("North initialization completed for device: {}, azimuthdeflection: {}", deviceId, azimuthdeflection);
            } finally {
                deviceLock.unlock();
            }
        } catch (Exception e) {
            log.error("Failed to initialize north for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("North initialization failed", e);
        }
    }
    // 雷达引导控制
    public void setRadarGuidanceMode(String deviceId, String ipAddress, int port,
                              int targetDistance, double targetAzimuth, double targetElevation) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting radar guidance mode for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            // 检查工作方式是否为自动
//            if (new GdToControl(BaseCache.receiveMessage).getStatusWord1().getWorkWay() == 1) {
//                throw new IllegalStateException("工作方式需要设置为自动");
//            }

            if (BaseCache.udpServerType == 1) {
                handleTypeOne(targetDistance, targetAzimuth, targetElevation);

//                // 确保持续发送任务正在运行
//                sendCommand(deviceId, ipAddress, 0x2000, BaseCache.sendContent.getMessage());
            } else {
                handleTypeTwo(targetDistance, targetAzimuth, targetElevation);

                // 特殊情况：类型2使用不同的发送内容对象 (sendContent2)
                // 这种情况下仍然需要直接发送命令
//                sendCommand(deviceId, ipAddress, 0x2000, BaseCache.sendContent2.getMessage());
            }

            log.info("Guidance mode set: deviceId={}, distance={}, azimuth={}, elevation={}",
                deviceId, targetDistance, targetAzimuth, targetElevation);
            logSendContent("setGuidanceMode");
        } catch (Exception e) {
            log.error("Failed to set guidance mode for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Guidance mode setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }
    //融合引导
    public void setMixGuidanceMode(String deviceId, String ipAddress, int port,
                                     int targetDistance, double targetAzimuth, double targetElevation) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Setting mix guidance mode for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());

            if (BaseCache.udpServerType == 1) {
                handleTypeOne(targetDistance, targetAzimuth, targetElevation);

//                // 发送一次引导指令
//                sendCommand(deviceId, ipAddress, 0x2000, BaseCache.sendContent.getMessage());
            } else {
                handleTypeTwo(targetDistance, targetAzimuth, targetElevation);

                // 特殊情况：类型2使用不同的发送内容对象 (sendContent2)
                // 这种情况下仍然需要直接发送命令
//                sendCommand(deviceId, ipAddress, 0x2000, BaseCache.sendContent2.getMessage());
            }

            log.info("Mix guidance mode set: deviceId={}, distance={}, azimuth={}, elevation={}",
                    deviceId, targetDistance, targetAzimuth, targetElevation);
            logSendContent("setMixGuidanceMode");
        } catch (Exception e) {
            log.error("Failed to set mix guidance mode for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Mix guidance mode setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }
    private void handleTypeOne(int targetDistance, double targetAzimuth, double targetElevation) {
        byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
        byte[] controlWord3 = BaseCache.sendContent.getControlWord3();

        controlWord1 = intToBytes((bytesToUnsignedShort(controlWord1) & 0xFF0F) | 0x50);
//        BaseCache.sendContent.setControlWord1(controlWord1);
        // 设置目标参数
        BaseCache.sendContent.setTargetDistance(targetDistance);
        BaseCache.sendContent.setTargetAzimuth(targetAzimuth);
        BaseCache.sendContent.setTargetElevation(targetElevation);


        // 根据距离设置视场
//       setFieldOfViewByDistance(targetDistance);
//
        // 检查目标是否丢失
        boolean isTargetLost = checkTargetLost(targetAzimuth, targetElevation);

        // 处理跟踪状态
//        if (new GdToControl(BaseCache.receiveMessage).getStatusWord1().getWorkWay() == 1) {
//            handleTrackingState(controlWord1,controlWord3, isTargetLost);
//        }else if(new GdToControl(BaseCache.receiveMessage).getStatusWord1().getWorkWay() == 0){
//            handleTrackingState1(controlWord1,controlWord3, isTargetLost);
//        }


        handleTrackingState(controlWord1,controlWord3, isTargetLost);
        BaseCache.sendContent.setCheckSumAndRewriteContol();
    }

    private void handleTypeTwo(int targetDistance, double targetAzimuth, double targetElevation) {
        // 设置控制字1
        int controlWord1=0x0002;
//        switch (guidanceType) {
//            case 1: controlWord1 = 0x0002; break; // 雷达
//            case 2: controlWord1 = 0x0001; break; // 电侦
//            default: controlWord1 = 0x0002; break; // 默认雷达
//        }

        BaseCache.sendContent2.setControlWord1(intToBytes(controlWord1));
        BaseCache.sendContent2.setTargetDistance(targetDistance);
        BaseCache.sendContent2.setTargetAzimuth(targetAzimuth);
        BaseCache.sendContent2.setTargetElevation(targetElevation);
        BaseCache.sendContent2.setCheckSumAndRewriteContol();
    }

    private void setFieldOfViewByDistance(int targetDistance) {
        if (targetDistance > 500) {
            BaseCache.sendContent.setControlWord4(intToBytes(0x32));
            BaseCache.sendContent.setControlWord5(intToBytes(0x00));
//            BaseCache.sendContent.setControlWord6(intToBytes(0x2c));
        } else if (targetDistance > 300) {
            BaseCache.sendContent.setControlWord4(intToBytes(0x35));
            BaseCache.sendContent.setControlWord5(intToBytes(0x00));
//            BaseCache.sendContent.setControlWord6(intToBytes(0x2c));
        } else if (targetDistance > 200) {
            BaseCache.sendContent.setControlWord4(intToBytes(0x34));
            BaseCache.sendContent.setControlWord5(intToBytes(0x00));
//            BaseCache.sendContent.setControlWord6(intToBytes(0x2b));
        } else {
            BaseCache.sendContent.setControlWord4(intToBytes(0x30));
            BaseCache.sendContent.setControlWord5(intToBytes(0x00));
//            BaseCache.sendContent.setControlWord6(intToBytes(0x2b));
        }
    }

    private boolean checkTargetLost(double targetAzimuth, double targetElevation) {
        byte[] controlWord45 = Arrays.copyOfRange(BaseCache.receiveMessage, 30, 32);
        double photoElectronicAzimuth = bytesTo180Angle(controlWord45);
        byte[] controlWord67 = Arrays.copyOfRange(BaseCache.receiveMessage, 32, 34);
        double photoElectronicElevation = bytesTo180Angle(controlWord67);

        return Math.abs(targetAzimuth - photoElectronicAzimuth) > 1 ||
               Math.abs(targetElevation - photoElectronicElevation) > 1;
    }
    //自动
    private void handleTrackingState(byte[] controlWord1,byte[] controlWord3, boolean isTargetLost) {
        int currentValue = bytesToUnsignedShort(controlWord1);
        int currentValue2 = bytesToUnsignedShort(controlWord3);
//        if (System.currentTimeMillis() - t1 > 200) {
//            log.info("切换到跟踪，t1清零");
//            currentValue = (currentValue & 0xFF0F) | 0x60;
//            BaseCache.sendContent.setControlWord1(intToBytes(currentValue));
//            t1 = 0;
//        }

//        if ((currentValue & 0x00F0) != 0x60 || isTargetLost) {
          if ((currentValue & 0x00F0) != 0x60) {
            log.info("发送目指指令");
            currentValue = (currentValue & 0xFF0F) | 0x50;
            currentValue2 = (currentValue2 & 0xFFFD) | 0x00;
            BaseCache.sendContent.setControlWord3(intToBytes(currentValue2));
            BaseCache.sendContent.setControlWord1(intToBytes(currentValue));
            if (t1 == 0) {
                t1 = System.currentTimeMillis();
            }
        }
    }
    //手动
    private void handleTrackingState1(byte[] controlWord1,byte[] controlWord3, boolean isTargetLost) {
        int currentValue = bytesToUnsignedShort(controlWord1);
        int currentValue2 = bytesToUnsignedShort(controlWord3);
        if (System.currentTimeMillis() - t1 > 200) {
            log.info("切换到跟踪，t1清零");
            currentValue = (currentValue & 0xFF0F) | 0x60;
            BaseCache.sendContent.setControlWord1(intToBytes(currentValue));
            t1 = 0;
        }

        if ((currentValue & 0x00F0) != 0x60 || isTargetLost) {
//        if ((currentValue & 0x00F0) != 0x60) {
            log.info("发送目指指令");
            currentValue = (currentValue & 0xFF0F) | 0x50;
            currentValue2 = (currentValue2 & 0xFFFD) | 0x00;
            BaseCache.sendContent.setControlWord3(intToBytes(currentValue2));
            BaseCache.sendContent.setControlWord1(intToBytes(currentValue));
            if (t1 == 0) {
                t1 = System.currentTimeMillis();
            }
        }
    }

    private static long t1 = 0;

    // 取消雷达/电侦引导控制
    public void cancelGuidanceMode(String deviceId, String ipAddress, int port) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Canceling guidance mode for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            if (BaseCache.udpServerType == 1) {
                t1 = 0;
                log.info("取消导引");
                // 停托架0x10
                byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
                controlWord1 = intToBytes((bytesToUnsignedShort(controlWord1) & 0xFF0F) | 0x10);
                BaseCache.sendContent.setControlWord1(controlWord1);
                //取消捕获0x00
                byte[] controlWord3 = BaseCache.sendContent.getControlWord3();
                controlWord3 = intToBytes((bytesToUnsignedShort(controlWord3) & 0xFFFD) | 0x00);
                BaseCache.sendContent.setControlWord3(controlWord3);
                BaseCache.sendContent.setControlWord1(controlWord1);
                BaseCache.sendContent.setTargetDistance(0);
                BaseCache.sendContent.setTargetAzimuth(0);
                BaseCache.sendContent.setTargetElevation(0);
                BaseCache.sendContent.setControlWord4(intToBytes(0x00));
                BaseCache.sendContent.setControlWord5(intToBytes(0x00));
                BaseCache.sendContent.setControlWord6(intToBytes(0x00));
                BaseCache.sendContent.setCheckSumAndRewriteContol();

                // 确保持续发送任务正在运行
//                ensureContinuousSending(deviceId, ipAddress, 0x2000);
            } else {
                // 类型2处理
                BaseCache.sendContent2.setControlWord1(intToBytes(0));
                BaseCache.sendContent2.setTargetDistance(0);
                BaseCache.sendContent2.setTargetAzimuth(0);
                BaseCache.sendContent2.setTargetElevation(0);
                BaseCache.sendContent2.setCheckSumAndRewriteContol();

                // 类型2使用sendContent2，需要直接发送
//                ensureContinuousSending(deviceId, ipAddress, 0x2000);
            }

            log.info("Guidance mode cancelled: deviceId={}", deviceId);
            logSendContent("cancelGuidanceMode");
        } catch (Exception e) {
            log.error("Failed to cancel guidance mode for device {}: {}", deviceId, e.getMessage());
            throw new RuntimeException("Guidance mode cancellation failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    // 修改操纵控制方法，支持持续发送
    /**
     * 操纵控制方法
     *
     * @param deviceId 设备ID
     * @param ipAddress 设备IP地址
     * @param port 设备端口
     * @param type 操作类型：1方位量左、2方位量右、3俯仰量上、4俯仰量下、5/6/7视场切换、8跟踪模式切换、9捕获待机切换
     * @param pressType 按压类型：1短按、2长按
     */
    public void manipulate(String deviceId, String ipAddress, int port, int type, int pressType) {
        // type 1方位量左 2方位量右 3俯仰量上 4俯仰量下
        // type 5视场变小 6停止 7视场放大
        // type 8跟踪模式切换（在跟踪0x60和停托架0x10之间切换）
        // type 9捕获待机切换（在捕获和待机模式之间切换）
        // pressType 按压类型 1短按 2长按
        // 设置一个全局计数器和类型，对于短按初始值4，每次发包后减1，减到0的时候将操作量改为0，对于长按则设置为3000（假定20ms发送一次，最多发一分钟）

        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Manipulating device: {}, type: {}, pressType: {} [THREAD: {}]", 
                deviceId, type, pressType, Thread.currentThread().getName());

            // 设置操纵类型和计数器
            if (pressType == 1) { // 短按
                setCounter(5, type <= 2 ? 1 : 2); // 使用10作为计数器初始值来保证足够的动作时间
            } else if (pressType == 2) { // 长按
                setCounter(50, type <= 2 ? 1 : 2); // 长按设置较大的计数器值
            } else {
                throw new IllegalArgumentException("Invalid press type: " + pressType);
            }
            boolean Tracking = false;

            // 根据类型设置操纵量
            switch (type) {
                case 1: // 方位量左
                    BaseCache.sendContent.setJoystickAzimuth(-500);
                    log.info("设置方位操纵量为-200（左）");
                    break;
                case 2: // 方位量右
                    BaseCache.sendContent.setJoystickAzimuth(500);
                    log.info("设置方位操纵量为200（右）");
                    break;
                case 3: // 俯仰量上
                    BaseCache.sendContent.setJoystickElevation(500);
                    log.info("设置俯仰操纵量为200（上）");
                    break;
                case 4: // 俯仰量下
                    BaseCache.sendContent.setJoystickElevation(-500);
                    log.info("设置俯仰操纵量为-200（下）");
                    break;
                case 5:
                    byte[] controlWord3_case5 = BaseCache.sendContent.getControlWord3();
                    int cw3Value_case5 = bytesToUnsignedShort(controlWord3_case5);
                    // 只检查第0位
                    if((cw3Value_case5 & 0x01) == 0) {
                        // 第0位为0，改控制字6
                        BaseCache.sendContent.setControlWord6(intToBytes(0x01));
                    } else if((cw3Value_case5 & 0x01) == 1){
                        // 第0位为1，改控制字4,5
                        BaseCache.sendContent.setControlWord4(intToBytes(0x42));
                        BaseCache.sendContent.setControlWord5(intToBytes(0x00));
                        IfClear = true; // 设置清除标志
                    }
                    break;
                case 6:
                    byte[] controlWord3_case6 = BaseCache.sendContent.getControlWord3();
                    int cw3Value_case6 = bytesToUnsignedShort(controlWord3_case6);
                    // 只检查第0位
                    if((cw3Value_case6 & 0x01) == 0) {
                        // 第0位为0，改控制字6
                        BaseCache.sendContent.setControlWord6(intToBytes(0x00));
                    } else if((cw3Value_case6 & 0x01) == 1){
                        // 第0位为1，改控制字4,5
                        BaseCache.sendContent.setControlWord4(intToBytes(0x49));
                        BaseCache.sendContent.setControlWord5(intToBytes(0x00));
                    }
                    break;
                case 7:
                    byte[] controlWord3_case7 = BaseCache.sendContent.getControlWord3();
                    int cw3Value_case7 = bytesToUnsignedShort(controlWord3_case7);
                    // 只检查第0位
                    if((cw3Value_case7 & 0x01) == 0) {
                        // 第0位为0，改控制字6
                        BaseCache.sendContent.setControlWord6(intToBytes(0x02));
                    } else if((cw3Value_case7 & 0x01) == 1){
                        // 第0位为1，改控制字4,5
                        BaseCache.sendContent.setControlWord4(intToBytes(0x40));
                        BaseCache.sendContent.setControlWord5(intToBytes(0x00));
                        IfClear = true; // 设置清除标志
                    }
                    break;
                case 8: // 跟踪模式切换
                    // 切换跟踪状态
                    isTracking = !isTracking;
                    
                    // 获取当前控制字1的值
                    byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
                    int cw1Value = bytesToUnsignedShort(controlWord1);
                    
                    if (isTracking) {
                        // 进入跟踪模式，设置控制字1为跟踪
                        BaseCache.sendContent.setControlWord1(intToBytes((cw1Value & 0xFF0F) | 0x60));
                        log.info("切换到跟踪模式（控制字1=0x60）");
                    } else {
                        // 退出跟踪模式，设置为停托架
                        BaseCache.sendContent.setControlWord1(intToBytes((cw1Value & 0xFF0F) | 0x10));
                        log.info("切换到停托架模式（控制字1=0x10）");
                    }
                    break;
                case 9: // 捕获与待机模式切换
                    // 切换捕获状态
                    isCapture = !isCapture;
                    
                    // 获取当前控制字3的值
                    byte[] controlWord3_case9 = BaseCache.sendContent.getControlWord3();
                    int cw3Value_case9 = bytesToUnsignedShort(controlWord3_case9);

                    if (isCapture) {
                        // 进入捕获模式，设置控制字3的捕获位
                        int newCw3Value = (cw3Value_case9 & 0xFFFD) | 0x2;
                        BaseCache.sendContent.setControlWord3(intToBytes(newCw3Value));
                        log.info("切换到捕获模式 - 控制字3: 0x{:04X} -> 0x{:04X}", cw3Value_case9, newCw3Value);
                    } else {
                        // 进入待机模式：清除捕获位
                        int newCw3Value = cw3Value_case9 & 0xFFFD;
                        BaseCache.sendContent.setControlWord3(intToBytes(newCw3Value));
                        log.info("切换到待机模式 - 控制字3: 0x{:04X} -> 0x{:04X}", cw3Value_case9, newCw3Value);
                    }
                    break;
                default:
                    throw new IllegalArgumentException("Invalid manipulation type: " + type);
            }

            // 更新校验和和控制字
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 根据IfClear标志执行清除操作
            // if (IfClear) {
            //     clearControlWords();
            //     log.info("控制字4和5已清除为00");
            // }

            // 确保持续发送任务正在运行
//            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            log.info("操纵设置成功: 设备ID={}, 类型={}, 按压类型={}, 计数器={}",
                deviceId, type, pressType, getCounter());
            logSendContent("manipulate");
        } catch (Exception e) {
            log.error("操纵设置失败: 设备ID={}, 错误: {}", deviceId, e.getMessage());
            throw new RuntimeException("Manipulation setting failed", e);
        } finally {
            deviceLock.unlock();
        }
    }

    /**
     * 清除控制字4和5的值为00
     * 当IfClear为true时调用此方法
     * 注意：此方法必须在设备锁保护下调用
     */
    private void clearControlWords() {
        try {
            // 此方法访问 BaseCache.sendContent，调用方必须确保已获得设备锁
            BaseCache.sendContent.setControlWord4(intToBytes(0x00));
            BaseCache.sendContent.setControlWord5(intToBytes(0x00));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            log.info("控制字4和5已成功清除为00");
        } catch (Exception e) {
            log.error("清除控制字4和5失败: {}", e.getMessage());
        }
    }

    // 停止操纵
    public void stopManipulate(String deviceId) {
        ReentrantLock deviceLock = getDeviceLock(deviceId);
        deviceLock.lock();
        try {
            log.debug("Stopping manipulation for device: {} [THREAD: {}]", deviceId, Thread.currentThread().getName());
            
            // 重置操纵量
            switch (getCounterType()) {
                case 1:  // 方位操纵
                    BaseCache.sendContent.setJoystickAzimuth(0);
                    break;
                case 2:  // 俯仰操纵
                    BaseCache.sendContent.setJoystickElevation(0);
                    break;
            }

            setCounter(0, 0);

            // 不停止持续发送任务，只更新内容
            log.info("Stopped manipulation for device: {}", deviceId);
        } catch (Exception e) {
            log.error("Failed to stop manipulation for device {}: {}", deviceId, e.getMessage());
        } finally {
            deviceLock.unlock();
        }
    }

    private void logSendContent(String methodName) {
        if (BaseCache.sendContent != null && BaseCache.sendContent.getMessage() != null) {
            StringBuilder hexString = new StringBuilder();
            byte[] message = BaseCache.sendContent.getMessage();

            // 打印完整报文
            log.info("Method [{}] Complete Message:", methodName);
            log.info("Message Length: {} bytes", message.length);
            log.info("Raw Hex: {}", bytesToHexString(message));

            // 打印所有控制字
            log.info("Control Words Details:");
            log.info("CW1 (控制字1): {}", bytesToHexString(BaseCache.sendContent.getControlWord1()));
            log.info("CW2 (控制字2): {}", bytesToHexString(BaseCache.sendContent.getControlWord2()));
            log.info("CW3 (控制字3): {}", bytesToHexString(BaseCache.sendContent.getControlWord3()));
            log.info("CW4 (控制字4): {}", bytesToHexString(BaseCache.sendContent.getControlWord4()));
            log.info("CW5 (控制字5): {}", bytesToHexString(BaseCache.sendContent.getControlWord5()));
            log.info("CW6 (控制字6): {}", bytesToHexString(BaseCache.sendContent.getControlWord6()));
            log.info("CW7 (控制字7): {}", bytesToHexString(BaseCache.sendContent.getControlWord7()));

            // 打印校验和
            log.info("Checksum: {}", String.format("%02X", message[message.length - 1]));
        }
    }

    private String bytesToHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }

    // 通用方法：确保持续发送开启
    public void ensureContinuousSending(String deviceId, String ipAddress, int port) {
        if (!isContinuouslySending()) {
            startContinuousSending(deviceId, ipAddress, port);
        }
    }

    /**
     * 处理计数器逻辑，从UdpReceiver移植而来
     * 用于控制操纵杆方位量和俯仰量的自动归零
     */
    public void handleCounter(String deviceId, String ipAddress, int port) {
        // 如果计数器有值则减1，减到1的时候需要判断类型，将操纵设置为0
        if (counter > 1) {
            log.info("计数器减1---------------------------------------");
            counter--;
        } else if (counter == 1) {
            counter = 0;
            if (counterType == 1) {
                BaseCache.sendContent.setJoystickAzimuth(0);
                BaseCache.sendContent.setCheckSumAndRewriteContol(); // 重写对象的byte[]
                ensureContinuousSending(deviceId, ipAddress, 0x2000);
                log.info("方位操纵重置为0");
            } else if (counterType == 2) {
                BaseCache.sendContent.setJoystickElevation(0);
                BaseCache.sendContent.setCheckSumAndRewriteContol(); // 重写对象的byte[]
                ensureContinuousSending(deviceId, ipAddress, 0x2000);
                log.info("俯仰操纵重置为0");
            }
            counterType = 0;
        }
    }

    /**
     * 获取当前计数器值
     */
    public int getCounter() {
        return counter;
    }

    /**
     * 获取当前计数器类型
     */
    public int getCounterType() {
        return counterType;
    }

    /**
     * 设置计数器值和类型
     */
    public void setCounter(int value, int type) {
        counter = value;
        counterType = type;
        log.info("Counter set to {} with type {}", value, type);
    }

    /**
     * 获取当前跟踪状态
     * @return true表示跟踪模式，false表示停托架模式
     */
    public boolean isTrackingMode() {
        return isTracking;
    }

    /**
     * 直接设置跟踪状态（用于外部控制）
     * @param tracking 跟踪状态
     */
    public void setTrackingMode(boolean tracking) {
        this.isTracking = tracking;
        log.info("Tracking mode set to: {}", tracking);
    }

    /**
     * 获取当前捕获状态
     * @return true表示捕获模式，false表示待机模式
     */
    public boolean isCaptureMode() {
        return isCapture;
    }

    /**
     * 直接设置捕获状态（用于外部控制）
     * @param capture 捕获状态
     */
    public void setCaptureMode(boolean capture) {
        this.isCapture = capture;
        log.info("Capture mode set to: {}", capture);
    }
    
    /**
     * 获取设备锁状态信息，用于调试和监控
     * @param deviceId 设备ID
     * @return 锁状态信息
     */
    public String getDeviceLockStatus(String deviceId) {
        ReentrantLock lock = deviceLocks.get(deviceId);
        if (lock == null) {
            return String.format("Device %s: No lock created", deviceId);
        }
        
        return String.format("Device %s: Lock exists, Locked: %s, Queue length: %d, Hold count: %d", 
            deviceId, 
            lock.isLocked(), 
            lock.getQueueLength(),
            lock.getHoldCount());
    }
    
    /**
     * 获取所有设备的锁状态
     */
    public void logAllDeviceLockStatus() {
        log.info("=== Device Lock Status Report ===");
        deviceLocks.forEach((deviceId, lock) -> {
            log.info(getDeviceLockStatus(deviceId));
        });
        log.info("Total device locks: {}", deviceLocks.size());
    }
}

