package org.datacenter.parsedata.device.photoelectric.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.datacenter.parsedata.udp.UdpData;
import org.datacenter.parsedata.config.BaseCache;
import org.datacenter.parsedata.device.photoelectric.message.ControlToGd;
import org.datacenter.parsedata.device.photoelectric.message.GdToControl;
import org.datacenter.parsedata.device.photoelectric.controlword.*;
import static org.datacenter.parsedata.util.PhotoElectronicByteUtil.*;
import java.net.DatagramSocket;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import jakarta.annotation.PreDestroy;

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
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
    private ScheduledFuture<?> continuousSendingTask;
    private final AtomicBoolean isContinuousSendingActive = new AtomicBoolean(false);
    private String activeDeviceId;
    private String activeIpAddress;
    private int activePort;
    private static final int DEFAULT_SEND_INTERVAL_MS = 20; // 默认每20ms发送一次
    
    // 添加计数器变量（原本在UdpReceiver中）
    private static int counter = 0;
    private static int counterType = 0;  // 1: 方位操纵, 2: 俯仰操纵
    
    public DeviceControlService(DataProcessingService dataProcessingService) {
        this.dataProcessingService = dataProcessingService;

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
                try {
                    // 处理计数器逻辑，实现自动归零
                    handleCounter(deviceId,ipAddress,0x2000);
                    
                    
                    
                    // 每次都获取最新的消息内容
                    byte[] latestCommand = BaseCache.sendContent.getMessage();
                    sendCommand(activeDeviceId, activeIpAddress, 0x2000, latestCommand);
                    log.debug("Continuous sending: Latest command sent to {}:{}", activeIpAddress, activePort);
                } catch (Exception e) {
                    log.error("Error in continuous sending: {}", e.getMessage(), e);
                }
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
        scheduler.shutdownNow();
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
        try {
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
            log.error("Failed to set target parameters: {}", e.getMessage());
            throw new RuntimeException("Target parameters setting failed", e);
        }
    }

    // 设置修正量：标定方位修正量，标定俯仰修正量
    public void setCorrections(String deviceId, String ipAddress, int port, double azimuthCorrection, double pitchCorrection) {
        try {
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
            log.error("Failed to set corrections: {}", e.getMessage(), e);
            throw new RuntimeException("Corrections setting failed", e);
        }
    }
    
    // 设置航向参数
    public void setNavigationParameters(String deviceId, String ipAddress, int port, double angle, int number) {
        try {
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
            log.error("Failed to set navigation parameters: {}", e.getMessage(), e);
            throw new RuntimeException("Navigation parameters setting failed", e);
        }
    }
    // 控制接口方法：伺服开机/关机
    public void controlServo(String deviceId, String ipAddress, int port, boolean isOn) {
        try {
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
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Servo control command updated: deviceId={}, isOn={}", deviceId, isOn);
            logSendContent("controlServo");
        } catch (Exception e) {
            log.error("Failed to control servo: {}", e.getMessage());
            throw new RuntimeException("Servo control failed", e);
        }
    }
    // 工作类型控制：手动/自动
    public void setWorkType(String deviceId, String ipAddress, int port, boolean isAuto) {
        try {
            byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
            int currentValue = bytesToUnsignedShort(controlWord1);
            
            // 修改工作类型位
            int newValue = isAuto 
                ? (currentValue | 0x4000)  // 设置自动模式
                : (currentValue & 0xBFFF); // 设置手动模式
            
            BaseCache.sendContent.setControlWord1(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Work type set: deviceId={}, isAuto={}", deviceId, isAuto);
            logSendContent("setWorkType");
        } catch (Exception e) {
            log.error("Failed to set work type: {}", e.getMessage());
            throw new RuntimeException("Work type setting failed", e);
        }
    }

    // 火控控制
    public void setFireControl(String deviceId, String ipAddress, int port, String fireCommand) {
        try {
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
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Fire control set: deviceId={}, command={}", deviceId, fireCommand);
            logSendContent("setFireControl");
        } catch (Exception e) {
            log.error("Failed to set fire control: {}", e.getMessage());
            throw new RuntimeException("Fire control setting failed", e);
        }
    }

    // 标定检查控制
    public void setCalibrationCheck(String deviceId, String ipAddress, int port, String command) {
        try {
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
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Calibration check set: deviceId={}, command={}", deviceId, command);
            logSendContent("setCalibrationCheck");
        } catch (Exception e) {
            log.error("Failed to set calibration check: {}", e.getMessage());
            throw new RuntimeException("Calibration check setting failed", e);
        }
    }

    // 组合标定检查控制（同时设置有效和保存状态）
    public void setCalibrationCheckCombined(String deviceId, String ipAddress, int port, 
                                          boolean isValid, boolean isSave) {
        try {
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
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Combined calibration check set: deviceId={}, isValid={}, isSave={}", 
                deviceId, isValid, isSave);
            logSendContent("setCalibrationCheckCombined");
        } catch (Exception e) {
            log.error("Failed to set combined calibration: {}", e.getMessage());
            throw new RuntimeException("Combined calibration setting failed", e);
        }
    }

    // 自检控制
    public void setSelfCheck(String deviceId, String ipAddress, int port) {
        try {
            
            ControlWord45 controlWord45 = new ControlWord45();
            
            controlWord45.startSelfCheck();
            byte[] controlWord4 = controlWord45.getControlWordInBytes();
            byte[] controlWord5 = controlWord45.getAnotherControlWordInBytes();
            
            BaseCache.sendContent.setControlWord4(controlWord4);
            BaseCache.sendContent.setControlWord5(controlWord5);
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Self check command sent: deviceId={}", deviceId);
            logSendContent("setSelfCheck");
        } catch (Exception e) {
            log.error("Failed to set self check: {}", e.getMessage());
            throw new RuntimeException("Self check setting failed", e);
        }
    }

    // 通道控制
    public void setChannel(String deviceId, String ipAddress, int port, boolean isTV) {
        try {
            byte[] controlWord3 = BaseCache.sendContent.getControlWord3();
            int currentValue = bytesToUnsignedShort(controlWord3);
            
            // 设置通道 (电视0x0, 红外0x1)
            int newValue = (currentValue & 0xFFFE) | (isTV ? 0x0 : 0x1);
            
            BaseCache.sendContent.setControlWord3(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Channel set: deviceId={}, isTV={}", deviceId, isTV);
            logSendContent("setChannel");
        } catch (Exception e) {
            log.error("Failed to set channel: {}", e.getMessage());
            throw new RuntimeException("Channel setting failed", e);
        }
    }

    // 目标极性控制
    public void setTargetPolarity(String deviceId, String ipAddress, int port, boolean isBlack) {
        try {
            byte[] controlWord3 = BaseCache.sendContent.getControlWord3();
            int currentValue = bytesToUnsignedShort(controlWord3);
            
            // 设置目标极性 (黑0x4, 白0x0)
            int newValue = (currentValue & 0xFFFB) | (isBlack ? 0x4 : 0x0);
            
            BaseCache.sendContent.setControlWord3(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Target polarity set: deviceId={}, isBlack={}", deviceId, isBlack);
            logSendContent("setTargetPolarity");
        } catch (Exception e) {
            log.error("Failed to set target polarity: {}", e.getMessage());
            throw new RuntimeException("Target polarity setting failed", e);
        }
    }

    // 红外极性控制
    public void setIRPolarity(String deviceId, String ipAddress, int port, boolean isWhite) {
        try {
            // 设置红外极性 (白热0x02/0x00, 黑热0x22/0x00)
            BaseCache.sendContent.setControlWord4(intToBytes(isWhite ? 0x02 : 0x22));
            BaseCache.sendContent.setControlWord5(intToBytes(0x00));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("IR polarity set: deviceId={}, isWhite={}", deviceId, isWhite);
            logSendContent("setIRPolarity");
        } catch (Exception e) {
            log.error("Failed to set IR polarity: {}", e.getMessage());
            throw new RuntimeException("IR polarity setting failed", e);
        }
    }

    // 调焦控制
    public void setFocus(String deviceId, String ipAddress, int port, String command) {
        try {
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
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Focus control set: deviceId={}, command={}", deviceId, command);
            logSendContent("setFocus");
        } catch (Exception e) {
            log.error("Failed to set focus: {}", e.getMessage());
            throw new RuntimeException("Focus control setting failed", e);
        }
    }

    // 亮度对比度控制
    public void setBrightnessContrast(String deviceId, String ipAddress, int port, String type, boolean isIncrease) {
        try {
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
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("{} control set: deviceId={}, isIncrease={}", type, deviceId, isIncrease);
            logSendContent("setBrightnessContrast");
        } catch (Exception e) {
            log.error("Failed to set brightness/contrast: {}", e.getMessage());
            throw new RuntimeException("Brightness/contrast setting failed", e);
        }
    }

    // 红外电源控制
    public void setIRPower(String deviceId, String ipAddress, int port, boolean isOn) {
        try {
            BaseCache.sendContent.setControlWord4(intToBytes(0xff));
            BaseCache.sendContent.setControlWord5(intToBytes(isOn ? 0x01 : 0x00));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("IR power control set: deviceId={}, isOn={}", deviceId, isOn);
            logSendContent("setIRPower");
        } catch (Exception e) {
            log.error("Failed to set IR power: {}", e.getMessage());
            throw new RuntimeException("IR power setting failed", e);
        }
    }

    // 激光电源控制
    public void setLaserPower(String deviceId, String ipAddress, int port, boolean isOn) {
        try {
            byte[] controlWord7 = BaseCache.sendContent.getControlWord7();
            int currentValue = bytesToUnsignedShort(controlWord7);
            
            // 设置激光电源 (开0x1, 关0x0)
            int newValue = (currentValue & 0xFFFE) | (isOn ? 0x1 : 0x0);
            
            BaseCache.sendContent.setControlWord7(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Laser power control set: deviceId={}, isOn={}", deviceId, isOn);
            logSendContent("setLaserPower");
        } catch (Exception e) {
            log.error("Failed to set laser power: {}", e.getMessage());
            throw new RuntimeException("Laser power setting failed", e);
        }
    }

    // 激光发射/停止控制
    public void launchOrStop(String deviceId, String ipAddress, int port, boolean isLaunch) {
        try {
            byte[] controlWord7 = BaseCache.sendContent.getControlWord7();
            int currentValue = bytesToUnsignedShort(controlWord7);
            
            // 清除原有位并设置新状态 (0x10为发射，0x0为停止)
            int newValue = isLaunch 
                ? (currentValue | 0x10)    // 设置发射状态
                : (currentValue & 0xFFEF);  // 设置停止状态
            
            BaseCache.sendContent.setControlWord7(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Laser launch control set: deviceId={}, isLaunch={}", deviceId, isLaunch);
            logSendContent("launchOrStop");
        } catch (Exception e) {
            log.error("Failed to control laser launch: {}", e.getMessage());
            throw new RuntimeException("Laser launch control failed", e);
        }
    }

    // 激光能量设定
    public void setLaserEnergy(String deviceId, String ipAddress, int port, int type) {
        try {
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
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Laser energy set: deviceId={}, type={}", deviceId, type);
            logSendContent("setLaserEnergy");
        } catch (Exception e) {
            log.error("Failed to set laser energy: {}", e.getMessage());
            throw new RuntimeException("Laser energy setting failed", e);
        }
    }

    // 变焦控制
    public void setZoom(String deviceId, String ipAddress, int port, String command) {
        try {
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
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Zoom control set: deviceId={}, command={}", deviceId, command);
            logSendContent("setZoom");
        } catch (Exception e) {
            log.error("Failed to set zoom: {}", e.getMessage());
            throw new RuntimeException("Zoom control setting failed", e);
        }
    }

    // 跟踪器工作模式控制：跟踪/待机
    public void setTrackerWorkingMode(String deviceId, String ipAddress, int port, boolean isTracking) {
        try {
            byte[] controlWord2 = BaseCache.sendContent.getControlWord2();
            int currentValue = bytesToUnsignedShort(controlWord2);
            
            // 修改跟踪器工作模式位
            int newValue = isTracking 
                ? (currentValue | 0x2000)  // 设置跟踪模式
                : (currentValue & 0xDFFF); // 设置待机模式
            
            BaseCache.sendContent.setControlWord2(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Tracker working mode set: deviceId={}, isTracking={}", deviceId, isTracking);
            logSendContent("setTrackerWorkingMode");
        } catch (Exception e) {
            log.error("Failed to set tracker mode: {}", e.getMessage());
            throw new RuntimeException("Tracker mode setting failed", e);
        }
    }

    // 归零控制
    public void setZeroPosition(String deviceId, String ipAddress, int port) {
        try {
            byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
            int currentValue = bytesToUnsignedShort(controlWord1);
            
            // 设置归零控制位 (0x30)
            int newValue = (currentValue & 0xFF0F) | 0x30;
            
            BaseCache.sendContent.setControlWord1(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Zero position command sent: deviceId={}", deviceId);
            logSendContent("setZeroPosition");
        } catch (Exception e) {
            log.error("Failed to set zero position: {}", e.getMessage());
            throw new RuntimeException("Zero position setting failed", e);
        }
    }

    // 工作方式控制：自动/手动
    public void setWorkMode(String deviceId, String ipAddress, int port, boolean isAuto) {
        try {
            byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
            int currentValue = bytesToUnsignedShort(controlWord1);
            
            // 修改工作方式位 (自动0x0, 手动0x100)
            int newValue = isAuto 
                ? (currentValue & 0xFCFF)      // 设置自动模式
                : (currentValue & 0xFCFF) | 0x100;  // 设置手动模式
            
            BaseCache.sendContent.setControlWord1(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Work mode set: deviceId={}, isAuto={}", deviceId, isAuto);
            logSendContent("setWorkMode");
        } catch (Exception e) {
            log.error("Failed to set work mode: {}", e.getMessage());
            throw new RuntimeException("Work mode setting failed", e);
        }
    }

    // 跟踪控制
    public void setTrackingMode(String deviceId, String ipAddress, int port, boolean isTracking) {
        try {
            byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
            int currentValue = bytesToUnsignedShort(controlWord1);
            
            // 设置跟踪控制位 (跟踪0x60, 停托架0x10)
            int newValue;
            if (isTracking) {
                newValue = (currentValue & 0xFF0F) | 0x60;  // 设置跟踪
            } else {
                // 检查当前跟踪状态
                if (new GdToControl(BaseCache.receiveMessage).getStatusWord2().getTrackStatus() == 1) {
                    // 如果是捕获好状态，需要设置捕获为待机
                    byte[] controlWord3 = BaseCache.sendContent.getControlWord3();
                    int controlWord3Value = bytesToUnsignedShort(controlWord3);
                    BaseCache.sendContent.setControlWord3(intToBytes((controlWord3Value & 0xFFFE)));
                }
                newValue = (currentValue & 0xFF0F) | 0x10;  // 设置停托架
            }
            
            BaseCache.sendContent.setControlWord1(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Tracking mode set: deviceId={}, isTracking={}", deviceId, isTracking);
            logSendContent("setTrackingMode");
        } catch (Exception e) {
            log.error("Failed to set tracking mode: {}", e.getMessage());
            throw new RuntimeException("Tracking mode setting failed", e);
        }
    }

    // 捕获/待机控制
    public void setCaptureMode(String deviceId, String ipAddress, int port, boolean isCapture) {
        try {
            // 设置捕获控制位 (捕获0x2, 待机0x0)
            int captureValue = isCapture ? 0x2 : 0x0;
            
            if (isCapture) {
                // 检查当前跟踪状态
                if (new GdToControl(BaseCache.receiveMessage).getStatusWord1().getServoStatus() == 6) {
                    // 如果当前在跟踪，需要先设置停托架
                    byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
                    int controlWord1Value = bytesToUnsignedShort(controlWord1);
                    BaseCache.sendContent.setControlWord1(intToBytes((controlWord1Value & 0xFF0F) | 0x10));
                }
            }
            
            // 设置捕获/待机状态
            byte[] controlWord3 = BaseCache.sendContent.getControlWord3();
            int currentValue = bytesToUnsignedShort(controlWord3);
            int newValue = (currentValue & 0xFFFE) | captureValue;
            
            BaseCache.sendContent.setControlWord3(intToBytes(newValue));
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            
            log.info("Capture mode set: deviceId={}, isCapture={}", deviceId, isCapture);
            logSendContent("setCaptureMode");
        } catch (Exception e) {
            log.error("Failed to set capture mode: {}", e.getMessage());
            throw new RuntimeException("Capture mode setting failed", e);
        }
    }

    // 雷达/电侦引导控制
    public void setGuidanceMode(String deviceId, String ipAddress, int port, 
                              int targetDistance, double targetAzimuth, double targetElevation, 
                              int guidanceType) {
        try {
            // 检查工作方式是否为自动
            if (new GdToControl(BaseCache.receiveMessage).getStatusWord1().getWorkWay() == 1) {
                throw new IllegalStateException("工作方式需要设置为自动");
            }

            if (BaseCache.udpServerType == 1) {
                handleTypeOne(targetDistance, targetAzimuth, targetElevation);
                
                // 确保持续发送任务正在运行
                ensureContinuousSending(deviceId, ipAddress, 0x2000);
            } else {
                handleTypeTwo(targetDistance, targetAzimuth, targetElevation, guidanceType);
                
                // 特殊情况：类型2使用不同的发送内容对象 (sendContent2)
                // 这种情况下仍然需要直接发送命令
                sendCommand(deviceId, ipAddress, 0x2000, BaseCache.sendContent2.getMessage());
            }
            
            log.info("Guidance mode set: deviceId={}, distance={}, azimuth={}, elevation={}, type={}", 
                deviceId, targetDistance, targetAzimuth, targetElevation, guidanceType);
            logSendContent("setGuidanceMode");
        } catch (Exception e) {
            log.error("Failed to set guidance mode: {}", e.getMessage());
            throw new RuntimeException("Guidance mode setting failed", e);
        }
    }

    private void handleTypeOne(int targetDistance, double targetAzimuth, double targetElevation) {
        byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
        
        // 设置目标参数
        BaseCache.sendContent.setTargetDistance(targetDistance);
        BaseCache.sendContent.setTargetAzimuth(targetAzimuth);
        BaseCache.sendContent.setTargetElevation(targetElevation - 1.52);

        // 根据距离设置视场
        setFieldOfViewByDistance(targetDistance);

        // 检查目标是否丢失
        boolean isTargetLost = checkTargetLost(targetAzimuth, targetElevation);

        // 处理跟踪状态
        handleTrackingState(controlWord1, isTargetLost);

        BaseCache.sendContent.setCheckSumAndRewriteContol();
    }

    private void handleTypeTwo(int targetDistance, double targetAzimuth, double targetElevation, int guidanceType) {
        // 设置控制字1
        int controlWord1;
        switch (guidanceType) {
            case 1: controlWord1 = 0x0002; break; // 雷达
            case 2: controlWord1 = 0x0001; break; // 电侦
            default: controlWord1 = 0x0002; break; // 默认雷达
        }
        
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
            BaseCache.sendContent.setControlWord6(intToBytes(0x2c));
        } else if (targetDistance > 300) {
            BaseCache.sendContent.setControlWord4(intToBytes(0x35));
            BaseCache.sendContent.setControlWord5(intToBytes(0x00));
            BaseCache.sendContent.setControlWord6(intToBytes(0x2c));
        } else if (targetDistance > 200) {
            BaseCache.sendContent.setControlWord4(intToBytes(0x34));
            BaseCache.sendContent.setControlWord5(intToBytes(0x00));
            BaseCache.sendContent.setControlWord6(intToBytes(0x2b));
        } else {
            BaseCache.sendContent.setControlWord4(intToBytes(0x30));
            BaseCache.sendContent.setControlWord5(intToBytes(0x00));
            BaseCache.sendContent.setControlWord6(intToBytes(0x2b));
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

    private void handleTrackingState(byte[] controlWord1, boolean isTargetLost) {
        int currentValue = bytesToUnsignedShort(controlWord1);
        
        if (System.currentTimeMillis() - t1 > 200) {
            log.info("切换到跟踪，t1清零");
            currentValue = (currentValue & 0xFF0F) | 0x60;
            BaseCache.sendContent.setControlWord1(intToBytes(currentValue));
            t1 = 0;
        }

        if ((currentValue & 0x00F0) != 0x60 || isTargetLost) {
            log.info("发送目指指令");
            currentValue = (currentValue & 0xFF0F) | 0x50;
            BaseCache.sendContent.setControlWord1(intToBytes(currentValue));
            if (t1 == 0) {
                t1 = System.currentTimeMillis();
            }
        }
    }

    private static long t1 = 0;

    // 取消雷达/电侦引导控制
    public void cancelGuidanceMode(String deviceId, String ipAddress, int port) {
        try {
            if (BaseCache.udpServerType == 1) {
                // 类型1处理
                byte[] controlWord1 = BaseCache.sendContent.getControlWord1();
                int newValue = (bytesToUnsignedShort(controlWord1) & 0xFF0F) | 0x10; // 停托架
                
                BaseCache.sendContent.setControlWord1(intToBytes(newValue));
                BaseCache.sendContent.setTargetDistance(0);
                BaseCache.sendContent.setTargetAzimuth(0);
                BaseCache.sendContent.setTargetElevation(0);
                BaseCache.sendContent.setControlWord4(intToBytes(0x00));
                BaseCache.sendContent.setControlWord5(intToBytes(0x00));
                BaseCache.sendContent.setControlWord6(intToBytes(0x00));
                BaseCache.sendContent.setCheckSumAndRewriteContol();
                
                // 确保持续发送任务正在运行
                ensureContinuousSending(deviceId, ipAddress, 0x2000);
            } else {
                // 类型2处理
                BaseCache.sendContent2.setControlWord1(intToBytes(0));
                BaseCache.sendContent2.setTargetDistance(0);
                BaseCache.sendContent2.setTargetAzimuth(0);
                BaseCache.sendContent2.setTargetElevation(0);
                BaseCache.sendContent2.setCheckSumAndRewriteContol();
                
                // 类型2使用sendContent2，需要直接发送
                sendCommand(deviceId, ipAddress, 0x2000, BaseCache.sendContent2.getMessage());
            }
            
            log.info("Guidance mode cancelled: deviceId={}", deviceId);
            logSendContent("cancelGuidanceMode");
        } catch (Exception e) {
            log.error("Failed to cancel guidance mode: {}", e.getMessage());
            throw new RuntimeException("Guidance mode cancellation failed", e);
        }
    }

    // 修改操纵控制方法，支持持续发送
    /**
     * 操纵控制方法
     * 
     * @param deviceId 设备ID
     * @param ipAddress 设备IP地址
     * @param port 设备端口
     * @param type 操作类型：1方位量左、2方位量右、3俯仰量上、4俯仰量下、5/6/7视场切换
     * @param pressType 按压类型：1短按、2长按
     */
    public void manipulate(String deviceId, String ipAddress, int port, int type, int pressType) {
        // type 1方位量左 2方位量右 3俯仰量上 4俯仰量下
        // pressType 按压类型 1短按 2长按
        // 设置一个全局计数器和类型，对于短按初始值4，每次发包后减1，减到0的时候将操作量改为0，对于长按则设置为3000（假定20ms发送一次，最多发一分钟）
        
        try {
        
            // 设置操纵类型和计数器
            if (pressType == 1) { // 短按
                setCounter(10, type <= 2 ? 1 : 2); // 使用10作为计数器初始值来保证足够的动作时间
            } else if (pressType == 2) { // 长按
                setCounter(200, type <= 2 ? 1 : 2); // 长按设置较大的计数器值
            } else {
                throw new IllegalArgumentException("Invalid press type: " + pressType);
            }
            
            // 根据类型设置操纵量
            switch (type) {
                case 1: // 方位量左
                    BaseCache.sendContent.setJoystickAzimuth(-200);
                    log.info("设置方位操纵量为-200（左）");
                    break;
                case 2: // 方位量右
                    BaseCache.sendContent.setJoystickAzimuth(200);
                    log.info("设置方位操纵量为200（右）");
                    break;
                case 3: // 俯仰量上
                    BaseCache.sendContent.setJoystickElevation(200);
                    log.info("设置俯仰操纵量为200（上）");
                    break;
                case 4: // 俯仰量下
                    BaseCache.sendContent.setJoystickElevation(-200);
                    log.info("设置俯仰操纵量为-200（下）");
                    break;
                case 5:
                    BaseCache.sendContent.setControlWord6(intToBytes(0x01));
                    break;
                case 6:
                    BaseCache.sendContent.setControlWord6(intToBytes(0x00));
                    break;
                case 7: 
                    BaseCache.sendContent.setControlWord6(intToBytes(0x02));
                    break;   
                default:
                    throw new IllegalArgumentException("Invalid manipulation type: " + type);
            }
            
            // 更新校验和和控制字
            BaseCache.sendContent.setCheckSumAndRewriteContol();
            
            // 确保持续发送任务正在运行
            ensureContinuousSending(deviceId, ipAddress, 0x2000);
            log.info("操纵设置成功: 设备ID={}, 类型={}, 按压类型={}, 计数器={}", 
                deviceId, type, pressType, getCounter());
            logSendContent("manipulate");
        } catch (Exception e) {
            log.error("操纵设置失败: {}", e.getMessage());
            throw new RuntimeException("Manipulation setting failed", e);
        }
    }
    
    // 停止操纵
    public void stopManipulate(String deviceId) {
        try {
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
            log.error("Failed to stop manipulation: {}", e.getMessage());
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
}

