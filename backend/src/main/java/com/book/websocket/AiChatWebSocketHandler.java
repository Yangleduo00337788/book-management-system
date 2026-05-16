package com.book.websocket;

import com.book.entity.AiChatHistory;
import com.book.mapper.AiChatHistoryMapper;
import com.book.service.AiService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiChatWebSocketHandler implements WebSocketHandler {

    private final AiService aiService;
    private final AiChatHistoryMapper chatHistoryMapper;
    private final ObjectMapper objectMapper;

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userId = (String) session.getAttributes().get("userId");
        if (userId != null) {
            sessions.put(userId, session);
            log.info("WebSocket连接建立: userId={}", userId);
            sendMessage(session, Map.of(
                    "type", "connected",
                    "message", "连接成功"
            ));
        }
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        String userId = (String) session.getAttributes().get("userId");
        if (userId == null) {
            return;
        }

        try {
            Map<String, Object> payload = objectMapper.readValue(message.getPayload().toString(), Map.class);
            String type = (String) payload.get("type");

            if ("chat".equals(type)) {
                String content = (String) payload.get("content");
                String sessionId = (String) payload.get("sessionId");
                if (sessionId == null) {
                    sessionId = UUID.randomUUID().toString();
                }

                AiChatHistory userHistory = new AiChatHistory();
                userHistory.setUserId(Long.parseLong(userId));
                userHistory.setSessionId(sessionId);
                userHistory.setRole("user");
                userHistory.setContent(content);
                chatHistoryMapper.insert(userHistory);

                String finalSessionId = sessionId;
                new Thread(() -> {
                    try {
                        sendMessage(session, Map.of(
                                "type", "typing",
                                "sessionId", finalSessionId
                        ));

                        String response = aiService.chat(Long.parseLong(userId), finalSessionId, content);

                        AiChatHistory assistantHistory = new AiChatHistory();
                        assistantHistory.setUserId(Long.parseLong(userId));
                        assistantHistory.setSessionId(finalSessionId);
                        assistantHistory.setRole("assistant");
                        assistantHistory.setContent(response);
                        chatHistoryMapper.insert(assistantHistory);

                        sendMessage(session, Map.of(
                                "type", "chat",
                                "sessionId", finalSessionId,
                                "role", "assistant",
                                "content", response
                        ));
                    } catch (Exception e) {
                        log.error("AI处理消息失败", e);
                        try {
                            sendMessage(session, Map.of(
                                    "type", "error",
                                    "message", "AI处理消息失败: " + e.getMessage()
                            ));
                        } catch (IOException ex) {
                            log.error("发送错误消息失败", ex);
                        }
                    }
                }).start();
            }
        } catch (Exception e) {
            log.error("处理WebSocket消息失败", e);
            sendMessage(session, Map.of(
                    "type", "error",
                    "message", "消息格式错误"
            ));
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        String userId = (String) session.getAttributes().get("userId");
        log.error("WebSocket传输错误: userId={}", userId, exception);
        sessions.remove(userId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        String userId = (String) session.getAttributes().get("userId");
        sessions.remove(userId);
        log.info("WebSocket连接关闭: userId={}", userId);
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    private void sendMessage(WebSocketSession session, Map<String, Object> message) throws IOException {
        if (session.isOpen()) {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(message)));
        }
    }
}
