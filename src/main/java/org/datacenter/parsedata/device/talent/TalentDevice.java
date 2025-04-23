package org.datacenter.parsedata.device.talent;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.AbstractDevice;
import org.datacenter.parsedata.device.DeviceStatus;
import org.datacenter.parsedata.device.DeviceType;
import org.datacenter.parsedata.service.strategy.DataForwardStrategy;
import org.datacenter.parsedata.udp.UdpData;
import org.datacenter.parsedata.util.HttpUtils;
import com.alibaba.fastjson2.JSONObject;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
public class TalentDevice extends AbstractDevice {
    private final String protocolType;
    private final String apiBaseUrl;
    private final DataForwardStrategy dataForwardStrategy;
    private byte[] data; // 添加字段存储最新数据
    
    // 连接状态标志
    private final AtomicBoolean connected = new AtomicBoolean(false);
    private int connectionRetryCount = 0;
    private static final int MAX_RETRY_COUNT = 3;
    private static final long RETRY_INTERVAL_MS = 5000; // 5秒重试间隔
    
    // 命令字常量定义
    public static final int CMD_STOP_LAUNCH = 4096;      // 停止发射
    public static final int CMD_DRIVE_ANGLE = 4097;      // 驱动角度
    public static final int CMD_INTERFERENCE = 4098;     // 干扰
    public static final int CMD_NO_FLY = 4099;           // 禁飞
    public static final int CMD_DEFENSE = 4100;          // 防御
    public static final int CMD_TRANSMIT_POWER = 4101;   // 手动功率设置
    public static final int CMD_CAPTURE = 4352;          // 捕获
    public static final int CMD_BOOTSTRAP_POSITION = 8192; // 目标位置引导

    public TalentDevice(String deviceId, String deviceName, String ipAddress, int port,
                        String protocolType, String apiBaseUrl, DataForwardStrategy dataForwardStrategy) {
        super(deviceId, deviceName, DeviceType.TALENT, ipAddress, port, protocolType);
        this.protocolType = protocolType;
        this.apiBaseUrl = apiBaseUrl;
        this.dataForwardStrategy = dataForwardStrategy;
    }

    @Override
    public void handleData(UdpData data, String deviceId) {
        // 处理收到的UDP数据
        try {
            log.debug("Received data for talent device: {}", deviceId);
            this.data = data.getData();
            
            // 可以在这里添加数据处理和转发逻辑
            if (dataForwardStrategy != null) {
                dataForwardStrategy.forward(data);
            }
        } catch (Exception e) {
            log.error("Error handling data for talent device {}: {}", deviceId, e.getMessage(), e);
        }
    }

    @Override
    public void connect() {
        log.info("正在连接诱骗设备: {}", getDeviceId());
        
        // 尝试建立HTTP连接
        try {
            // 通过获取模拟状态来检查连接
            JSONObject statusObj = tryConnect();
            
            if (statusObj != null) {
                log.info("诱骗设备 {} 连接成功", getDeviceId());
                connected.set(true);
                connectionRetryCount = 0;
                status = DeviceStatus.ONLINE;
            } else {
                log.error("诱骗设备 {} 连接失败", getDeviceId());
                connected.set(false);
                status = DeviceStatus.ERROR;
            }
        } catch (Exception e) {
            log.error("连接诱骗设备 {} 时发生错误: {}", getDeviceId(), e.getMessage(), e);
            connected.set(false);
            status = DeviceStatus.ERROR;
        }
    }

    // 尝试建立连接
    private JSONObject tryConnect() {
        connectionRetryCount = 0;
        while (connectionRetryCount < MAX_RETRY_COUNT) {
            try {
                String url = apiBaseUrl + "/UAV/GetSimulationStatus";
                String response = HttpUtils.get(url, null);
                
                if (response != null) {
                    return JSONObject.parseObject(response);
                }
                
                log.warn("尝试连接诱骗设备 {} 失败，正在进行第 {} 次重试", 
                         getDeviceId(), connectionRetryCount + 1);
                connectionRetryCount++;
                
                // 等待重试间隔
                Thread.sleep(RETRY_INTERVAL_MS);
            } catch (Exception e) {
                log.error("尝试连接诱骗设备 {} 时发生错误: {}", getDeviceId(), e.getMessage());
                connectionRetryCount++;
                
                try {
                    Thread.sleep(RETRY_INTERVAL_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        log.error("在 {} 次尝试后无法连接到诱骗设备 {}", MAX_RETRY_COUNT, getDeviceId());
        return null;
    }

    @Override
    public void disconnect() {
        log.info("断开诱骗设备连接: {}", getDeviceId());
        connected.set(false);
        status = DeviceStatus.OFFLINE;
    }

    @Override
    protected boolean checkConnection() {
        // 实现连接检查逻辑
        if (!connected.get()) {
            return false;
        }
        
        try {
            // 通过getSimulationStatus来验证连接状态
            JSONObject statusObj = getSimulationStatus();
            boolean isConnected = statusObj != null;
            
            // 如果连接状态改变，更新状态
            if (connected.get() != isConnected) {
                connected.set(isConnected);
                if (isConnected) {
                    log.info("诱骗设备 {} 连接恢复", getDeviceId());
                    status = DeviceStatus.ONLINE;
                } else {
                    log.warn("诱骗设备 {} 连接丢失", getDeviceId());
                    status = DeviceStatus.OFFLINE;
                }
            }
            
            return isConnected;
        } catch (Exception e) {
            log.error("检查诱骗设备 {} 连接状态时发生错误: {}", getDeviceId(), e.getMessage());
            connected.set(false);
            status = DeviceStatus.ERROR;
            return false;
        }
    }
    
    /**
     * 更新连接设置
     * 
     * @param jsonSettings 连接设置的JSON字符串
     * @return 操作结果
     */
    public String updateConnectSetting(String jsonSettings) {
        // 检查连接状态
        if (!ensureConnected()) {
            return "Failed: Device not connected";
        }
        
        try {
            String url = apiBaseUrl + "/UAV/updateConnectSetting";
            // 改为使用POST方法发送请求，与JavaScript实现保持一致
            HashMap<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            String response = HttpUtils.post(url, jsonSettings, headers);
            
            JSONObject responseObj = JSONObject.parseObject(response);
            boolean isSuccess = responseObj != null && responseObj.getBooleanValue("isSuccess");
            
            if (isSuccess) {
                log.info("成功更新诱骗设备 {} 的连接设置", getDeviceId());
                return "Success";
            } else {
                log.warn("更新诱骗设备 {} 连接设置返回失败状态", getDeviceId());
                return "Failed: " + (responseObj != null ? responseObj.toString() : "Unknown error");
            }
        } catch (Exception e) {
            log.error("更新诱骗设备 {} 连接设置失败: {}", getDeviceId(), e.getMessage(), e);
            return "Failed: " + e.getMessage();
        }
    }
    
    /**
     * 更新命令
     * 
     * @param jsonCommand 命令的JSON字符串
     * @return 操作结果，包含成功状态和响应数据
     */
    public JSONObject updateCommand(String jsonCommand) {
        // 检查连接状态
        if (!ensureConnected()) {
            JSONObject result = new JSONObject();
            result.put("isSuccess", false);
            result.put("message", "Device not connected");
            return result;
        }
        
        try {
            String url = apiBaseUrl + "/UAV/UpdateCommand";
            // 改为使用POST方法发送请求，与JavaScript实现保持一致
            HashMap<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            
            log.debug("发送命令到诱骗设备 {}: {}", getDeviceId(), jsonCommand);
            String response = HttpUtils.post(url, jsonCommand, headers);
            
            JSONObject responseObj = JSONObject.parseObject(response);
            boolean isSuccess = responseObj != null && responseObj.getBooleanValue("isSuccess");
            
            if (isSuccess) {
                log.info("成功发送命令到诱骗设备 {}", getDeviceId());
            } else {
                log.warn("发送命令到诱骗设备 {} 返回失败状态", getDeviceId());
            }
            
            return responseObj;
        } catch (Exception e) {
            log.error("发送命令到诱骗设备 {} 失败: {}", getDeviceId(), e.getMessage(), e);
            
            JSONObject result = new JSONObject();
            result.put("isSuccess", false);
            result.put("message", e.getMessage());
            return result;
        }
    }
    
    /**
     * 获取模拟状态
     * 
     * @return 模拟状态的JSON对象
     */
    public JSONObject getSimulationStatus() {
        // 检查连接状态
        if (!connected.get()) {
            log.warn("尝试获取未连接的诱骗设备 {} 的状态", getDeviceId());
        }
        
        try {
            String url = apiBaseUrl + "/UAV/GetSimulationStatus";
            String response = HttpUtils.get(url, null);
            
            if (response != null) {
                log.debug("成功获取诱骗设备 {} 的模拟状态", getDeviceId());
                connected.set(true);
                return JSONObject.parseObject(response);
            } else {
                log.warn("获取诱骗设备 {} 模拟状态失败: 空响应", getDeviceId());
                return null;
            }
        } catch (Exception e) {
            log.error("获取诱骗设备 {} 模拟状态失败: {}", getDeviceId(), e.getMessage(), e);
            connected.set(false);
            throw new RuntimeException("Failed to get simulation status", e);
        }
    }
    
    /**
     * 发送捕获命令
     * 
     * @param latitude 纬度
     * @param longitude 经度
     * @param altitude 高度
     * @param simulationLevel 模拟级别
     * @param captureType 捕获类型
     * @return 操作是否成功
     */
    public boolean sendCaptureCommand(double latitude, double longitude, int altitude, 
                                     int simulationLevel, boolean captureType) {
        try {
            JSONObject commandDto = new JSONObject();
            JSONObject capture = new JSONObject();
            JSONObject position = new JSONObject();
            
            position.put("Latitude", latitude);
            position.put("Longitude", longitude);
            position.put("Altitude", altitude);
            
            capture.put("Position", position);
            capture.put("CaptureAmbiguity", simulationLevel);
            capture.put("Operate", captureType);
            
            JSONObject commandData = new JSONObject();
            commandData.put("Capture", capture);
            
            JSONObject requestData = new JSONObject();
            requestData.put("CmdWord", CMD_CAPTURE);
            requestData.put("CommandDto", commandData);
            
            log.info("发送捕获命令: latitude={}, longitude={}, altitude={}, simulationLevel={}, captureType={}",
                    latitude, longitude, altitude, simulationLevel, captureType);
            
            JSONObject response = updateCommand(requestData.toString());
            return response != null && response.getBooleanValue("isSuccess");
        } catch (Exception e) {
            log.error("发送捕获命令失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 发送驱动角度命令
     * 
     * @param angle 角度值
     * @return 操作是否成功
     */
    public boolean sendDriveAngleCommand(double angle) {
        try {
            JSONObject commandDto = new JSONObject();
            commandDto.put("driveAngle", angle);
            
            JSONObject requestData = new JSONObject();
            requestData.put("cmdWord", CMD_DRIVE_ANGLE);
            requestData.put("commandDto", commandDto);
            
            log.info("发送驱动角度命令: angle={}", angle);
            
            JSONObject response = updateCommand(requestData.toString());
            return response != null && response.getBooleanValue("isSuccess");
        } catch (Exception e) {
            log.error("发送驱动角度命令失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 发送目标位置引导命令
     * 
     * @param latitude 纬度
     * @param longitude 经度
     * @param altitude 高度
     * @return 操作是否成功
     */
    public boolean sendBootstrapPositionCommand(double latitude, double longitude, int altitude) {
        try {
            JSONObject commandDto = new JSONObject();
            JSONObject bootstrapPosition = new JSONObject();
            JSONObject position = new JSONObject();
            
            position.put("Latitude", latitude);
            position.put("Longitude", longitude);
            position.put("Altitude", altitude);
            
            bootstrapPosition.put("targetType", 0);
            bootstrapPosition.put("Position", position);
            
            JSONObject commandData = new JSONObject();
            commandData.put("bootstrapPosition", bootstrapPosition);
            
            JSONObject requestData = new JSONObject();
            requestData.put("CmdWord", CMD_BOOTSTRAP_POSITION);
            requestData.put("CommandDto", commandData);
            
            log.info("发送目标位置引导命令: latitude={}, longitude={}, altitude={}",
                    latitude, longitude, altitude);
            
            JSONObject response = updateCommand(requestData.toString());
            return response != null && response.getBooleanValue("isSuccess");
        } catch (Exception e) {
            log.error("发送目标位置引导命令失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 发送防御命令
     * 
     * @return 操作是否成功
     */
    public boolean sendDefenseCommand() {
        try {
            JSONObject commandDto = new JSONObject();
            commandDto.put("defense", true);
            
            JSONObject requestData = new JSONObject();
            requestData.put("CmdWord", CMD_DEFENSE);
            requestData.put("CommandDto", commandDto);
            
            log.info("发送防御命令");
            
            JSONObject response = updateCommand(requestData.toString());
            return response != null && response.getBooleanValue("isSuccess");
        } catch (Exception e) {
            log.error("发送防御命令失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 发送干扰命令
     * 
     * @return 操作是否成功
     */
    public boolean sendInterferenceCommand() {
        try {
            JSONObject commandDto = new JSONObject();
            commandDto.put("IsInterferenceEmitted", true);
            
            JSONObject requestData = new JSONObject();
            requestData.put("CmdWord", CMD_INTERFERENCE);
            requestData.put("CommandDto", commandDto);
            
            log.info("发送干扰命令");
            
            JSONObject response = updateCommand(requestData.toString());
            return response != null && response.getBooleanValue("isSuccess");
        } catch (Exception e) {
            log.error("发送干扰命令失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 发送禁飞命令
     * 
     * @return 操作是否成功
     */
    public boolean sendNoFlyCommand() {
        try {
            JSONObject commandDto = new JSONObject();
            JSONObject nofly = new JSONObject();
            JSONObject position = new JSONObject();
            
            position.put("Latitude", 0);
            position.put("Longitude", 0);
            position.put("Altitude", 0);
            
            nofly.put("state", true);
            nofly.put("Position", position);
            
            JSONObject commandData = new JSONObject();
            commandData.put("nofly", nofly);
            
            JSONObject requestData = new JSONObject();
            requestData.put("CmdWord", CMD_NO_FLY);
            requestData.put("CommandDto", commandData);
            
            log.info("发送禁飞命令");
            
            JSONObject response = updateCommand(requestData.toString());
            return response != null && response.getBooleanValue("isSuccess");
        } catch (Exception e) {
            log.error("发送禁飞命令失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 发送功率设置命令
     * 
     * @param power 功率值
     * @return 操作是否成功
     */
    public boolean sendTransmitPowerCommand(int power) {
        try {
            JSONObject commandDto = new JSONObject();
            JSONObject transmitPower = new JSONObject();
            
            transmitPower.put("state", 1);
            transmitPower.put("power", power);
            transmitPower.put("sinr", 10);
            
            JSONObject commandData = new JSONObject();
            commandData.put("transmitPower", transmitPower);
            
            JSONObject requestData = new JSONObject();
            requestData.put("CmdWord", CMD_TRANSMIT_POWER);
            requestData.put("CommandDto", commandData);
            
            log.info("发送功率设置命令: power={}", power);
            
            JSONObject response = updateCommand(requestData.toString());
            return response != null && response.getBooleanValue("isSuccess");
        } catch (Exception e) {
            log.error("发送功率设置命令失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 停止发射
     * 
     * @return 操作是否成功
     */
    public boolean stopLaunch() {
        try {
            JSONObject commandDto = new JSONObject();
            commandDto.put("category", 0);
            
            JSONObject requestData = new JSONObject();
            requestData.put("cmdWord", CMD_STOP_LAUNCH);
            requestData.put("commandDto", commandDto);
            
            log.info("发送停止发射命令");
            
            JSONObject response = updateCommand(requestData.toString());
            return response != null && response.getBooleanValue("isSuccess");
        } catch (Exception e) {
            log.error("发送停止发射命令失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 确保设备已连接，如果未连接则尝试连接
     * 
     * @return 是否成功连接
     */
    private boolean ensureConnected() {
        if (!connected.get()) {
            log.info("诱骗设备 {} 未连接，尝试重新连接", getDeviceId());
            connect();
        }
        return connected.get();
    }
    
    /**
     * 检查设备是否已连接
     * 
     * @return 是否已连接
     */
    public boolean isConnected() {
        return connected.get();
    }
}