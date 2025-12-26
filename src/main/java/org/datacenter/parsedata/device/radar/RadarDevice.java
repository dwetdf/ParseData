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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
public class RadarDevice extends AbstractDevice {
    private final String protocolType;
    private final DataForwardStrategy dataForwardStrategy;
    private final ControlRader1 controlRader;
    private byte[] data; // 添加字段存储最新数据

    // 性能优化：预分配缓存对象，减少GC压力
    private volatile long lastProcessTime = 0;
    private static final long MIN_PROCESS_INTERVAL = 10; // 最小处理间隔(ms)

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
                return; // 快速失败，减少日志输出
            }

            // 性能优化：限制处理频率，避免过度消耗CPU
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastProcessTime < MIN_PROCESS_INTERVAL) {
                return; // 跳过过于频繁的数据包
            }
            lastProcessTime = currentTime;

            // 检查数据格式是否匹配协议类型
            if (!isValidHeader(data, deviceId)) {
                return; // 如果头部无效，直接返回
            }

            this.data = data; // 在处理数据时保存最新数据
            RadarData radarData = parseData(data);
            if (radarData != null) {
                radarData.setDeviceId(deviceId);
                radarData.setProtocolType(protocolType);
                // 移除高频日志以提升性能
                // log.debug("Successfully parsed data for device {}: target count={}", deviceId, radarData.getTargets() != null ? radarData.getTargets().size() : 0);

                ObjectNode jsonData = RadarDataWrapper.wrapRadarData(radarData);
                if (jsonData != null) {
                    dataForwardStrategy.forward(jsonData);
                }
                // 只在真正出错时记录错误日志
            }
        } catch (Exception e) {
            log.error("Error handling data for device {} with protocol {}: {}",
                deviceId, protocolType, e.getMessage(), e);
        }
    }

    private boolean isValidHeader(byte[] data, String deviceId) {
        // 快速长度检查
        if (data.length < 4) return false;

        // 直接进行头部检查，避免字符串比较
        switch (protocolType) {
            case "Protocol1":
                return checkProtocol1Header(data);
            case "Protocol2":
                return checkProtocol2Header(data);
            default:
                return false;
        }
    }

    private boolean checkProtocol1Header(byte[] data) {
        return (data[0] & 0xFF) == 0xAA && (data[1] & 0xFF) == 0x55;
    }

    private boolean checkProtocol2Header(byte[] data) {
        return (data[0] & 0xFF) == 0x55 && (data[1] & 0xFF) == 0xAA;
    }

    // 预先创建解析器实例，避免重复创建
    private final RadarDataParserStrategy parser1 = new Protocol1RadarDataParser();
    private final RadarDataParserStrategy parser2 = new Protocol2RadarDataParser();

    private RadarData parseData(byte[] data) {
        try {
            // 使用预创建的解析器实例
            RadarDataParserStrategy parser = "Protocol1".equals(protocolType) ? parser1 : parser2;
            return parser.parseData(data);
        } catch (Exception e) {
            // 只在严重异常情况下记录日志
            log.error("Error parsing data for device {}: {}", getDeviceId(), e.getMessage());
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
            log.info("radar data: {}", targetsNode);
            if (targetsNode == null) {
                return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "No targets data available");
            }
            String timestamp1 = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
            log.info("Forwarding radar data at timestamp: {} for device {}", timestamp1, deviceId);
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
            byte radarCount,                    // 1.雷达前端数目(1-4)
            byte[] radarIds,                    // 2.雷达前端ID数组
            byte[] frequencies,                 // 3.频点数组
            byte[] controls,                    // 4.收发控制数组(1:收发同时工作, 2:只收工作, 3:只发工作)
            double detectionRange,                 // 5.雷达侦测里程(km)
            short heightLimitsLowNear,          // 6.高度下限（距离小于3km）
            short heightLimitsLowFar,           // 7.高度下限（距离大于3km）
            short heightLimitsHigh,             // 8.高度上限
            short speedLimitsHigh,           // 9.速度上限(m/s)
            short speedLimitsLow,            // 10.速度下限(m/s)
            short distanceLimitsHigh,           // 11.距离上限
            short distanceLimitsLow,            // 12.距离下限
            short[] azimuthOffsets,            // 13.方位补偿数组
            short[] pitchOffsets,              // 14.俯仰补偿数组
            short[] distanceOffsets,           // 15.距离补偿数组
            double[] longitudes,                // 16.经度数组
            double[] latitudes,                 // 17.纬度数组
            double[] altitudes,                 // 18.高度数组
            short[] installPitchAngles,        // 19.阵面安装仰角数组
            short[] installRollAngles,         // 20.阵面安装横滚角数组
            short[] installAngles,             // 21.阵面方位架设角数组
            double northCalibrationAngle        // 21.校北角
    ) {
        try {
            byte range = 0x11;
            if(detectionRange==7.5){
                range = 0x11;
            } else if (detectionRange==15.0) {
                range = 0x22;
            }
            // 调用新版本的generateSearchModeCommand方法
            byte[] command = controlRader.generateSearchModeCommand(
                radarCount, radarIds, frequencies, controls,
                range,
                heightLimitsLowNear, heightLimitsLowFar, heightLimitsHigh,
                speedLimitsHigh, speedLimitsLow,
                distanceLimitsHigh, distanceLimitsLow,
                azimuthOffsets, pitchOffsets, distanceOffsets,
                longitudes, latitudes, altitudes,
                installPitchAngles, installRollAngles,installAngles,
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
    public ResponseDTO exitTrackMode(byte radarId, short targetId,
                                     float distance, float azimuth,
                                     float pitch, float height, float velocity) {
        try {
            ControlRader1.TrackTarget target = new ControlRader1.TrackTarget(
                    radarId, targetId, distance, azimuth, pitch, height, velocity
            );
            byte[] command = controlRader.generateExitTrackCommand(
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
