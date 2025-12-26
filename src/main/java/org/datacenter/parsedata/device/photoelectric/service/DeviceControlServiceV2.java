package org.datacenter.parsedata.device.photoelectric.service;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.photoelectric.controlword2.ControlWordV2;
import org.datacenter.parsedata.util.ModbusCrcUtil;
import org.springframework.stereotype.Service;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

/**
 * @author : [dou427]
 * @description : 光电设备第二种协议控制服务
 * 基于协议文档实现各种控制命令的发送
 */
@Slf4j
@Service
public class DeviceControlServiceV2 {

    /**
     * 发送控制命令的通用方法
     */
    public void sendV2ControlCommand(String deviceId, String ipAddress, int port, ControlWordV2 controlWord) {
        try (DatagramSocket socket = new DatagramSocket()) {
            byte[] commandData = controlWord.generateUdpPacket();
            
            log.info("Sending V2 control command to device {} at {}:{}: {}", 
                deviceId, ipAddress, port, controlWord.toHexString());

            InetAddress targetAddress = InetAddress.getByName(ipAddress);
            DatagramPacket packet = new DatagramPacket(
                commandData, 
                commandData.length, 
                targetAddress, 
                port
            );

            socket.send(packet);
            log.debug("V2 control command sent successfully to device {}", deviceId);

        } catch (Exception e) {
            log.error("Error sending V2 control command to device {} at {}:{}: {}", 
                deviceId, ipAddress, port, e.getMessage(), e);
            throw new RuntimeException("V2 control command send failed", e);
        }
    }

    /**
     * 发送原始数据控制命令
     */
    public void sendV2ControlCommand(String deviceId, String ipAddress, int port, int frameId, byte[] data) {
        try {
            ControlWordV2 controlWord = new ControlWordV2();
            controlWord.setDataFrameId(frameId);
            controlWord.setData(data);
            
            sendV2ControlCommand(deviceId, ipAddress, port, controlWord);
        } catch (Exception e) {
            log.error("Error creating V2 control command for device {}: {}", deviceId, e.getMessage(), e);
            throw new RuntimeException("V2 control command creation failed", e);
        }
    }

    // ==================== 稳定平台控制 ====================

    /**
     * 伺服开机
     */
    public void servoOn(String deviceId, String ipAddress, int port) {
        log.info("Sending servo ON command to device {}", deviceId);
        
        byte[] data = {(byte) 0x83, (byte) 0xBA, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A500208, data);
    }

    /**
     * 伺服关机
     */
    public void servoOff(String deviceId, String ipAddress, int port) {
        log.info("Sending servo OFF command to device {}", deviceId);
        
        byte[] data = {(byte) 0x83, 0x0A, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A500208, data);
    }

    /**
     * 平台归零
     */
    public void platformZero(String deviceId, String ipAddress, int port) {
        log.info("Sending platform zero command to device {}", deviceId);
        
        byte[] data = {(byte) 0x83, 0x6B, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 设置零位
     */
    public void setZeroPosition(String deviceId, String ipAddress, int port) {
        log.info("Sending set zero position command to device {}", deviceId);
        
        byte[] data = {(byte) 0x83, (byte) 0x9B, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 初始化找北（兼容V1接口）
     */
    public void initNorth(String deviceId, String ipAddress, int port, int azimuthDeflection) {
        log.info("Sending init north command to device {}: deflection={}", deviceId, azimuthDeflection);
        
        // 使用设置零位命令作为找北的基础实现
        // 在V2协议中，可以根据具体需求调整为其他命令
        setZeroPosition(deviceId, ipAddress, port);
        
        // 如果需要带偏转角的找北，可以使用平台指向命令
        if (azimuthDeflection != 0) {
            platformPointing(deviceId, ipAddress, port, azimuthDeflection, 0);
        }
    }

    /**
     * 稳态伺服控制 (操纵杆控制)
     * @param azimuthValue 方位操纵量 (-1000~1000，发送时加1000变为0~2000)
     * @param elevationValue 俯仰操纵量 (-1000~1000，发送时加1000变为0~2000)
     */
    public void steadyServoControl(String deviceId, String ipAddress, int port, int azimuthValue, int elevationValue) {
        log.info("Sending steady servo control to device {}: azimuth={}, elevation={}", 
            deviceId, azimuthValue, elevationValue);
        
        // 操纵量范围转换：[-1000,1000] -> [0,2000]
        int azimuthSend = Math.max(0, Math.min(2000, azimuthValue + 1000));
        int elevationSend = Math.max(0, Math.min(2000, elevationValue + 1000));
        
        byte[] data = {
            (byte) 0x83, (byte) 0x2B,
            (byte) (azimuthSend & 0xFF),        // 方位低8位
            (byte) ((azimuthSend >> 8) & 0xFF), // 方位高8位
            0x00, 0x00,                         // D5, D6预留
            (byte) (elevationSend & 0xFF),      // 俯仰低8位
            (byte) ((elevationSend >> 8) & 0xFF) // 俯仰高8位
        };
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A500208, data);
    }

    /**
     * 手动伺服控制
     */
    public void manualServoControl(String deviceId, String ipAddress, int port, int azimuthValue, int elevationValue) {
        log.info("Sending manual servo control to device {}: azimuth={}, elevation={}", 
            deviceId, azimuthValue, elevationValue);
        
        int azimuthSend = Math.max(0, Math.min(2000, azimuthValue + 1000));
        int elevationSend = Math.max(0, Math.min(2000, elevationValue + 1000));
        
        byte[] data = {
            (byte) 0x83, (byte) 0x3B,
            (byte) (azimuthSend & 0xFF),
            (byte) ((azimuthSend >> 8) & 0xFF),
            0x00, 0x00,
            (byte) (elevationSend & 0xFF),
            (byte) ((elevationSend >> 8) & 0xFF)
        };
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A500208, data);
    }

    /**
     * 稳定平台数引 (指向控制)
     * @param azimuth 方位角度 (-179~179)
     * @param elevation 俯仰角度 (-10~85)
     */
    public void platformPointing(String deviceId, String ipAddress, int port, double azimuth, double elevation) {
        log.info("Sending platform pointing to device {}: azimuth={}°, elevation={}°", 
            deviceId, azimuth, elevation);
        
        // 角度转换为码值 (具体转换规则需要根据设备规格确定)
        int azimuthCode = (int) (azimuth * 100); // 示例转换
        int elevationCode = (int) (elevation * 100);
        
        byte[] data = {
            (byte) 0x83, (byte) 0x7B,
            (byte) (azimuthCode & 0xFF),
            (byte) ((azimuthCode >> 8) & 0xFF),
            (byte) 0x83, (byte) 0x7B,
            (byte) (elevationCode & 0xFF),
            (byte) ((elevationCode >> 8) & 0xFF)
        };
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A500208, data);
    }

    /**
     * 开始环扫
     * @param scanSpeed 扫描速度 (0-3600，对应0.0-360.0)
     * @param clockwise 扫描方向 (true:顺时针, false:逆时针)
     * @param channel 通道 (true:可见光, false:红外)
     */
    public void startCircularScan(String deviceId, String ipAddress, int port, int scanSpeed, boolean clockwise, boolean channel) {
        log.info("Starting circular scan for device {}: speed={}, clockwise={}, channel={}", 
            deviceId, scanSpeed, clockwise, channel ? "可见光" : "红外");
        
        byte[] data = {
            (byte) 0x83, (byte) 0x4A,
            (byte) (scanSpeed & 0xFF),           // 扫描速度低字节
            (byte) ((scanSpeed >> 8) & 0xFF),    // 扫描速度高字节
            (byte) (clockwise ? 0x00 : 0x01),    // 方向
            0x00,                                // 预留
            (byte) (channel ? 0x00 : 0x01),      // 通道
            0x00
        };
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 关闭环扫
     */
    public void stopCircularScan(String deviceId, String ipAddress, int port) {
        log.info("Stopping circular scan for device {}", deviceId);
        
        byte[] data = {(byte) 0x83, (byte) 0x4B, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 稳定平台扫描 (第一帧)
     */
    public void platformScanFrame1(String deviceId, String ipAddress, int port, 
                                  int azimuthStart, int azimuthEnd, int elevationStart) {
        log.info("Sending platform scan frame 1 to device {}: azStart={}, azEnd={}, elStart={}", 
            deviceId, azimuthStart, azimuthEnd, elevationStart);
        
        byte[] data = {
            (byte) 0x40, (byte) 0x83, (byte) 0x8B,
            (byte) (azimuthStart & 0xFF),        // 水平起始角低字节
            (byte) ((azimuthStart >> 8) & 0xFF), // 水平起始角高字节
            (byte) (azimuthEnd & 0xFF),          // 水平终止角低字节
            (byte) ((azimuthEnd >> 8) & 0xFF),   // 水平终止角高字节
            (byte) (elevationStart & 0xFF)       // 俯仰起始角低字节
        };
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 稳定平台扫描 (第二帧)
     */
    public void platformScanFrame2(String deviceId, String ipAddress, int port, 
                                  int elevationStart, int elevationEnd, int scanSpeed) {
        log.info("Sending platform scan frame 2 to device {}: elStart={}, elEnd={}, speed={}", 
            deviceId, elevationStart, elevationEnd, scanSpeed);
        
        byte[] data = {
            (byte) 0xC2,
            (byte) ((elevationStart >> 8) & 0xFF), // 俯仰起始角高字节
            (byte) (elevationEnd & 0xFF),           // 俯仰终止角低字节
            (byte) ((elevationEnd >> 8) & 0xFF),    // 俯仰终止角高字节
            (byte) (scanSpeed & 0xFF),              // 扫描速度
            0x00, 0x00, 0x00
        };
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 查询伺服角度
     */
    public void queryServoAngle(String deviceId, String ipAddress, int port) {
        log.info("Querying servo angle for device {}", deviceId);
        
        byte[] data = {(byte) 0x83, (byte) 0xCB, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 停止查询伺服角度
     */
    public void stopQueryServoAngle(String deviceId, String ipAddress, int port) {
        log.info("Stopping query servo angle for device {}", deviceId);
        
        byte[] data = {(byte) 0x83, (byte) 0xDB, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 补零漂
     */
    public void compensateDrift(String deviceId, String ipAddress, int port) {
        log.info("Compensating drift for device {}", deviceId);
        
        byte[] data = {(byte) 0x83, (byte) 0xFA, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 不补零漂
     */
    public void disableCompensateDrift(String deviceId, String ipAddress, int port) {
        log.info("Disabling drift compensation for device {}", deviceId);
        
        byte[] data = {(byte) 0x83, (byte) 0xFB, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 单次自检
     */
    public void singleSelfCheck(String deviceId, String ipAddress, int port) {
        log.info("Starting single self check for device {}", deviceId);
        
        byte[] data = {(byte) 0x83, (byte) 0xEB, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 稳态锁定控制
     */
    public void steadyLockControl(String deviceId, String ipAddress, int port, int azimuthValue, int elevationValue) {
        log.info("Sending steady lock control to device {}: azimuth={}, elevation={}", 
            deviceId, azimuthValue, elevationValue);
        
        byte[] data = {
            (byte) 0x83, (byte) 0x5B,
            (byte) (azimuthValue & 0xFF),
            (byte) ((azimuthValue >> 8) & 0xFF),
            0x00, 0x00,
            (byte) (elevationValue & 0xFF),
            (byte) ((elevationValue >> 8) & 0xFF)
        };
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A500208, data);
    }

    // ==================== 跟踪板控制 ====================

    /**
     * 跟踪板空闲模式
     */
    public void trackerIdleMode(String deviceId, String ipAddress, int port) {
        log.info("Setting tracker idle mode for device {}", deviceId);
        
        byte[] data = {(byte) 0x84, (byte) 0xE3, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 跟踪板手压跟踪模式
     */
    public void trackerManualTracking(String deviceId, String ipAddress, int port, int x, int y) {
        log.info("Setting tracker manual tracking mode for device {}: x={}, y={}", deviceId, x, y);
        
        byte[] data = {
            (byte) 0x84, (byte) 0xE5, 0x00, 0x00,
            (byte) (x & 0xFF),        // X坐标低字节
            (byte) ((x >> 8) & 0xFF), // X坐标高字节
            (byte) (y & 0xFF),        // Y坐标低字节
            (byte) ((y >> 8) & 0xFF)  // Y坐标高字节
        };
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A500208, data);
    }

    /**
     * 可见光通道模式
     */
    public void visibleLightChannel(String deviceId, String ipAddress, int port) {
        log.info("Setting visible light channel for device {}", deviceId);
        
        byte[] data = {(byte) 0x84, (byte) 0xA8, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A500208, data);
    }

    /**
     * 红外通道模式
     */
    public void infraredChannel(String deviceId, String ipAddress, int port) {
        log.info("Setting infrared channel for device {}", deviceId);
        
        byte[] data = {(byte) 0x84, (byte) 0xA9, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A500208, data);
    }

    /**
     * 目标尺寸设置
     */
    public void setTargetSize(String deviceId, String ipAddress, int port, String size) {
        log.info("Setting target size for device {}: {}", deviceId, size);
        
        byte targetSizeCode = switch (size.toLowerCase()) {
            case "大目标", "large" -> (byte) 0xEA;
            case "中目标", "medium" -> (byte) 0xEB;
            case "小目标", "small" -> (byte) 0xEC;
            default -> (byte) 0xEB; // 默认中目标
        };
        
        byte[] data = {(byte) 0x84, targetSizeCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A500208, data);
    }

    /**
     * 跟踪板字符显示控制
     */
    public void trackerCharacterDisplay(String deviceId, String ipAddress, int port, boolean show) {
        log.info("Setting tracker character display for device {}: {}", deviceId, show ? "显示" : "消隐");
        
        byte displayCode = show ? (byte) 0xC6 : (byte) 0xC5;
        byte[] data = {(byte) 0x84, displayCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 跟踪板十字丝移动
     */
    public void moveCrosshair(String deviceId, String ipAddress, int port, String direction) {
        log.info("Moving crosshair for device {}: {}", deviceId, direction);
        
        byte moveCode = switch (direction.toLowerCase()) {
            case "上", "up" -> (byte) 0xB6;
            case "下", "down" -> (byte) 0xB7;
            case "左", "left" -> (byte) 0xB4;
            case "右", "right" -> (byte) 0xB5;
            default -> throw new IllegalArgumentException("Invalid direction: " + direction);
        };
        
        byte[] data = {(byte) 0x84, moveCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 屏幕随动控制
     */
    public void screenFollowControl(String deviceId, String ipAddress, int port, boolean enable, 
                                   int channel, int x, int y) {
        if (enable) {
            log.info("Enabling screen follow for device {}: channel={}, x={}, y={}", deviceId, channel, x, y);
            
            byte[] data = {
                (byte) 0x84, (byte) 0xB8,
                (byte) (channel & 0xFF), 0x00,
                (byte) (x & 0xFF),        // X坐标低字节
                (byte) ((x >> 8) & 0xFF), // X坐标高字节
                (byte) (y & 0xFF),        // Y坐标低字节
                (byte) ((y >> 8) & 0xFF)  // Y坐标高字节
            };
            sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
        } else {
            log.info("Disabling screen follow for device {}", deviceId);
            
            byte[] data = {(byte) 0x84, (byte) 0xB9, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
            sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
        }
    }

    /**
     * 跟踪板目标识别模式
     */
    public void trackerTargetRecognition(String deviceId, String ipAddress, int port, boolean enable) {
        log.info("Setting tracker target recognition for device {}: {}", deviceId, enable ? "开启" : "关闭");
        
        byte recognitionCode = enable ? (byte) 0xE7 : (byte) 0xE8;
        byte[] data = {(byte) 0x84, recognitionCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 录像保存开关
     */
    public void recordingControl(String deviceId, String ipAddress, int port, boolean enable) {
        log.info("Setting recording for device {}: {}", deviceId, enable ? "开启" : "关闭");
        
        byte[] data = {(byte) 0x84, (byte) 0xF1, (byte) (enable ? 0x01 : 0x00), 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    /**
     * 版本查询
     */
    public void queryVersion(String deviceId, String ipAddress, int port) {
        log.info("Querying version for device {}", deviceId);
        
        byte[] data = {(byte) 0x84, (byte) 0xF2, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B500208, data);
    }

    // ==================== 白光摄像机控制 ====================

    /**
     * 白光摄像机电源控制
     */
    public void visibleCameraPower(String deviceId, String ipAddress, int port, boolean enable) {
        log.info("Setting visible camera power for device {}: {}", deviceId, enable ? "上电" : "下电");
        
        byte powerCode = enable ? (byte) 0xF4 : (byte) 0xF5;
        byte[] data = {(byte) 0x85, powerCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A700208, data);
    }

    /**
     * 白光摄像机透雾控制
     */
    public void visibleCameraDefogging(String deviceId, String ipAddress, int port, String type, boolean enable) {
        log.info("Setting visible camera {} defogging for device {}: {}", 
            type, deviceId, enable ? "开启" : "关闭");
        
        byte defoggingCode = switch (type.toLowerCase()) {
            case "光学", "optical" -> (byte) 0xA8;
            case "电子", "electronic" -> (byte) 0xA6;
            default -> throw new IllegalArgumentException("Invalid defogging type: " + type);
        };
        
        byte[] data = {(byte) 0x85, defoggingCode, (byte) (enable ? 0x01 : 0x00), 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A700208, data);
    }

    /**
     * 白光摄像机电子透雾等级
     */
    public void visibleCameraDefoggingLevel(String deviceId, String ipAddress, int port, int level) {
        log.info("Setting visible camera electronic defogging level for device {}: level={}", deviceId, level);
        
        if (level < 1 || level > 5) {
            throw new IllegalArgumentException("Defogging level must be between 1 and 5");
        }
        
        byte[] data = {(byte) 0x85, (byte) 0xA7, (byte) level, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A700208, data);
    }

    /**
     * 白光摄像机变倍控制
     */
    public void visibleCameraZoom(String deviceId, String ipAddress, int port, boolean zoomIn, boolean direct) {
        log.info("Setting visible camera zoom for device {}: {}, direct={}", 
            deviceId, zoomIn ? "变倍加" : "变倍减", direct);
        
        byte zoomCode = zoomIn ? (byte) 0xD0 : (byte) 0xD1;
        byte[] data = {(byte) 0x85, zoomCode, (byte) (direct ? 0x01 : 0x00), 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B700208, data);
    }

    /**
     * 白光摄像机调焦控制
     */
    public void visibleCameraFocus(String deviceId, String ipAddress, int port, String direction) {
        log.info("Setting visible camera focus for device {}: {}", deviceId, direction);
        
        byte focusCode = switch (direction.toLowerCase()) {
            case "+", "加", "far" -> (byte) 0xD2;
            case "-", "减", "near" -> (byte) 0xD3;
            case "自动", "auto" -> (byte) 0xD4;
            default -> throw new IllegalArgumentException("Invalid focus direction: " + direction);
        };
        
        int frameId = "自动".equals(direction) ? 0x3B700208 : 0x3A700208;
        byte[] data = {(byte) 0x85, focusCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, frameId, data);
    }

    // ==================== 红外热像仪控制 ====================

    /**
     * 红外热像仪电源控制
     */
    public void infraredCameraPower(String deviceId, String ipAddress, int port, boolean enable) {
        log.info("Setting infrared camera power for device {}: {}", deviceId, enable ? "上电" : "下电");
        
        byte powerCode = enable ? (byte) 0x03 : (byte) 0x04;
        byte[] data = {(byte) 0x87, powerCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A700208, data);
    }

    /**
     * 红外调焦控制
     */
    public void infraredCameraFocus(String deviceId, String ipAddress, int port, String direction) {
        log.info("Setting infrared camera focus for device {}: {}", deviceId, direction);
        
        byte focusCode = switch (direction.toLowerCase()) {
            case "+", "加", "far" -> (byte) 0x55;
            case "-", "减", "near" -> (byte) 0x56;
            case "自动", "auto" -> (byte) 0x5D;
            default -> throw new IllegalArgumentException("Invalid focus direction: " + direction);
        };
        
        int frameId = "自动".equals(direction) ? 0x3B700208 : 0x3A700208;
        byte[] data = {(byte) 0x87, focusCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, frameId, data);
    }

    /**
     * 红外校正控制
     */
    public void infraredCalibration(String deviceId, String ipAddress, int port, String type) {
        log.info("Setting infrared calibration for device {}: {}", deviceId, type);
        
        byte calibrationCode = switch (type.toLowerCase()) {
            case "快门", "shutter" -> (byte) 0x54;
            case "场景", "scene" -> (byte) 0x5A;
            default -> throw new IllegalArgumentException("Invalid calibration type: " + type);
        };
        
        byte[] data = {(byte) 0x87, calibrationCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A700208, data);
    }

    /**
     * 红外极性控制
     */
    public void infraredPolarity(String deviceId, String ipAddress, int port, boolean whiteHot) {
        log.info("Setting infrared polarity for device {}: {}", deviceId, whiteHot ? "白热" : "黑热");
        
        byte polarityCode = whiteHot ? (byte) 0x66 : (byte) 0x67;
        byte[] data = {(byte) 0x87, polarityCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A700208, data);
    }

    /**
     * 红外变倍控制
     */
    public void infraredZoom(String deviceId, String ipAddress, int port, boolean zoomIn, boolean direct, boolean working) {
        log.info("Setting infrared zoom for device {}: {}, direct={}, working={}", 
            deviceId, zoomIn ? "变倍+" : "变倍-", direct, working);
        
        byte zoomCode = zoomIn ? (byte) 0xC8 : (byte) 0xC7;
        byte[] data = {
            (byte) 0x87, zoomCode,
            (byte) (direct ? 0x01 : 0x00),  // 参数设置D0
            (byte) (working ? 0x00 : 0x01), // 参数设置D1 (0:工作, 1:停止)
            0x00, 0x00, 0x00, 0x00
        };
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A700208, data);
    }

    /**
     * 红外亮度/对比度控制
     */
    public void infraredBrightnessContrast(String deviceId, String ipAddress, int port, String type, boolean increase) {
        log.info("Setting infrared {} for device {}: {}", type, deviceId, increase ? "增加" : "减少");
        
        byte adjustCode = switch (type.toLowerCase()) {
            case "亮度", "brightness" -> (byte) (increase ? 0x50 : 0x51);
            case "对比度", "contrast" -> (byte) (increase ? 0x52 : 0x53);
            default -> throw new IllegalArgumentException("Invalid adjustment type: " + type);
        };
        
        byte[] data = {(byte) 0x87, adjustCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A700208, data);
    }

    // ==================== 激光测距仪控制 ====================

    /**
     * 激光测距仪电源控制
     */
    public void laserRangeFinderPower(String deviceId, String ipAddress, int port, boolean enable) {
        log.info("Setting laser range finder power for device {}: {}", deviceId, enable ? "上电" : "下电");
        
        byte powerCode = enable ? (byte) 0x07 : (byte) 0x17;
        byte[] data = {(byte) 0x87, powerCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3A700208, data);
    }

    /**
     * 激光测距控制
     */
    public void laserRanging(String deviceId, String ipAddress, int port, String mode) {
        log.info("Setting laser ranging for device {}: {}", deviceId, mode);
        
        byte rangingCode = switch (mode.toLowerCase()) {
            case "单次", "single" -> (byte) 0x01;
            case "连续", "continuous" -> (byte) 0x05;
            case "停止", "stop" -> (byte) 0x06;
            default -> throw new IllegalArgumentException("Invalid ranging mode: " + mode);
        };
        
        byte[] data = {(byte) 0x87, rangingCode, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B700208, data);
    }

    /**
     * 激光频率设定
     */
    public void laserFrequencySetting(String deviceId, String ipAddress, int port, int frequency) {
        log.info("Setting laser frequency for device {}: {}Hz", deviceId, frequency);
        
        byte[] data = {
            (byte) 0x87, (byte) 0xFF,
            (byte) ((frequency >> 8) & 0xFF), // 频率高字节
            (byte) (frequency & 0xFF),        // 频率低字节
            0x00, 0x00, 0x00, 0x00
        };
        sendV2ControlCommand(deviceId, ipAddress, port, 0x3B700208, data);
    }

    /**
     * 验证接收到的V2控制命令
     */
    public boolean isValidV2ControlCommand(byte[] receivedData) {
        try {
            return ModbusCrcUtil.verifyUdpCrc(receivedData);
        } catch (Exception e) {
            log.warn("Error validating V2 control command: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 解析接收到的V2控制命令
     */
    public ControlWordV2 parseV2ControlCommand(byte[] receivedData) {
        try {
            if (!isValidV2ControlCommand(receivedData)) {
                return null;
            }
            return new ControlWordV2(receivedData);
        } catch (Exception e) {
            log.error("Error parsing V2 control command: {}", e.getMessage(), e);
            return null;
        }
    }
}
