package org.datacenter.parsedata.device.photoelectric.command;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import static org.datacenter.parsedata.device.photoelectric.command.CommandConstants.*;
import org.datacenter.parsedata.device.photoelectric.controlword.*;


/**
 * @author : [dou427]
 * @description : 光电设备控制命令构建器，用于构建标准的86字节控制命令
 */
public class CommandBuilder {
    private final ByteBuffer buffer;
    private short sequence = 0;

    public CommandBuilder() {
        buffer = ByteBuffer.allocate(MESSAGE_LENGTH).order(ByteOrder.LITTLE_ENDIAN);
        // 初始化报文头
        buffer.putShort(MESSAGE_HEADER);
        buffer.putShort((short)MESSAGE_LENGTH);
    }

    // 设置报文序号
    public CommandBuilder setSequence(short sequence) {
        this.sequence = sequence;
        buffer.putShort(Offset.MESSAGE_SEQUENCE, sequence);
        return this;
    }

    // 设置控制字（预留接口）
    public CommandBuilder setControlWord(int index, short value) {
        if (index < 1 || index > 10) {
            throw new IllegalArgumentException("Control word index must be between 1 and 10");
        }
        int offset = Offset.CONTROL_WORD_1 + (index - 1) * 2;
        buffer.putShort(offset, value);
        return this;
    }

    // 设置目标参数：目标距离、方位角、俯仰角
    public CommandBuilder setTargetParameters(int distance, int azimuth, int pitch) {
        validateRange("Distance", distance, Range.TARGET_DISTANCE_MIN, Range.TARGET_DISTANCE_MAX);
        validateRange("Azimuth", azimuth, Range.AZIMUTH_MIN, Range.AZIMUTH_MAX);
        validateRange("Pitch", pitch, Range.PITCH_MIN, Range.PITCH_MAX);

        buffer.putShort(Offset.TARGET_DISTANCE, (short)distance);
        buffer.putShort(Offset.TARGET_AZIMUTH, (short)azimuth);
        buffer.putShort(Offset.TARGET_PITCH, (short)pitch);
        return this;
    }

    // 设置修正量
    public CommandBuilder setCorrections(int azimuthCorrection, int pitchCorrection) {
        validateRange("Azimuth correction", azimuthCorrection, Range.AZIMUTH_CORRECTION_MIN, Range.AZIMUTH_CORRECTION_MAX);
        validateRange("Pitch correction", pitchCorrection, Range.PITCH_CORRECTION_MIN, Range.PITCH_CORRECTION_MAX);

        buffer.putShort(Offset.AZIMUTH_CORRECTION, (short) azimuthCorrection);
        buffer.putShort(Offset.PITCH_CORRECTION, (short) pitchCorrection);
        return this;
    }

    // 设置航向参数
    public CommandBuilder setNavigationParameters(int angle, int number) {
        validateRange("Navigation angle", angle, Range.NAVIGATION_ANGLE_MIN, Range.NAVIGATION_ANGLE_MAX);
        validateRange("Navigation number", number, Range.NAVIGATION_NUMBER_MIN, Range.NAVIGATION_NUMBER_MAX);

        buffer.putShort(Offset.NAVIGATION_ANGLE, (short)angle);
        buffer.putShort(Offset.NAVIGATION_NUMBER, (short)number);
        return this;
    }

    // 设置工作状态
    public CommandBuilder setWorkState(boolean isCombat) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_1);
        currentValue &= ~0x0001; // 清除最低位
        currentValue |= isCombat ? ControlWord1.WORK_STATE_CHECK : ControlWord1.WORK_STATE_COMBAT;
        buffer.putShort(Offset.CONTROL_WORD_1, currentValue);
        return this;
    }

    // 设置检查模式
    public CommandBuilder setCheckMode(boolean isStatusCheck) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_1);
        currentValue &= ~0x000E; // 清除b1-b3位
        currentValue |= isStatusCheck? ControlWord1.CHECK_MODE_STATUS : ControlWord1.CHECK_MODE_STANDARD;
        buffer.putShort(Offset.CONTROL_WORD_1, currentValue);
        return this;
    }

    // 设置GD指令
    public CommandBuilder setGDCommand(short command) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_1);
        currentValue &= ~0x0078; // 清除b3-b6位
        currentValue |= command;
        buffer.putShort(Offset.CONTROL_WORD_1, currentValue);
        return this;
    }

    // 设置工作方式
    public CommandBuilder setWorkMode(boolean isAuto) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_1);
        currentValue &= ~0x0300; // 清除b8-b9位
        currentValue |= isAuto ? ControlWord1.WORK_MODE_AUTO : ControlWord1.WORK_MODE_MANUAL;
        buffer.putShort(Offset.CONTROL_WORD_1, currentValue);
        return this;
    }

    // 设置火控状态
    public CommandBuilder setFireControl(boolean isFireOn) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_1);
        currentValue &= ~0x0C00; // 清除b10-b11位
        currentValue |= isFireOn? ControlWord1.FIRE_CTRL_START : ControlWord1.FIRE_CTRL_STOP;
        buffer.putShort(Offset.CONTROL_WORD_1, currentValue);
        return this;
    }

    // 设置伺服开关机状态
    public CommandBuilder setServoControl(boolean isOn) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_1);
        currentValue &= ~0x8000; // 清除b15位
        currentValue |= isOn ? ControlWord1.SERVO_ON : ControlWord1.SERVO_OFF;
        buffer.putShort(Offset.CONTROL_WORD_1, currentValue);
        return this;
    }

    // 设置伺服微调模式:
    public CommandBuilder setServoAdjustMode(short mode) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_2);
        currentValue &= ~0x0007; // 清除b0-b2位
        currentValue |= mode;
        buffer.putShort(Offset.CONTROL_WORD_2, currentValue);
        return this;
    }

    // 设置标定状态
    public CommandBuilder setCalibrationState(short state) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_2);
        currentValue &= ~0x0003; // 清除b0-b1位
        currentValue |= state;
        buffer.putShort(Offset.CONTROL_WORD_2, currentValue);
        return this;
    }

    // 设置跟踪通道
    public CommandBuilder setTrackChannel(boolean isIR) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_3);
        currentValue &= ~0x0003; // 清除b0-b1位
        currentValue |= isIR ? ControlWord3.TRACK_CHANNEL_IR : ControlWord3.TRACK_CHANNEL_TV;
        buffer.putShort(Offset.CONTROL_WORD_3, currentValue);
        return this;
    }

    // TODO:注释处添加“跟踪器”，修改short为boolean，添加判断，为currentValue赋值ControlWord3中值。修改名字为setTrackerWorkingMode,以便与跟踪模式区分
    // 设置跟踪器工作模式
    public CommandBuilder setTrackerWorkingMode(boolean isTracking) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_3);
        currentValue &= ~0x0002; // 清除b1位
        currentValue |= isTracking? ControlWord3.TRACK_WORK_MODE_TRACK : ControlWord3.TRACK_WORK_MODE_WAIT;
        buffer.putShort(Offset.CONTROL_WORD_3, currentValue);
        return this;
    }

    // 设置目标极性
    public CommandBuilder setTargetPolarity(boolean isWhite) {
        return setInfraredCommand(isWhite ?
                ControlWord3.TARGET_POLARITY_WHITE :
                ControlWord3.TARGET_POLARITY_BLACK);
    }

    // 设置跟踪模式
    public CommandBuilder setTrackMode(short mode) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_3);
        currentValue &= ~0x0020; // 清除b5位
        currentValue |= mode;
        buffer.putShort(Offset.CONTROL_WORD_3, currentValue);
        return this;
    }

    // 设置跟踪算法
    public CommandBuilder setTrackAlgorithm(short algorithm) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_3);
        currentValue &= ~0x0080; // 清除b7位
        currentValue |= algorithm;
        buffer.putShort(Offset.CONTROL_WORD_3, currentValue);
        return this;
    }

    // 设置校轴命令
    public CommandBuilder setAxisCommand(short command) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_3);
        currentValue &= ~0x0700; // 清除b8-b10位
        currentValue |= command;
        buffer.putShort(Offset.CONTROL_WORD_3, currentValue);
        return this;
    }

    // 设置校轴开关
    public CommandBuilder setAxisSwitch(boolean isOn) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_3);
        currentValue &= ~0x0800; // 清除b11位
        currentValue |= isOn ? ControlWord3.AXIS_SWITCH_ON : ControlWord3.AXIS_SWITCH_OFF;
        buffer.putShort(Offset.CONTROL_WORD_3, currentValue);
        return this;
    }

    // 设置海天线开关
    public CommandBuilder setSkyLineSwitch(boolean isOn) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_3);
        currentValue &= ~0x2000; // 清除b13位
        currentValue |= isOn ? ControlWord3.SKY_LINE_ON : ControlWord3.SKY_LINE_OFF;
        buffer.putShort(Offset.CONTROL_WORD_3, currentValue);
        return this;
    }

    // 设置字符显示模式
    public CommandBuilder setDisplayMode(short mode) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_3);
        currentValue &= ~0x8000; // 清除b15位
        currentValue |= mode;
        buffer.putShort(Offset.CONTROL_WORD_3, currentValue);
        return this;
    }

    // 设置红外控制命令
    public CommandBuilder setInfraredCommand(short command) {
        // 设置控制字4
        buffer.putShort(Offset.CONTROL_WORD_4, command);
        // 设置控制字5（固定为0x00）
        buffer.putShort(Offset.CONTROL_WORD_5, ControlWord45.CONTROL5_DEFAULT);
        return this;
    }

    // 十字线控制
    public CommandBuilder setCrossHairPosition(boolean isAzimuth, boolean isIncrease) {
        short command = isAzimuth ?
                (isIncrease ? ControlWord45.CMD_CROSS_AZ_INCREASE : ControlWord45.CMD_CROSS_AZ_DECREASE) :
                (isIncrease ? ControlWord45.CMD_CROSS_EL_INCREASE : ControlWord45.CMD_CROSS_EL_DECREASE);
        return setInfraredCommand(command);
    }

    // TODO:检查逻辑
    // 视场切换
    public CommandBuilder switchFieldOfView(short fovCommand) {
        return setInfraredCommand(fovCommand);
    }

    // 变焦控制
    public CommandBuilder setZoom(boolean isStep, boolean isIncrease) {
        short command = isStep ?
                (isIncrease ? ControlWord45.CMD_ZOOM_STEP_INCREASE : ControlWord45.CMD_ZOOM_STEP_DECREASE) :
                (isIncrease ? ControlWord45.CMD_ZOOM_CONT_INCREASE : ControlWord45.CMD_ZOOM_CONT_DECREASE);
        return setInfraredCommand(command);
    }

    // 设置电子变倍
    public CommandBuilder setElectronicZoom(boolean isOn) {
        buffer.putShort(Offset.CONTROL_WORD_4, ControlWord45.CMD_ZOOM_STOP);
        buffer.putShort(Offset.CONTROL_WORD_5,
                isOn ? ControlWord45.CONTROL5_ZOOM_ON : ControlWord45.CONTROL5_ZOOM_OFF);
        return this;
    }

    // 红外电源控制
    public CommandBuilder setInfraredPower(boolean isOn) {
        buffer.putShort(Offset.CONTROL_WORD_4, ControlWord45.CMD_IR_POWER);
        buffer.putShort(Offset.CONTROL_WORD_5,
                isOn ? ControlWord45.CONTROL5_POWER_ON : ControlWord45.CONTROL5_POWER_OFF);
        return this;
    }

    // 便捷方法：无动作
    public CommandBuilder setNoAction() {
        return setInfraredCommand(ControlWord45.CMD_NO_ACTION);
    }

    // 便捷方法：启动自检
    public CommandBuilder startSelfCheck() {
        return setInfraredCommand(ControlWord45.CMD_START_SELF_CHECK);
    }

    // 便捷方法：设置极性
    public CommandBuilder setPolarityMode(boolean isWhiteHot) {
        return setInfraredCommand(isWhiteHot ?
                ControlWord45.CMD_POLARITY_WHITE_HOT :
                ControlWord45.CMD_POLARITY_BLACK_HOT);
    }

    // 便捷方法：调焦控制
    public CommandBuilder setFocus(boolean isIncrease) {
        return setInfraredCommand(isIncrease ?
                ControlWord45.CMD_FOCUS_INCREASE :
                ControlWord45.CMD_FOCUS_DECREASE);
    }

    // 便捷方法：自动调焦
    public CommandBuilder setAutoFocus() {
        return setInfraredCommand(ControlWord45.CMD_AUTO_FOCUS);
    }

    // 便捷方法：自动控制增益和亮度
    public CommandBuilder setAutoGainAndBrightness() {
        return setInfraredCommand(ControlWord45.CMD_AUTO_GAIN_BRIGHT);
    }

    // 便捷方法：对比度控制
    public CommandBuilder setContrast(boolean isIncrease) {
        return setInfraredCommand(isIncrease ?
                ControlWord45.CMD_CONTRAST_INCREASE :
                ControlWord45.CMD_CONTRAST_DECREASE);
    }

    // 便捷方法：增加亮度
    public CommandBuilder increaseBrightness() {
        return setInfraredCommand(ControlWord45.CMD_BRIGHTNESS_INCREASE);
    }
    // TODO：添加便携方法：减小亮度
    // 便捷方法：减小亮度
    public CommandBuilder decreaseBrightness() {
        return setInfraredCommand(ControlWord45.CMD_BRIGHTNESS_DECREASE);
    }

    // 设置电视控制命令
    public CommandBuilder setTVCommand(short command) {
        buffer.putShort(Offset.CONTROL_WORD_6, command);
        return this;
    }

    // 视场/焦距控制
    public CommandBuilder setFieldControl(boolean isIncrease, boolean isContinuous) {
        if (isContinuous) {
            return setTVCommand(isIncrease ? ControlWord6.CMD_FIELD_INCREASE : ControlWord6.CMD_FIELD_DECREASE);
        } else {
            return setTVCommand(isIncrease ? ControlWord6.CMD_LARGE_FIELD : ControlWord6.CMD_SMALL_FIELD);
        }
    }

    // 焦距控制
    public CommandBuilder setFocusControl(boolean isIncrease) {
        return setTVCommand(isIncrease ? ControlWord6.CMD_FOCUS_INCREASE : ControlWord6.CMD_FOCUS_DECREASE);
    }

    // 光谱模式切换
    public CommandBuilder setSpectralMode(boolean isNearIR) {
        return setTVCommand(isNearIR ? ControlWord6.CMD_NEAR_IR : ControlWord6.CMD_VISIBLE_LIGHT);
    }

    // 增益控制
    public CommandBuilder setGainControl(boolean isIncrease) {
        return setTVCommand(isIncrease ? ControlWord6.CMD_GAIN_INCREASE : ControlWord6.CMD_GAIN_DECREASE);
    }

    // 亮度控制
    public CommandBuilder setBrightnessControl(boolean isIncrease) {
        return setTVCommand(isIncrease ? ControlWord6.CMD_BRIGHT_INCREASE : ControlWord6.CMD_BRIGHT_DECREASE);
    }

    // 测光区域设置
    public CommandBuilder setMeteringArea(short area) {
        return setTVCommand(area);
    }

    // 十字线控制
    public CommandBuilder setCrossHairTV(boolean isOn) {
        return setTVCommand(isOn ? ControlWord6.CMD_CROSS_ON : ControlWord6.CMD_CROSS_OFF);
    }

    // 十字线位置调整
    public CommandBuilder adjustCrossHairPosition(boolean isXAxis, boolean isIncrease) {
        short command = isXAxis ?
                (isIncrease ? ControlWord6.CMD_CROSS_X_INCREASE : ControlWord6.CMD_CROSS_X_DECREASE) :
                (isIncrease ? ControlWord6.CMD_CROSS_Y_INCREASE : ControlWord6.CMD_CROSS_Y_DECREASE);
        return setTVCommand(command);
    }

    // 保存设置
    public CommandBuilder saveSettings() {
        return setTVCommand(ControlWord6.CMD_SAVE_SETTINGS);
    }

    // 设置激光加电状态
    public CommandBuilder setLaserPower(boolean isOn) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_7);
        currentValue &= ~ControlWord7.MASK_POWER;
        currentValue |= isOn ? ControlWord7.LASER_POWER_ON : ControlWord7.LASER_POWER_OFF;
        buffer.putShort(Offset.CONTROL_WORD_7, currentValue);
        return this;
    }

    // 设置激光先导距离有效性
    public CommandBuilder setLaserGuide(boolean isValid) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_7);
        currentValue &= ~ControlWord7.MASK_GUIDE;
        currentValue |= isValid ? ControlWord7.LASER_GUIDE_VALID : ControlWord7.LASER_GUIDE_INVALID;
        buffer.putShort(Offset.CONTROL_WORD_7, currentValue);
        return this;
    }

    // 设置激光能量
    public CommandBuilder setLaserEnergy(short energyMode) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_7);
        currentValue &= ~ControlWord7.MASK_ENERGY;
        currentValue |= energyMode;
        buffer.putShort(Offset.CONTROL_WORD_7, currentValue);
        return this;
    }

    // 设置激光测距状态
    public CommandBuilder setLaserControl(boolean isStart) {
        short currentValue = buffer.getShort(Offset.CONTROL_WORD_7);
        currentValue &= ~ControlWord7.MASK_RANGING;
        currentValue |= isStart ? ControlWord7.LASER_RANGING_START : ControlWord7.LASER_RANGING_STOP;
        buffer.putShort(Offset.CONTROL_WORD_7, currentValue);
        return this;
    }

    // 构建最终命令
    public byte[] build() {
        // 计算校验和
        byte checksum = calculateChecksum(buffer.array());
        buffer.put(Offset.CHECKSUM, checksum);
        return buffer.array();
    }

    private void validateRange(String paramName, int value, int min, int max) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                    String.format("%s must be between %d and %d", paramName, min, max));
        }
    }

    private byte calculateChecksum(byte[] data) {
        byte sum = 0;
        for (int i = 0; i < data.length - 1; i++) {
            sum ^= data[i];  // 异或校验
        }
        return sum;
    }
} 