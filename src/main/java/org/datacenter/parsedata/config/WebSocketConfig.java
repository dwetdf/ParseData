package org.datacenter.parsedata.config;

import org.datacenter.parsedata.service.websocket.CameraWebSocketHandler;
import org.datacenter.parsedata.service.websocket.PhotoelectricWebSocketHandler;
import org.datacenter.parsedata.service.websocket.DataForwardWebSocketHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;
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
    
    /**
     * 配置WebSocket容器，增加消息缓冲区大小
     */
    @Bean
    public ServletServerContainerFactoryBean createWebSocketContainer() {
        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
        // 将文本消息缓冲区大小设置为8MB
        container.setMaxTextMessageBufferSize(8 * 1024 * 1024);
        // 将二进制消息缓冲区大小设置为8MB
        container.setMaxBinaryMessageBufferSize(8 * 1024 * 1024);
        // 设置会话空闲超时时间为2分钟
        container.setMaxSessionIdleTimeout(120000L);
        return container;
    }
} 