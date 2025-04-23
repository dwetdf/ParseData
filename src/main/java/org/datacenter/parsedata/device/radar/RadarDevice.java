package org.datacenter.parsedata.device.radar;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.AbstractDevice;
import org.datacenter.parsedata.device.DeviceType;

import org.datacenter.parsedata.device.radar.parser.Protocol1RadarDataParser;
import org.datacenter.parsedata.device.radar.parser.Protocol2RadarDataParser;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.datacenter.parsedata.udp.UdpData;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.Socket;
import java.io.OutputStream;
import java.io.IOException;
import lombok.Getter;
import org.datacenter.parsedata.device.radar.control.ControlRader1;
import org.datacenter.parsedata.util.ResponseDTO;
import org.datacenter.parsedata.util.common.SystemErrorCode;
import java.net.DatagramSocket;
import java.net.DatagramPacket;
import java.net.InetAddress;
import org.datacenter.parsedata.device.radar.data.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

@Slf4j
public class RadarDevice extends AbstractDevice {
    private final String protocolType;
    private final DataForwardStrategy dataForwardStrategy;
    private final ControlRader1 controlRader;
    private byte[] data; // 添加字段存储最新数据
    
    public RadarDevice(String deviceId, String deviceName, String ipAddress, int port, 
                      String protocolType, DataForwardStrategy dataForwardStrategy) {
        super(deviceId, deviceName, DeviceType.RADAR, ipAddress, port, protocolType);
        this.protocolType = protocolType;
        this.dataForwardStrategy = dataForwardStrategy;
        this.controlRader = new ControlRader1();
    }

    public String getProtocolType() {
        return protocolType;
    }

    @Override
    public void handleData(UdpData data, String deviceId) {
        // 为了向后兼容，保留这个方法
        handleData(data.getBytes(), deviceId);
    }

    public void handleData(byte[] data, String deviceId) {
        try {
            if (data == null || data.length == 0) {
                log.error("Received empty data for device {}", deviceId);
                return;
            }

            log.debug("Processing data for device {} with protocol {}, data length: {}", 
                deviceId, protocolType, data.length);
            log.debug("Header bytes: [0]={}, [1]={}", 
                String.format("0x%02X", data[0] & 0xFF),
                String.format("0x%02X", data[1] & 0xFF));

            // 检查数据格式是否匹配协议类型
            if (!isValidHeader(data, deviceId)) {
                return; // 如果头部无效，直接返回
            }

            this.data = data; // 在处理数据时保存最新数据
            RadarData radarData = parseData(data);
            if (radarData != null) {
                radarData.setDeviceId(deviceId);
                radarData.setProtocolType(protocolType);
                log.debug("Successfully parsed data for device {}: target count={}", 
                    deviceId, 
                    radarData.getTargets() != null ? radarData.getTargets().size() : 0);
                
                ObjectNode jsonData = RadarDataWrapper.wrapRadarData(radarData);
                if (jsonData != null) {
                    dataForwardStrategy.forward(jsonData);
                } else {
                    log.error("Failed to wrap radar data to JSON for device {}", deviceId);
                }
            } else {
                log.error("Failed to parse data for device {} with protocol {}", deviceId, protocolType);
            }
        } catch (Exception e) {
            log.error("Error handling data for device {} with protocol {}: {}", 
                deviceId, protocolType, e.getMessage(), e);
        }
    }

    private boolean isValidHeader(byte[] data, String deviceId) {
        if ("Protocol1".equals(protocolType)) {
            if (data.length < 2 || !checkProtocol1Header(data)) {
                log.error("Invalid Protocol1 data format for device {}, expected header: 0x55AA, got: 0x{}{}", 
                    deviceId,
                    String.format("%02X", data[0] & 0xFF),
                    String.format("%02X", data[1] & 0xFF));
                return false;
            }
            log.debug("Protocol1 header check passed for device {}", deviceId);
        } else if ("Protocol2".equals(protocolType)) {
            if (data.length < 2 || !checkProtocol2Header(data)) {
                log.error("Invalid Protocol2 data format for device {}, expected header: 0xAA55, got: 0x{}{}", 
                    deviceId,
                    String.format("%02X", data[0] & 0xFF),
                    String.format("%02X", data[1] & 0xFF));
                return false;
            }
            log.debug("Protocol2 header check passed for device {}", deviceId);
        }
        return true;
    }

    private boolean checkProtocol1Header(byte[] data) {
        return (data[0] & 0xFF) == 0xAA && (data[1] & 0xFF) == 0x55;
    }

    private boolean checkProtocol2Header(byte[] data) {
        return (data[0] & 0xFF) == 0x55 && (data[1] & 0xFF) == 0xAA;
    }

    private RadarData parseData(byte[] data) {
        RadarDataParserStrategy parser;
        
        try {
            switch (protocolType) {
                case "Protocol1":
                    parser = new Protocol1RadarDataParser();
                    log.info("data: {}", data);
                    log.info("parser: {}", parser.parseData(data));
                    log.info("Using Protocol1 parser for device {}", getDeviceId());
                    break;
                case "Protocol2":
                    parser = new Protocol2RadarDataParser();
                    log.debug("Using Protocol2 parser for device {}", getDeviceId());
                    break;
                default:
                    log.error("Unsupported protocol type: {}", protocolType);
                    return null;
            }
            
            return parser.parseData(data);
            
        } catch (Exception e) {
            log.error("Error parsing data for device {} with protocol {}: {}", 
                getDeviceId(), protocolType, e.getMessage(), e);
            return null;
        }
    }

    @Override
    public void connect() {
        // UDP 不需要连接逻辑，记录信息
        log.info("RadarDevice {} is ready to receive UDP data at {}:{}", getDeviceId(), getIpAddress(), getPort());
    }

    @Override
    public void disconnect() {
        // Remove TCP disconnect logic since we're using UDP
        log.info("UDP connection doesn't need explicit disconnection for radar device {}", getDeviceId());
    }

    @Override
    public boolean checkConnection() {
        log.info("Checking connection for RadarDevice {}", getDeviceId());
        return true; // UDP is connectionless
    }

    //  sending logic with UDP
    private void sendCommand(byte[] command) throws IOException {
        try {
            // Create a new DatagramSocket for sending
            DatagramSocket socket = new DatagramSocket();
            DatagramPacket packet = new DatagramPacket(
                command, 
                command.length, 
                InetAddress.getByName(getIpAddress()), 
                7000
            );
            
            // Log command details
            StringBuilder hexDump = new StringBuilder();
            hexDump.append("\nSending UDP command to radar device ").append(getDeviceId()).append(":\n");
            for (int i = 0; i < command.length; i++) {
                if (i > 0 && i % 16 == 0) {
                    hexDump.append("\n");
                }
                hexDump.append(String.format("%02X ", command[i]));
            }
            log.info(hexDump.toString());
            
            // Send the command
            socket.send(packet);
            socket.close();
        } catch (IOException e) {
            throw new IOException("Failed to send UDP command: " + e.getMessage(), e);
        }
    }
    public ResponseDTO getTarget() {
        try {
            RadarData radarData = parseData(data);
            if (radarData == null) {
                return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "No radar data available");
            }

            ObjectNode jsonData = RadarDataWrapper.wrapRadarData(radarData);
            JsonNode targetsNode = jsonData.get("targets");
            
            if (targetsNode == null) {
                return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "No targets data available");
            }

            return ResponseDTO.ok(targetsNode.toString());  // 返回targets数据
        } catch (Exception e) {
            log.error("Error extracting targets from radar data", e);
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "Failed to extract targets");
        }
    }
    /**
     * 设置待机模式
     */
    public ResponseDTO setStandbyMode() {
        try {
            byte[] command = controlRader.generateStandbyModeCommand();
            sendCommand(command);
            return ResponseDTO.ok();
        } catch (Exception e) {
            log.error("Failed to set standby mode for device {}: {}", 
                     getDeviceId(), e.getMessage(), e);
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "设置待机模式失败");
        }
    }

    /**
     * 设置搜索模式
     */
    public ResponseDTO setSearchMode(
            byte radarCount,
            byte[] radarIds,
            byte[] frequencies,
            byte[] controls,
            double detectionRange,                 // 新增：雷达侦测里程(km)
            int[] heightLimitsLowNear,          // 新增：高度下限数组（距离小于3km）
            int[] heightLimitsLowFar,           // 新增：高度下限数组（距离大于3km）
            int[] heightLimitsHigh,             // 新增：高度上限数组
            double[] speedLimitsHigh,           // 新增：速度上限数组(m/s)
            double[] speedLimitsLow,            // 新增：速度下限数组(m/s)
            int[] distanceLimitsHigh,           // 新增：距离上限数组
            int[] distanceLimitsLow,            // 新增：距离下限数组
            double[] azimuthOffsets,            // 新增：方位补偿数组
            double[] pitchOffsets,              // 新增：俯仰补偿数组
            double[] distanceOffsets,           // 新增：距离补偿数组
            double[] longitudes,
            double[] latitudes,
            double[] altitudes,
            double[] installPitchAngles,        // 新增：阵面安装仰角数组
            double[] installRollAngles,         // 新增：阵面安装横滚角数组
            double northCalibrationAngle        // 新增：校北角
    ) {
        try {
            // 参数验证
            if (radarCount > 0 && radarCount <= 4) {
                if (radarIds.length != radarCount || frequencies.length != radarCount || 
                    controls.length != radarCount || longitudes.length != radarCount ||
                    latitudes.length != radarCount || altitudes.length != radarCount ||
                    heightLimitsLowNear.length != radarCount || heightLimitsLowFar.length != radarCount ||
                    heightLimitsHigh.length != radarCount || speedLimitsHigh.length != radarCount ||
                    speedLimitsLow.length != radarCount || distanceLimitsHigh.length != radarCount ||
                    distanceLimitsLow.length != radarCount || azimuthOffsets.length != radarCount ||
                    pitchOffsets.length != radarCount || distanceOffsets.length != radarCount ||
                    installPitchAngles.length != radarCount || installRollAngles.length != radarCount) {
                    return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "参数数组长度与雷达数量不匹配");
                }
            } else {
                return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "雷达数量必须在1-4之间");
            }

            // 调用新版本的generateSearchModeCommand方法
            byte[] command = controlRader.generateSearchModeCommand(
                radarCount, radarIds, frequencies, controls,
                detectionRange,
                heightLimitsLowNear, heightLimitsLowFar, heightLimitsHigh,
                speedLimitsHigh, speedLimitsLow,
                distanceLimitsHigh, distanceLimitsLow,
                azimuthOffsets, pitchOffsets, distanceOffsets,
                longitudes, latitudes, altitudes,
                installPitchAngles, installRollAngles,
                northCalibrationAngle
            );
            
            sendCommand(command);
            log.info("设置搜索模式命令已发送, 雷达数量: {}, 雷达ID: {}", radarCount, radarIds);
            return ResponseDTO.ok();
        } catch (Exception e) {
            log.error("Failed to set search mode for device {}: {}", 
                     getDeviceId(), e.getMessage(), e);
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "设置搜索模式失败: " + e.getMessage());
        }
    }

    /**
     * 进入跟踪模式
     */
    public ResponseDTO enterTrackMode(byte radarId, short targetId, 
                                    float distance, float azimuth, 
                                    float pitch, float height, float velocity) {
        try {
            ControlRader1.TrackTarget target = new ControlRader1.TrackTarget(
                radarId, targetId, distance, azimuth, pitch, height, velocity
            );
            byte[] command = controlRader.generateEnterTrackCommand(
                target.getRadarId(),
                target.getTargetId(),
                target.getDistance(),
                target.getAzimuth(),
                target.getPitch(),
                target.getHeight(),
                target.getVelocity()
            );
            sendCommand(command);
            return ResponseDTO.ok();
        } catch (Exception e) {
            log.error("Failed to enter track mode for device {}: {}", 
                     getDeviceId(), e.getMessage(), e);
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "进入跟踪模式失败");
        }
    }

    /**
     * 进入跟踪模式（从探测目标）
     */
    public ResponseDTO enterTrackMode(byte radarId, RadarTarget target) {
        try {
            log.debug("Entering track mode for radar {} target {}, distance={}, azimuth={}, pitch={}, height={}, velocity={}", 
                     radarId, target.getTargetId(), target.getRange(), target.getAzimuth2(), 
                     target.getPitch(), target.getAltitude(), target.getSpeed());

            ControlRader1.TrackTarget trackTarget = 
                ControlRader1.TrackTarget.fromRadarTarget(radarId, target);
            
            byte[] command = controlRader.generateEnterTrackCommand(
                trackTarget.getRadarId(),
                trackTarget.getTargetId(),
                trackTarget.getDistance(),  // 距离
                trackTarget.getAzimuth(),   // 方位角
                trackTarget.getPitch(),     // 俯仰角
                trackTarget.getHeight(),    // 高度
                trackTarget.getVelocity()   // 速度
            );
            sendCommand(command);
            return ResponseDTO.ok();
        } catch (Exception e) {
            log.error("Failed to enter track mode for device {} target {}: {}", 
                     getDeviceId(), target.getTargetId(), e.getMessage(), e);
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "进入跟踪模式失败");
        }
    }

    /**
     * 退出跟踪模式
     */
    public ResponseDTO exitTrackMode(byte radarId, short targetId) {
        try {
            log.debug("Exiting track mode for radar {} target {}", radarId, targetId);
            byte[] command = controlRader.generateExitTrackCommand(radarId, targetId);
            sendCommand(command);
            return ResponseDTO.ok();
        } catch (Exception e) {
            log.error("Failed to exit track mode for device {}: {}", 
                     getDeviceId(), e.getMessage(), e);
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "退出跟踪模式失败");
        }
    }

    private String bytesToHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString();
    }

    // 辅助方法：将字节数组转换为十六进制字符串

}