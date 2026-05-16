package com.book.websocket;

import com.book.entity.SysNotification;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationWebSocketHandler implements WebSocketHandler {

    private final ObjectMapper objectMapper;
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userId = (String) session.getAttributes().get("userId");
        if (userId != null) {
            sessions.put(userId, session);
            log.info("通知WebSocket连接建立: userId={}", userId);
        }
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        // 客户端可能发送markAsRead等操作，暂不处理
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        String userId = (String) session.getAttributes().get("userId");
        log.error("通知WebSocket传输错误: userId={}", userId, exception);
        sessions.remove(userId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        String userId = (String) session.getAttributes().get("userId");
        sessions.remove(userId);
        log.info("通知WebSocket连接关闭: userId={}", userId);
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    public void sendToUser(Long userId, SysNotification notification) {
        WebSocketSession session = sessions.get(userId.toString());
        if (session != null && session.isOpen()) {
            try {
                Map<String, Object> data = Map.of(
                        "type", "notification",
                        "data", Map.of(
                                "id", notification.getId(),
                                "title", notification.getTitle(),
                                "content", notification.getContent(),
                                "notificationType", notification.getType(),
                                "createTime", notification.getCreateTime() != null ? notification.getCreateTime().toString() : ""
                        )
                );
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(data)));
            } catch (IOException e) {
                log.error("发送通知消息失败: userId={}", userId, e);
            }
        }
    }

    public void broadcastNotification(SysNotification notification) {
        sessions.forEach((userId, session) -> {
            if (session.isOpen()) {
                sendToUser(Long.parseLong(userId), notification);
            }
        });
    }
}
