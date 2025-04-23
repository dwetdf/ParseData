package org.datacenter.parsedata.service.strategy.impl;

import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricData;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.springframework.stereotype.Component;
import org.datacenter.parsedata.device.electricInvestigation.ElectricInvestigationData;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.datacenter.parsedata.service.websocket.DataForwardWebSocketHandler;
import lombok.RequiredArgsConstructor;
/**
 * @author : [dou427]
 * @description : 数据转发逻辑
 */

@Slf4j
@Component("defaultDataForwardStrategy")
@RequiredArgsConstructor
public class DefaultDataForwardStrategy implements DataForwardStrategy {
    
    private final DataForwardWebSocketHandler dataForwardWebSocketHandler;
    private final ObjectMapper objectMapper;  // 用于JSON序列化

    @Override
    public void forward(Object data) {
        if (data instanceof ObjectNode jsonNode) {
            try {
                String message = objectMapper.writeValueAsString(jsonNode);
                String dataType = jsonNode.path("type").asText();
                
                switch (dataType) {
                    case "PE_UDP" -> {
//                        log.info("Forward photoelectric UDP data: {}", jsonNode);
                        dataForwardWebSocketHandler.broadcast(message);
                    }
                    case "PE_RTSP" -> {
                //        log.info("Forward photoelectric RTSP data: {}", jsonNode);
                        dataForwardWebSocketHandler.broadcast(message);
                    }
                    case "PANORAMIC_FRAME" -> {
//                        log.info("Forward panoramic camera frame: {}", jsonNode);
                        dataForwardWebSocketHandler.broadcast(message);
                    }
                    case "PANORAMIC_CAMERA" -> {
//                        log.info("Forward panoramic camera data: {}", jsonNode);
                        dataForwardWebSocketHandler.broadcast(message);
                    }
                    case "RADAR" -> {
                        //log.info("Forward radar data: {}", jsonNode);
                        dataForwardWebSocketHandler.broadcast(message);
                    }
                    case "ELECTRIC_UAV" -> {
//                        log.info("Forward electric investigation UAV data: {}", jsonNode);
                        dataForwardWebSocketHandler.broadcast(message);
                    }
                    default -> log.warn("Unknown JSON data type: {}", dataType);
                }
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize data: {}", e.getMessage());
            }
        } else if (data instanceof PhotoelectricData photoelectricData) {
            // 兼容处理未封装的PhotoelectricData
            log.info("Forward legacy photoelectric data: {}", photoelectricData);
            // 可以在这里添加旧数据的处理逻辑
        } else if (data instanceof ElectricInvestigationData electricData) {
            // 兼容处理未封装的电侦数据
            log.info("Forward legacy electric investigation data: {}", electricData);
        } else {
            log.warn("Unsupported data type: {}", data.getClass().getName());
        }
    }
}