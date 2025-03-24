package org.datacenter.parsedata.device.photoelectric;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
/**
 * @author : [dou427]
 * @description : 光电设备数据封装
 */
@Slf4j
public class PhotoelectricDataWrapper {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    // RTSP流数据封装
    public static ObjectNode wrapRtspData(PhotoelectricData data) {
        ObjectNode root = objectMapper.createObjectNode();
        try {
            // 基本信息
            root.put("type", "PE_RTSP");
            // 确保使用正确的设备ID
            String deviceId = data.getDeviceId();
            if (deviceId == null || deviceId.isEmpty()) {
                log.warn("Empty deviceId in RTSP data");
                return null;
            }
            root.put("deviceId", deviceId);
            root.put("timestamp", data.getTimestamp().toString());
            
            // 视频流信息
            root.put("visibleLightUrl", data.getVisibleLightUrl());
            root.put("visibleLightStatus", data.isVisibleLightStatus());
            root.put("resolution", data.getResolution());
            root.put("fps", data.getFps());
            root.put("codec", data.getCodec());
            root.put("frameCount", data.getVisibleLightFrameCount());

            return root;
        } catch (Exception e) {
            log.error("Error wrapping RTSP data for device {}: {}", 
                data.getDeviceId(), e.getMessage());
            return null;
        }
    }



    // 设备状态数据封装
    public static ObjectNode wrapDeviceStatusData(PhotoelectricData data) {
        ObjectNode root = objectMapper.createObjectNode();
        try {
            // 基本信息
            root.put("type", "PE_UDP");
            // 确保使用正确的设备ID
            String deviceId = data.getDeviceId();
            if (deviceId == null || deviceId.isEmpty()) {
                log.warn("Empty deviceId in device status data");
                return null;
            }
            root.put("deviceId", deviceId);
            root.put("timestamp", data.getTimestamp().toString());
            
            // 测量数据
            ObjectNode measurementNode = objectMapper.createObjectNode();
            measurementNode.put("laserDistance", data.getLaserDistance());
            measurementNode.put("azimuthAngle", data.getAzimuthAngle());
            measurementNode.put("pitchAngle", data.getPitchAngle());
            measurementNode.put("azimuthSpeed", data.getAzimuthSpeed());
            measurementNode.put("pitchSpeed", data.getPitchSpeed());
            measurementNode.put("azimuthError", data.getAzimuthError());
            measurementNode.put("pitchError", data.getPitchError());
            measurementNode.put("laserEnergy", data.getLaserEnergy());
            root.set("measurement", measurementNode);
            
            // 设备状态
            ObjectNode statusNode = objectMapper.createObjectNode();
            statusNode.put("isAutoMode", data.isAutoMode());
            statusNode.put("trackingStatus", data.getTrackingStatus());
            statusNode.put("trackingChannel", data.getTrackingChannel());
            statusNode.put("servoPowerStatus", data.isServoPowerStatus());
            statusNode.put("servoReadyStatus", data.isServoReadyStatus());
            statusNode.put("isCorrelation", data.getIsCorrelation());
            statusNode.put("isPolarityBlack", data.getIsPolarityBlack());
            statusNode.put("serverPowerStatus", data.getServerPowerStatus());
            root.set("status", statusNode);

            return root;
        } catch (Exception e) {
            log.error("Error wrapping device status data for device {}: {}", 
                data.getDeviceId(), e.getMessage());
            return null;
        }
    }

    // 命令响应数据封装
    public static ObjectNode wrapCommandResponse(PhotoelectricData data) {
        ObjectNode root = objectMapper.createObjectNode();
        try {
            root.put("type", "PE_COMMAND_RESPONSE");
            // 确保使用正确的设备ID
            String deviceId = data.getDeviceId();
            if (deviceId == null || deviceId.isEmpty()) {
                log.warn("Empty deviceId in command response data");
                return null;
            }
            root.put("deviceId", deviceId);
            root.put("timestamp", data.getTimestamp().toString());
            
            ObjectNode responseNode = objectMapper.createObjectNode();
            responseNode.put("success", data.isCommandExecuteStatus());
            responseNode.put("message", data.getCommandResponseMessage());
            root.set("response", responseNode);

            return root;
        } catch (Exception e) {
            log.error("Error wrapping command response data for device {}: {}", 
                data.getDeviceId(), e.getMessage());
            return null;
        }
    }
} 