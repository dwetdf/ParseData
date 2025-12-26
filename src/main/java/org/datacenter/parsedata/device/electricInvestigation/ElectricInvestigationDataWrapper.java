package org.datacenter.parsedata.device.electricInvestigation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;

@Slf4j
public class ElectricInvestigationDataWrapper {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static ObjectNode wrapUavData(JsonNode data) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("type", "ELECTRIC_UAV");
            root.put("UAVtype", data.path("type").asText());  // 添加类型标识
            root.put("deviceId", data.path("id").asText());
            root.put("timestamp", LocalDateTime.now().toString());
            
            // 基本信息
            root.put("model", data.path("model").asText());
            root.put("freq", data.path("freq").asText());
            root.put("protocol", data.path("protocol").asText());
            root.put("threat", data.path("threat").asText());
            root.put("detectTime", data.path("detectTime").asText());
            root.put("seenTimes", data.path("seeTimes").asText());
            // Extract only name fields from sharedNames array
            // if (data.has("sharedNames") && data.path("sharedNames").isArray()) {
            //     root.set("sharedNames", data.path("sharedNames"));
            // }

//            root.put("name", data.path("name").asText());
//            root.put("lat", data.path("lat").asText());
//            root.put("lon", data.path("lon").asText());
//            root.put("altitude", data.path("alt").asDouble());
//            root.put("speed", data.path("speed").asText());
//            root.put("azimuth", data.path("azimuth").asDouble());
//            root.put("distance", data.path("distance").asDouble());
//            root.put("pitchAngle", data.path("pitchAngle").asDouble());
//            root.put("threadLevel", data.path("threadLevel").asText());
//            root.put("color", data.path("color").asText());
            
            // 轨迹信息
            if (data.has("path")) {
                root.set("path", data.get("path"));
            }

            return root;
        } catch (Exception e) {
            log.error("Error wrapping UAV data: {}", e.getMessage(), e);
            return null;
        }
    }
}