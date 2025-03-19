package org.datacenter.parsedata.service.websocket;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.datacenter.parsedata.device.camera.PanoramicCameraDevice;
import lombok.extern.slf4j.Slf4j;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.datacenter.parsedata.manager.DeviceManager;
/**
 * @author : [dou427]
 * @description : 摄像头推流websocket建立
 */
@Slf4j
@Component
public class CameraWebSocketHandler extends TextWebSocketHandler {
    
    private final DeviceManager deviceManager;
    private final Map<String, String> sessionDeviceMap = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CameraWebSocketHandler(DeviceManager deviceManager) {
        this.deviceManager = deviceManager;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String deviceId = extractDeviceId(session);
        if (deviceId == null) {
            log.error("无法获取设备ID，关闭WebSocket连接");
            session.close();
            return;
        }

        PanoramicCameraDevice device = getDevice(deviceId);
        if (device == null) {
            log.error("设备 {} 未找到，关闭WebSocket连接", deviceId);
            session.close();
            return;
        }

        String sessionId = session.getId();
        sessionDeviceMap.put(sessionId, deviceId);
        device.addWebSocketSession(sessionId, session);
        
        log.info("设备 {} 的WebSocket连接已建立，会话ID: {}", deviceId, sessionId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String sessionId = session.getId();
        String deviceId = sessionDeviceMap.remove(sessionId);
        
        if (deviceId != null) {
            PanoramicCameraDevice device = getDevice(deviceId);
            if (device != null) {
                device.removeWebSocketSession(sessionId);
                log.info("设备 {} 的WebSocket连接已关闭，会话ID: {}", deviceId, sessionId);
            }
        }
    }

    private String extractDeviceId(WebSocketSession session) {
        String path = session.getUri().getPath();
        String[] pathParts = path.split("/");
        // 假设路径格式为 /ws/camera/{deviceId}
        if (pathParts.length >= 4) {
            return pathParts[3];
        }
        return null;
    }

    private PanoramicCameraDevice getDevice(String deviceId) {
        return deviceManager.getCameraDevice(deviceId);
    }
} 