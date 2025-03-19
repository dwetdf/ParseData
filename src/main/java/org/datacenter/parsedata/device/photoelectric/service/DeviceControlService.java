package org.datacenter.parsedata.device.photoelectric.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.datacenter.parsedata.udp.UdpData;

import java.net.DatagramSocket;
import java.net.DatagramPacket;
import java.net.InetAddress;
import org.datacenter.parsedata.device.photoelectric.command.CommandBuilder;
import org.datacenter.parsedata.device.photoelectric.controlword.*;

/**
 * @author : [dou427]
 * @description : 光电设备控制服务
 */
@Slf4j
@Service
public class DeviceControlService {
    private final DataProcessingService dataProcessingService;
    private short sequenceNumber = 0;

    public DeviceControlService(DataProcessingService dataProcessingService) {
        this.dataProcessingService = dataProcessingService;
    }

    // 发送控制命令的通用方法
    private void sendCommand(String deviceId, String ipAddress, int port, byte[] commandData) {
        try (DatagramSocket socket = new DatagramSocket()) {
            // 打印命令数据和目标设备信息
            StringBuilder hexString = new StringBuilder();
            for (byte b : commandData) {
                hexString.append(String.format("%02X ", b));
            }
            log.info("Sending command to device {} at {}:{}: {}",
                    deviceId,
                    ipAddress,
                    port,
                    hexString.toString()
            );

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

            // 模拟设备响应，触发状态更新
            UdpData mockResponse = new UdpData();
            mockResponse.setDeviceId(deviceId);
            mockResponse.setData(commandData);

            // 通过DataProcessingService更新设备状态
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

    // TODO：添加设置目标参数的方法：距离，方位角，俯仰角
    //设置目标参数：目标距离，方位角，俯仰角
    public void setTargetParameters(String deviceId, String ipAddress, int port, int distance, int azimuth, int pitch) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setTargetParameters(distance, azimuth, pitch)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("Target parameters set command sent: deviceId={}, distance={}, azimuth={}, pitch={}", deviceId, distance, azimuth, pitch);
    }

    // TODO:添加设置修正量的方法：标定方位修正量，标定俯仰修正量
    // 设置修正量：标定方位修正量，标定俯仰修正量
    public void setCorrections(String deviceId, String ipAddress, int port, int azimuthCorrection, int pitchCorrection) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setCorrections(azimuthCorrection, pitchCorrection)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
    }

    // TODO:添加设置航向参数的方法：航向参数
    // 设置航向参数：航向参数
    public void setNavigationParameters(String deviceId, String ipAddress, int port, int angle,int number) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setNavigationParameters(angle, number)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
    }

    // 控制接口方法：伺服开机/关机
    public void controlServo(String deviceId, String ipAddress, int port, boolean isOn) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setServoControl(isOn)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("Servo control command sent: deviceId={}, isOn={}", deviceId, isOn);
    }

    // 跟踪通道切换：红外/电视
    public void switchTrackChannel(String deviceId, String ipAddress, int port, boolean isIR) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setTrackChannel(isIR)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("Track channel switch command sent: deviceId={}, isIR={}", deviceId, isIR);
    }

    // 工作模式控制：切换自动/人工
    public void setWorkMode(String deviceId, String ipAddress, int port, boolean isAuto) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setWorkMode(isAuto)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("Work mode set command sent: deviceId={}, isAuto={}", deviceId, isAuto);
    }

    // TODO：添加GD指令：停托架，停大地，目指A，目指B，航路，稳瞄
    // 执行GD命令：
    public void executeGDCommand(String deviceId, String ipAddress, int port, String command) {
        short gdCommand;
        switch (command) {
            case "停托架":
                gdCommand = ControlWord1.GD_CMD_STOP_BAY;
                break;
            case "停大地":
                gdCommand = ControlWord1.GD_CMD_STOP_GROUND;
                break;
            case "归零":
                gdCommand = ControlWord1.GD_CMD_RETURN;
                break;
            case "目指A":
                gdCommand = ControlWord1.GD_CMD_TARGET_A;
                break;
            case "目指B":
                gdCommand = ControlWord1.GD_CMD_TARGET_B;
                break;
            case "跟踪":
                gdCommand = ControlWord1.GD_CMD_TRACK;
                break;
            case "航路":
                gdCommand = ControlWord1.GD_CMD_NAVIGATION;
                break;
            case "稳瞄":
                gdCommand = ControlWord1.GD_CMD_STABLE;
                break;
            default:
                log.warn("Invalid GD command: {}", command);
                gdCommand = ControlWord1.GD_CMD_INVALID;
                return;
        }
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setGDCommand(gdCommand)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("GD command sent: deviceId={}, command={}", deviceId, command);
    }


    // TODO：添加火控指令：开火/停火。具体方法参考ConmmandBuilder中火控的方法。
    // 火控控制：开火/停火
    public void controlFire(String deviceId, String ipAddress, int port, boolean isFireOn) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setFireControl(isFireOn)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("Fire control command sent: deviceId={}, isFireOn={}", deviceId, isFireOn);
    }

    // TODO：添加检查模式指令：状态检查/标定检查。具体方法参考ConmmandBuilder中检查模式的方法。
    // 检查模式控制：状态检查/标定检查
    public void setCheckMode(String deviceId, String ipAddress, int port, boolean isStatusCheck) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setCheckMode(isStatusCheck)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("Check mode set command sent: deviceId={}, isStatusCheck={}", deviceId, isStatusCheck);
    }

    //TODO:添加工作状态切换
    // 工作状态切换
    public void setWorkState(String deviceId, String ipAddress, int port, boolean isCombat) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setWorkState(isCombat)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("Work state set command sent: deviceId={}, isCombat={}", deviceId, isCombat);
    }

    // TODO:添加伺服微调模式切换
    // 伺服微调模式切换
    public void setServoAdjustMode(String deviceId, String ipAddress, int port, String mode) {
        short servoMode;
        switch (mode) {
            case "不移动":
                servoMode = ControlWord2.SERVO_ADJUST_NONE;
                break;
            case "备用1":
                servoMode = ControlWord2.SERVO_ADJUST_MODE1;
                break;
            case "备用2":
                servoMode = ControlWord2.SERVO_ADJUST_MODE2;
                break;
            case "备用3":
                servoMode = ControlWord2.SERVO_ADJUST_MODE3;
                break;
            case "备用4":
                servoMode = ControlWord2.SERVO_ADJUST_MODE4;
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + mode);
        }
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setServoAdjustMode(servoMode)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("Servo Mode command sent: deviceId={}, command={}", deviceId, servoMode);
    }

    // TODO:添加标定状态检查：有效/保存
    // 标定状态检查：有效/保存
    public void setCalibration(String deviceId, String ipAddress, int port, String state) {
        short calibrationState;
        switch (state) {
            case "标定有效":
                calibrationState = ControlWord2.CALIBRATION_VALID;
                break;
            case "标定保存":
                calibrationState = ControlWord2.CALIBRATION_SAVED;
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + state);
        }
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setCalibrationState(calibrationState)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("Calibration State command sent: deviceId={}, command={}", deviceId, calibrationState);
    }

    // TODO:添加跟踪器工作模式切换
    // 跟踪器工作模式切换
    public void setTrackerWorkingMode(String deviceId, String ipAddress, int port, boolean isTracking) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setTrackerWorkingMode(isTracking)
                .build();
    }

    // TODO:添加跟踪目标极性选择
    // 跟踪目标极性选择
    public void setTargetPolarity(String deviceId, String ipAddress, int port, boolean isWhite) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setTargetPolarity(isWhite)
                .build();
    }

    // TODO：添加跟踪模式选择
    // 跟踪模式选择
    public void setTrackMode(String deviceId, String ipAddress, int port, String mode) {
        short trackMode;
        switch (mode) {
            case "备用":
                trackMode = ControlWord3.TRACK_MODE_RESERVE;
                break;
            case "对空":
                trackMode = ControlWord3.TRACK_MODE_SKY;
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + mode);
        }
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setTrackMode(trackMode)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("Track Mode command sent: deviceId={}, command={}", deviceId, trackMode);
    }

    // TODO：添加跟踪算法选择
    // 跟踪算法选择
    public void setTrackAlgorithm(String deviceId, String ipAddress, int port, String algorithm) {
        short trackAlgorithm;
        switch (algorithm) {
            case "质心":
                trackAlgorithm = ControlWord3.TRACK_ALGO_CENTER;
                break;
            case "相关":
                trackAlgorithm = ControlWord3.TRACK_ALGO_CORRELATION;
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + algorithm);
        }
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setTrackAlgorithm(trackAlgorithm)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("Track Algorithm command sent: deviceId={}, command={}", deviceId, trackAlgorithm);
    }

    // TODO：添加校轴命令
    // 校轴命令
    public void setAxisCommand(String deviceId, String ipAddress, int port, String command) {
        short axisCommand;
        switch (command) {
            case "不动":
                axisCommand = ControlWord3.AXIS_CMD_NONE;
                break;
            case "左移1线":
                axisCommand = ControlWord3.AXIS_CMD_LEFT;
                break;
            case "右移1线":
                axisCommand = ControlWord3.AXIS_CMD_RIGHT;
                break;
            case "上移1线":
                axisCommand = ControlWord3.AXIS_CMD_UP;
                break;
            case "下移1线":
                axisCommand = ControlWord3.AXIS_CMD_DOWN;
                break;
            case "保存十字线":
                axisCommand = ControlWord3.AXIS_CMD_SAVE;
                break;
            case "恢复默认":
                axisCommand = ControlWord3.AXIS_CMD_RESET;
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + command);
        }
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setAxisCommand(axisCommand)
                .build();
        sendCommand(deviceId, ipAddress, port, commandData);
        log.info("Axis Command command sent: deviceId={}, command={}", deviceId, axisCommand);
    }

    // TODO：添加校轴开关
    // 校轴开关
    public void setAxisSwitch(String deviceId, String ipAddress, int port, boolean isOn) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setAxisSwitch(isOn)
                .build();
    }

    // TODO：添加海天线开关
    // 海天线开关
    public void setSkyLineSwitch(String deviceId, String ipAddress, int port, boolean isOn) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setSkyLineSwitch(isOn)
                .build();
    }

    // TODO：添加跟踪器字符显示
    // 跟踪器字符显示
    public void setDisplayMode(String deviceId, String ipAddress, int port, String displayMode) {
        short mode;
        switch (displayMode) {
            case "全显示":
                mode = ControlWord3.DISPLAY_ALL;
                break;
            case "全消隐":
                mode = ControlWord3.DISPLAY_NONE;
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + displayMode);
        }

        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setDisplayMode(mode)
                .build();
    }

    // TODO:添加设置十字线控制
    // 设置十字线控制
    public void setCrossHairPosition(String deviceId, String ipAddress, int port, boolean isAzimuth, boolean isIncrease) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setCrossHairPosition(isAzimuth, isIncrease)
                .build();
    }

    // TODO:添加视场切换（待定）
    // 视场切换
    public void switchFieldOfView(String deviceId, String ipAddress, int port,String fovCommand){
        short fov;
        switch (fovCommand) {
            case "大视场":
                fov = ControlWord45.CMD_SWITCH_LARGE_FOV;
                break;
            case "小视场":
                fov = ControlWord45.CMD_SWITCH_SMALL_FOV;
                break;
            case "中1视场":
                fov = ControlWord45.CMD_SWITCH_MID1_FOV;
                break;
            case "中2视场":
                fov = ControlWord45.CMD_SWITCH_MID2_FOV;
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + fovCommand);
        }
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .switchFieldOfView(fov)
                .build();

    }



    // TODO:添加设置激光加电状态
    // 设置激光加电状态
    public void setLaserPower(String deviceId, String ipAddress, int port, boolean isOn) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setLaserPower(isOn)
                .build();
    }

    // TODO:添加设置激光先导距离有效性
    // 设置激光先导距离有效性
    public void setLaserGuide(boolean isValid) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setLaserGuide(isValid)
                .build();
    }

    // TODO:添加设置激光能量
    // 设置激光能量
    public void setLaserEnergy(String energyMode) {
        short energy;
        switch (energyMode) {
            case "1Hz":
                energy = ControlWord7.LASER_ENERGY_1HZ;
                break;
            case "5Hz":
                energy = ControlWord7.LASER_ENERGY_5HZ;
                break;
            case "12.5Hz":
                energy = ControlWord7.LASER_ENERGY_12_5HZ;
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + energyMode);
        }
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setLaserEnergy(energy)
                .build();
    }

    // TODO:添加设置激光测距状态
    // 设置激光测距状态
    public void setLaserControl(boolean isStart) {
        CommandBuilder builder = new CommandBuilder();
        byte[] commandData = builder
                .setSequence(getNextSequence())
                .setLaserControl(isStart)
                .build();
    }


}

