package com.book.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import com.book.websocket.AiChatWebSocketHandler;
import com.book.websocket.NotificationWebSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final AiChatWebSocketHandler aiChatWebSocketHandler;
    private final NotificationWebSocketHandler notificationWebSocketHandler;

    public WebSocketConfig(AiChatWebSocketHandler aiChatWebSocketHandler,
                           NotificationWebSocketHandler notificationWebSocketHandler) {
        this.aiChatWebSocketHandler = aiChatWebSocketHandler;
        this.notificationWebSocketHandler = notificationWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(aiChatWebSocketHandler, "/ws/ai/chat")
                .setAllowedOrigins("*")
                .addInterceptors(new WebSocketAuthInterceptor());

        registry.addHandler(notificationWebSocketHandler, "/ws/notification")
                .setAllowedOrigins("*")
                .addInterceptors(new WebSocketAuthInterceptor());
    }
}
