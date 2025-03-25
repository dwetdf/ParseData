package org.datacenter.parsedata.config;

import org.datacenter.parsedata.service.websocket.CameraWebSocketHandler;
import org.datacenter.parsedata.service.websocket.PhotoelectricWebSocketHandler;
import org.datacenter.parsedata.service.websocket.DataForwardWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
/**
 * @author : [dou427]
 * @description : websocket配置类
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    
    private final CameraWebSocketHandler cameraWebSocketHandler;
    private final PhotoelectricWebSocketHandler photoelectricWebSocketHandler;
    private final DataForwardWebSocketHandler dataForwardWebSocketHandler;

    public WebSocketConfig(CameraWebSocketHandler cameraWebSocketHandler,
                         PhotoelectricWebSocketHandler photoelectricWebSocketHandler,
                         DataForwardWebSocketHandler dataForwardWebSocketHandler) {
        this.cameraWebSocketHandler = cameraWebSocketHandler;
        this.photoelectricWebSocketHandler = photoelectricWebSocketHandler;
        this.dataForwardWebSocketHandler = dataForwardWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(cameraWebSocketHandler, "/ws/camera/{deviceId}")
               .setAllowedOrigins("*"); // 在生产环境中应该限制允许的源
        
        registry.addHandler(photoelectricWebSocketHandler, "/ws/photoelectric/{deviceId}")
               .setAllowedOrigins("*");
        
        registry.addHandler(dataForwardWebSocketHandler, "/ws/forward")
               .setAllowedOrigins("*");
    }
} 