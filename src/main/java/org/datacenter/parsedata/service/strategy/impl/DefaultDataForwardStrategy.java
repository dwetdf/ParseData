package org.datacenter.parsedata.service.strategy.impl;

import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricData;
import org.datacenter.parsedata.service.DataPersistenceService;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.springframework.stereotype.Component;
import org.datacenter.parsedata.device.electricInvestigation.ElectricInvestigationData;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.datacenter.parsedata.service.websocket.DataForwardWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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
    private final DataPersistenceService dataPersistenceService;  // 新增用于数据持久化的服务

    @Value("${data.storage.directory:./data_storage}")
    private String dataStorageDirectory;

    @Value("${data.storage.format:json}")
    private String dataStorageFormat;

    @Value("${spring.datasource.enabled:true}")
    private boolean dbStorageEnabled;

    @Override
    public void forward(Object data) {
        if (data instanceof ObjectNode jsonNode) {
            try {
                String message = objectMapper.writeValueAsString(jsonNode);
                String dataType = jsonNode.path("type").asText();

                // 保存数据到文件系统
//                if ("RADAR".equals(dataType) || "ELECTRIC_UAV".equals(dataType)) {
//                    saveDataToFile(jsonNode, dataType);
//                    // log.info("Saved {} data to file", dataType);
//                }
//
                // 保存数据到数据库
//                if (dbStorageEnabled) {
//                    dataPersistenceService.saveData(data);
//                }

                switch (dataType) {
                    case "PE_UDP" -> {
//                        log.info("Forward photoelectric UDP data: {}", jsonNode);
//                        dataForwardWebSocketHandler.broadcast(message);
//                        dataPersistenceService.saveData(data);
                    }
                    case "PE_RTSP" -> {
                //        log.info("Forward photoelectric RTSP data: {}", jsonNode);
//                        dataForwardWebSocketHandler.broadcast(message);
//                        dataPersistenceService.saveData(data);
                    }
                    case "RADAR" -> {
//                        log.info("Forward radar data: {}", jsonNode);
                        dataForwardWebSocketHandler.broadcast(message);
//                        dataPersistenceService.saveData(data);
                    }
                    case "ELECTRIC_UAV" -> {
//                        log.info("Forward electric investigation UAV data: {}", jsonNode);
                        dataForwardWebSocketHandler.broadcast(message);
//                        dataPersistenceService.saveData(data);
                    }
                    default -> log.warn("Unknown JSON data type: {}", dataType);
                }
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize data: {}", e.getMessage());
            }
        } else if (data instanceof PhotoelectricData photoelectricData) {
            // 兼容处理未封装的PhotoelectricData
            log.info("Forward legacy photoelectric data: {}", photoelectricData);

        } else if (data instanceof ElectricInvestigationData electricData) {
            // 兼容处理未封装的电侦数据
            log.info("Forward legacy electric investigation data: {}", electricData);


        } else {
            log.warn("Unsupported data type: {}", data.getClass().getName());
        }
    }

    /**
     * 保存数据到文件
     * @param jsonNode 数据节点
     * @param dataType 数据类型
     */
    private void saveDataToFile(ObjectNode jsonNode, String dataType) {
        try {
            // 确保存储目录存在
            Path storageDir = Paths.get(dataStorageDirectory, dataType.toLowerCase());
            if (!Files.exists(storageDir)) {
                Files.createDirectories(storageDir);
            }

            // 生成文件名：类型_时间戳.扩展名
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
            String fileName = dataType.toLowerCase() + "_" + timestamp;
            String fileExtension = getFileExtension();
            String fullPath = storageDir.resolve(fileName + "." + fileExtension).toString();

            // 保存数据
            try (FileWriter writer = new FileWriter(fullPath)) {
                if ("csv".equals(fileExtension)) {
                    // CSV格式：先写入表头，再写入数据
                    writer.write(convertJsonToCsv(jsonNode));
                } else {
                    // 默认以文本形式保存JSON
                    writer.write(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonNode));
                }
                log.debug("Saved data to file: {}", fullPath);
            }
        } catch (IOException e) {
            log.error("Failed to save data to file: {}", e.getMessage(), e);
        }
    }

    /**
     * 根据配置获取文件扩展名
     */
    private String getFileExtension() {
        return switch (dataStorageFormat.toLowerCase()) {
            case "csv" -> "csv";
            case "txt" -> "txt";
            default -> "json";
        };
    }

    /**
     * 将JSON对象转换为CSV格式
     * 简单实现，只处理第一层的字段
     */
    private String convertJsonToCsv(ObjectNode jsonNode) {
        StringBuilder csv = new StringBuilder();

        // 添加CSV表头
        jsonNode.fieldNames().forEachRemaining(fieldName ->
            csv.append(fieldName).append(",")
        );
        csv.setLength(csv.length() - 1); // 去掉最后一个逗号
        csv.append("\n");

        // 添加CSV数据行
        jsonNode.fieldNames().forEachRemaining(fieldName -> {
            if (jsonNode.get(fieldName).isValueNode()) {
                csv.append(jsonNode.get(fieldName).asText().replace(",", ";")).append(",");
            } else {
                // 复杂类型转换为字符串并替换逗号
                csv.append(jsonNode.get(fieldName).toString().replace(",", ";")).append(",");
            }
        });
        csv.setLength(csv.length() - 1); // 去掉最后一个逗号

        return csv.toString();
    }
}
