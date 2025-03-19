package org.datacenter.parsedata.device.radar;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.radar.data.RadarTarget;

@Slf4j
public class RadarDataWrapper {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static ObjectNode wrapRadarData(RadarData radarData) {
        if (radarData == null) {
            return null;
        }

        try {
            ObjectNode root = objectMapper.createObjectNode();
            
            // 基本信息
            root.put("type", "RADAR");
            root.put("deviceId", radarData.getDeviceId());
            root.put("timestamp", radarData.getTimestamp().toString());
            root.put("protocolType", radarData.getProtocolType());
            
            // Protocol1 特有字段
            if ("Protocol1".equals(radarData.getProtocolType())) {
                root.put("frameCount", radarData.getFrameCount());
                root.put("searchDirection", radarData.getSearchDirection());
                root.put("searchCycle", radarData.getSearchCycle());
                root.put("pulseGroupNumber", radarData.getPulseGroupNumber());
            }
            
            // 目标数据
            var targetsArray = objectMapper.createArrayNode();
            if (radarData.getTargets() != null) {
                for (RadarTarget target : radarData.getTargets()) {
                    ObjectNode targetNode = objectMapper.createObjectNode();
                    
                    // 通用目标信息
                    targetNode.put("targetId", target.getTargetId());
                    targetNode.put("snr", target.getSnr());
                    targetNode.put("range", target.getRange());
                    targetNode.put("speed", target.getSpeed());
                    targetNode.put("altitude", target.getAltitude());
                    targetNode.put("targetLat", target.getTargetLat());
                    targetNode.put("targetLon", target.getTargetLon());
                    targetNode.put("createTime", target.getCreateTime().toString());
                    
                    // Protocol1 特有的目标信息
                    if ("Protocol1".equals(radarData.getProtocolType())) {
                        targetNode.put("isDelete", target.getIsDelete());
                        targetNode.put("targetType", target.getTargetType());
                        targetNode.put("selectionFlag", target.getSelectionFlag());
                        targetNode.put("azimuth2", target.getAzimuth2());
                        targetNode.put("pitch", target.getPitch());
                        targetNode.put("xSpeed", target.getXSpeed());
                        targetNode.put("ySpeed", target.getYSpeed());
                        targetNode.put("zSpeed", target.getZSpeed());
                    }
                    
                    targetsArray.add(targetNode);
                }
            }
            root.set("targets", targetsArray);
            
            // 统计信息
            root.put("totalTargetCount", radarData.getTotalTargetCount());
            root.put("validTargetCount", radarData.getValidTargetCount());
            root.put("isActive", radarData.isActive());
            
            return root;
            
        } catch (Exception e) {
            log.error("Error wrapping radar data: {}", e.getMessage(), e);
            return null;
        }
    }
} 