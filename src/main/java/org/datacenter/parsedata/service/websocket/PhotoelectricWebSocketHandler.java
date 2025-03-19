package org.datacenter.parsedata.service.websocket;

import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.manager.DeviceManager;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricDevice;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.socket.WebSocketSession;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/**
 * @author : [dou427]
 * @description : 光电推流websocket建立
 */
@Slf4j
@Component
public class PhotoelectricWebSocketHandler extends TextWebSocketHandler {
    
    private final DeviceManager deviceManager;
    private final Map<String, String> sessionDeviceMap = new ConcurrentHashMap<>();

    public PhotoelectricWebSocketHandler(DeviceManager deviceManager) {
        this.deviceManager = deviceManager;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String deviceId = extractDeviceId(session);
        if (deviceId != null) {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device != null) {
                String sessionId = session.getId();
                sessionDeviceMap.put(sessionId, deviceId);
                device.addWebSocketSession(sessionId, session);
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String sessionId = session.getId();
        String deviceId = sessionDeviceMap.remove(sessionId);
        if (deviceId != null) {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device != null) {
                device.removeWebSocketSession(sessionId);
            }
        }
    }

    private String extractDeviceId(WebSocketSession session) {
        String path = session.getUri().getPath();
        String[] parts = path.split("/");
        return parts.length > 3 ? parts[3] : null;
    }
} 