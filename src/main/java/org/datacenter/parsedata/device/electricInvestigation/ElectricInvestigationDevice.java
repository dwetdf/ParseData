package org.datacenter.parsedata.device.electricInvestigation;


import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.AbstractDevice;
import org.datacenter.parsedata.device.DeviceStatus;
import org.datacenter.parsedata.device.DeviceType;

import org.datacenter.parsedata.device.radar.RadarData;
import org.datacenter.parsedata.device.radar.RadarDataWrapper;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.datacenter.parsedata.udp.UdpData;
import org.datacenter.parsedata.util.HttpUtils;

import org.datacenter.parsedata.util.ResponseDTO;
import org.datacenter.parsedata.util.common.SystemErrorCode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class ElectricInvestigationDevice extends AbstractDevice {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    private final String username;
    private final String password;
    private final String apiBaseUrl;
    private final DataForwardStrategy dataForwardStrategy;
    private String token = "";
    private final List<ElectricInvestigationData> uavVoList = new ArrayList<>();
    
    private static final int MAX_LOGIN_ATTEMPTS = 3;
    private static final long RETRY_DELAY_MS = 5000;
    private static final int MAX_CONNECTION_ATTEMPTS = 3;
    private static final long CONNECTION_RETRY_DELAY_MS = 10000;

    public ElectricInvestigationDevice(String deviceId, 
                                     String deviceName,
                                     String ipAddress, 
                                     int port,
                                     String username,
                                     String password,
                                     String apiBaseUrl,
                                     DataForwardStrategy dataForwardStrategy) {
        super(deviceId, deviceName, DeviceType.ELECTRIC_INVESTIGATION, ipAddress, port, "HTTP");
        this.username = username;
        this.password = password;
        this.apiBaseUrl = apiBaseUrl;
        this.dataForwardStrategy = dataForwardStrategy;
    }

    @Override
    public void connect() {
        int connectionAttempt = 1;
        while (connectionAttempt <= MAX_CONNECTION_ATTEMPTS) {
            try {
                log.info("Connection attempt {} of {} for device: {}", 
                        connectionAttempt, MAX_CONNECTION_ATTEMPTS, getDeviceId());
                log.info("Connecting to {} at {}:{} with username: {}", getDeviceName(), ipAddress, port, username);
                
                // Test basic server availability instead of using a ping endpoint
                try {
                    // Just check if the base URL is responding, don't expect a specific endpoint
                    log.info("Testing if server is available at {}", apiBaseUrl);
                    boolean serverAvailable = false;
                    
                    try {
                        // Try the root path
                        HttpUtils.get(apiBaseUrl, null, 1);
                        serverAvailable = true;
                    } catch (Exception e) {
                        // If root path fails, a 404 is actually good - it means server is responding
                        if (e.getMessage() != null && e.getMessage().contains("404")) {
                            log.info("Server at {} is responding (returned 404 which is expected)", apiBaseUrl);
                            serverAvailable = true;
                        } else {
                            log.warn("Server availability test failed: {}", e.getMessage());
                        }
                    }
                    
                    if (!serverAvailable) {
                        log.error("Server at {} is not available, skipping login attempts", apiBaseUrl);
                        throw new Exception("Server not available");
                    }
                    
                } catch (Exception e) {
                    if (!(e.getMessage() != null && e.getMessage().contains("404"))) {
                        log.warn("Basic connectivity test failed: {}", e.getMessage());
                        throw e; // Re-throw if it's not a 404
                    }
                }
                
                boolean loginSuccess = false;
                for (int loginAttempt = 1; loginAttempt <= MAX_LOGIN_ATTEMPTS && !loginSuccess; loginAttempt++) {
                    log.info("Login attempt {} of {} for device {}", 
                            loginAttempt, MAX_LOGIN_ATTEMPTS, getDeviceId());
                    loginSuccess = loginClient();
                    
                    if (!loginSuccess && loginAttempt < MAX_LOGIN_ATTEMPTS) {
                        log.info("Waiting {} ms before next login attempt", RETRY_DELAY_MS);
                        Thread.sleep(RETRY_DELAY_MS);
                    }
                }

                if (loginSuccess) {
                    status = DeviceStatus.ONLINE;
                    log.info("Electric investigation device {} connected successfully", getDeviceId());
                    startDataMonitor();
                    return;
                }
                
                if (connectionAttempt < MAX_CONNECTION_ATTEMPTS) {
                    log.info("Connection failed, waiting {} ms before next attempt", CONNECTION_RETRY_DELAY_MS);
                    Thread.sleep(CONNECTION_RETRY_DELAY_MS);
                }
                
            } catch (Exception e) {
                log.error("Error connecting electric investigation device {} (attempt {}/{}): {}", 
                         getDeviceId(), connectionAttempt, MAX_CONNECTION_ATTEMPTS, e.getMessage(), e);
                
                if (connectionAttempt < MAX_CONNECTION_ATTEMPTS) {
                    try {
                        log.info("Waiting {} ms before next connection attempt", CONNECTION_RETRY_DELAY_MS);
                        Thread.sleep(CONNECTION_RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
            connectionAttempt++;
        }
        
        status = DeviceStatus.ERROR;
        log.error("Failed to connect electric investigation device {} after {} attempts", 
                 getDeviceId(), MAX_CONNECTION_ATTEMPTS);
    }

    private boolean loginClient() {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("user", username);
            params.put("pass", password);
            log.info("无线设备正在连接中。。。");
            log.info("Attempting to connect to: {} with username: {}", apiBaseUrl + "/api/login", username);
            
            String loginUrl = HttpUtils.append(apiBaseUrl + "/api/login", params, null, true);
            log.info("Generated login URL: {}", loginUrl);
            
            String result = HttpUtils.get(loginUrl, null, MAX_LOGIN_ATTEMPTS);
            log.info("Login API response: {}", result);
            
            if (result != null) {
                JSONObject jsonObject = JSONObject.parseObject(result);
                if (jsonObject.containsKey("success") && jsonObject.getBooleanValue("success")){
                    token = "Bearer "+jsonObject.getString("data");
                    log.info("无线设备连接完成。。。");
                    log.info("Login successful for device {}, received token: {}", getDeviceId(), token);
                    return true;
                } else {
                    log.error("Authentication failed for device {}. Error message: {}", 
                            getDeviceId(), 
                            jsonObject.containsKey("message") ? jsonObject.getString("message") : "Unknown error");
                    log.warn("Please verify username '{}' and password are correct for connection to {}", 
                            username, apiBaseUrl);
                    log.warn("Login failed for device {}, response indicates failure: {}", getDeviceId(), jsonObject);
                }
            } else {
                log.warn("Login failed for device {}, received null response", getDeviceId());
            }
        } catch (Exception e) {
            log.error("Login failed for device {}: {}", getDeviceId(), e.getMessage(), e);
            if (e.getCause() != null) {
                log.error("Caused by: {}", e.getCause().getMessage());
            }
        }
        return false;
    }

    private void startDataMonitor() {
        new Thread(() -> {
            while (status == DeviceStatus.ONLINE) {
                try {
                    updateAndForwardUavData();
                    Thread.sleep(1000); // 每秒更新一次数据
                } catch (Exception e) {
                    log.error("Error monitoring UAV data: {}", e.getMessage(), e);
                }
            }
        }, "ElectricInvestigationMonitor-" + getDeviceId()).start();
    }

    private void updateAndForwardUavData() {
        try {
            if (token.isEmpty()) {
                log.warn("Token is empty, attempting to login for device {}", getDeviceId());
                if (!loginClient()) {
                    log.error("Failed to obtain token for device {}", getDeviceId());
                    return;
                }
            }

            HashMap<String, String> headers = new HashMap<>();
            headers.put("Authorization", token);
            
            log.debug("Sending request for device {} with token: {}", getDeviceId(), token);
            String result = HttpUtils.get(apiBaseUrl + "/api/target/Query", headers);

            if (result != null) {
                processAndForwardUavData(result);
            } else {
                log.warn("Received null response from target/query endpoint for device {}", getDeviceId());
                if (loginClient()) {
                    headers.put("Authorization", token);
                    result = HttpUtils.get(apiBaseUrl + "/api/target/Query", headers);
                    if (result != null) {
                        processAndForwardUavData(result);
                    } else {
                        log.error("Still received null response after token refresh for device {}", getDeviceId());
                    }
                }
            }
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("401 Unauthorized")) {
                log.info("Token expired for device {}, current token: {}", getDeviceId(), token);
                if (loginClient()) {
                    log.info("Successfully refreshed token for device {}, new token: {}", getDeviceId(), token);
                    updateAndForwardUavData();
                } else {
                    log.error("Failed to refresh token for device {}", getDeviceId());
                }
            } else {
                log.error("Error updating UAV data for device {}: {}", getDeviceId(), e.getMessage(), e);
            }
        }
    }

    private void processAndForwardUavData(String result) {
        try {
            JsonNode jsonNode = objectMapper.readTree(result);
            if (jsonNode.has("success") && jsonNode.get("success").asBoolean()) {
                ArrayNode array = (ArrayNode) jsonNode.get("data");
                if (array != null) {
                    for (JsonNode obj : array) {
                        ObjectNode jsonData = ElectricInvestigationDataWrapper.wrapUavData(obj);
                        if (jsonData != null) {
                            dataForwardStrategy.forward(jsonData);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error processing UAV data: {}", e.getMessage(), e);
        }
    }

    @Override
    public void disconnect() {
        status = DeviceStatus.OFFLINE;
        token = "";
        log.info("Electric investigation device {} disconnected", getDeviceId());
    }

    @Override
    public void handleData(UdpData data, String deviceId) {
        // 电侦设备主要通过 HTTP 接口获取数据，此方法可以留空或用于处理特殊的 UDP 数据
    }

    @Override
    protected boolean checkConnection() {
        if (token.isEmpty()) {
            log.info("Token is empty during connection check for device {}, attempting to login", getDeviceId());
            return loginClient();
        }
        return true;
    }

    public ResponseDTO<ArrayNode> getDeviceList() {
        if (!checkConnection()) {
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "设备连接状态异常，请检查");
        }

        HashMap<String, String> headerMap = new HashMap<>();
        headerMap.put("Authorization", token);
        
        try {
            String result = HttpUtils.get(apiBaseUrl + "/api/device/Query", headerMap);
            if (result != null) {
                JsonNode jsonNode = objectMapper.readTree(result);
                if (jsonNode.has("success") && jsonNode.get("success").asBoolean()) {
                    ArrayNode array = (ArrayNode) jsonNode.get("data");
                    if (array != null) {
                        // 处理每个设备节点，确保包含必要的字段
                        for (int i = 0; i < array.size(); i++) {
                            ObjectNode device = (ObjectNode) array.get(i);
                            
                            // 添加或转换必要的字段
                            device.put("deviceId", device.has("id") ? 
                                device.get("id").asText() : device.get("realID").asText());
                            device.put("deviceName", device.has("name") ? 
                                device.get("name").asText() : "Device " + device.get("id").asText());
                            
                            // 处理 attackStatus 和 attackAuto
                            if (device.has("attackStatus")) {
                                int attackStatus = device.get("attackStatus").asInt();
                                device.put("attackAuto", device.has("attackAuto") ? 
                                    device.get("attackAuto").asInt() : (attackStatus == 0 ? 1 : 0));
                            }
                            
                            // 添加设备状态
                            if (device.has("status")) {
                                String statusText;
                                switch (device.get("status").asInt()) {
                                    case 0:
                                        statusText = "offline";
                                        break;
                                    case 1:
                                        statusText = "detecting";
                                        break;
                                    case 2:
                                        statusText = "defending";
                                        break;
                                    default:
                                        statusText = "unknown";
                                }
                                device.put("statusText", statusText);
                            }
                            
                            // 添加位置信息
                            if (device.has("lon") && device.has("lat")) {
                                device.put("longitude", device.get("lon").asDouble());
                                device.put("latitude", device.get("lat").asDouble());
                            }
                            
                            // 添加设备类型
                            device.put("type", "ELECTRIC_INVESTIGATION");
                            
                            // 处理状态信息
                            if (device.has("statusInfo")) {
                                JsonNode statusInfo = device.get("statusInfo");
                                if (statusInfo.has("systemVersion")) {
                                    device.put("version", statusInfo.get("systemVersion").asText());
                                }
                                if (statusInfo.has("detectingFrequencies")) {
                                    device.put("frequencies", statusInfo.get("detectingFrequencies").asText());
                                }
                            }
                        }
                        return ResponseDTO.ok(array);
                    }
                }
                return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, 
                    jsonNode.has("message") ? jsonNode.get("message").asText() : "获取设备列表失败");
            }
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "获取设备列表失败：响应为空");
        } catch (Exception e) {
            log.error("Error getting device list: {}", e.getMessage(), e);
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "获取设备列表异常: " + e.getMessage());
        }
    }

    public ResponseDTO setDefenseConfig(int defenseDuration, int defenseDelay) {
        if (!checkConnection()) {
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "设备连接状态异常，请检查");
        }

        try {
            HashMap<String, String> headerMap = new HashMap<>();
            headerMap.put("Authorization", token);
            
            Map<String, String> params = new HashMap<>();
            params.put("defenseDuration", String.valueOf(defenseDuration));
            params.put("defenseDelay", String.valueOf(defenseDelay));
            
            String result = HttpUtils.get(
                HttpUtils.append(apiBaseUrl + "/api/device/SetDefenseConfig", params, null, false),
                headerMap
            );

            if (result != null) {
                JsonNode jsonNode = objectMapper.readTree(result);
                if (jsonNode.has("success") && jsonNode.get("success").asBoolean()) {
                    return ResponseDTO.ok();
                }
            }
        } catch (Exception e) {
            log.error("Error setting defense config: {}", e.getMessage(), e);
        }
        return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "设置失败");
    }

    public ResponseDTO setAttackAuto(String did, String isCancel) {
        if (!checkConnection()) {
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "设备连接状态异常，请检查");
        }

        try {
            HashMap<String, String> headerMap = new HashMap<>();
            headerMap.put("Authorization", token);

            if (Boolean.parseBoolean(isCancel)) {
                Map<String, String> params = new HashMap<>();
                params.put("did", did != null ? did : "SF1311013073");
                params.put("customStrategyIndex", "-1");
                
                String result = HttpUtils.get(
                    HttpUtils.append(apiBaseUrl + "/api/device/StartAttackByCustomerStrategy", params, null, false),
                    headerMap
                );

                if (result != null) {
                    JsonNode jsonNode = objectMapper.readTree(result);
                    if (jsonNode.has("success") && jsonNode.get("success").asBoolean()) {
                        return ResponseDTO.ok();
                    }
                }
            } else {
                String result = HttpUtils.get(apiBaseUrl + "/api/device/StopAllAttack", headerMap);
                if (result != null) {
                    JsonNode jsonNode = objectMapper.readTree(result);
                    if (jsonNode.has("success") && jsonNode.get("success").asBoolean()) {
                        return ResponseDTO.ok();
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error setting attack auto: {}", e.getMessage(), e);
        }
        return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "设置失败");
    }

    public ResponseDTO<JsonNode> querySystemConfig() {
        if (!checkConnection()) {
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "设备连接状态异常，请检查");
        }

        try {
            HashMap<String, String> headerMap = new HashMap<>();
            headerMap.put("Authorization", token);
            
            String result = HttpUtils.get(apiBaseUrl + "/api/device/QuerySystemConfig", headerMap);
            if (result != null) {
                JsonNode jsonNode = objectMapper.readTree(result);
                if (jsonNode.has("success") && jsonNode.get("success").asBoolean()) {
                    return ResponseDTO.ok(jsonNode.get("data"));
                }
            }
        } catch (Exception e) {
            log.error("Error querying system config: {}", e.getMessage(), e);
        }
        return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "未获取到系统配置信息");
    }

    public ResponseDTO getUav() {
        try {
            if (token.isEmpty()) {
                log.warn("Token is empty, attempting to login for device {}", getDeviceId());
                if (!loginClient()) {
                    return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "Failed to obtain token");

                }
            }

            HashMap<String, String> headers = new HashMap<>();
            headers.put("Authorization", token);
            
            String result = HttpUtils.get(apiBaseUrl + "/api/target/Query", headers);

            if (result != null) {
                JsonNode jsonNode = objectMapper.readTree(result);
                if (jsonNode.has("success") && jsonNode.get("success").asBoolean()) {
                    ArrayNode array = (ArrayNode) jsonNode.get("data");
                    if (array != null) {
                        return ResponseDTO.ok(array.toString());
                    }
                }
                return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "No UAV data available");
            } else {
                if (loginClient()) {
                    headers.put("Authorization", token);
                    result = HttpUtils.get(apiBaseUrl + "/api/target/Query", headers);
                    if (result != null) {
                        JsonNode jsonNode = objectMapper.readTree(result);
                        if (jsonNode.has("success") && jsonNode.get("success").asBoolean()) {
                            ArrayNode array = (ArrayNode) jsonNode.get("data");
                            if (array != null) {
                                return ResponseDTO.ok(array.toString());
                            }
                        }
                    }
                }
                return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "Failed to get UAV data");
            }
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("401 Unauthorized")) {
                if (loginClient()) {
                    return getUav(); // 重试一次
                }
                return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "Authentication failed");
            }
            log.error("Error getting UAV data for device {}: {}", getDeviceId(), e.getMessage(), e);
            return ResponseDTO.error(SystemErrorCode.SYSTEM_ERROR, "Error getting UAV data");
        }
    }
}
