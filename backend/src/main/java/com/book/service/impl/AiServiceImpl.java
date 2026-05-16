package com.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.common.BusinessException;
import com.book.entity.AiChatHistory;
import com.book.entity.AiConfig;
import com.book.entity.BookInfo;
import com.book.entity.BorrowRecord;
import com.book.mapper.AiChatHistoryMapper;
import com.book.mapper.AiConfigMapper;
import com.book.mapper.BookInfoMapper;
import com.book.mapper.BorrowRecordMapper;
import com.book.service.AiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final AiConfigMapper aiConfigMapper;
    private final AiChatHistoryMapper chatHistoryMapper;
    private final BookInfoMapper bookInfoMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    @Override
    public String chat(Long userId, String sessionId, String message) {
        AiConfig config = getDefaultConfig();
        if (config == null) {
            throw BusinessException.badRequest("未配置AI服务");
        }

        List<AiChatHistory> history = chatHistoryMapper.selectList(
                new LambdaQueryWrapper<AiChatHistory>()
                        .eq(AiChatHistory::getSessionId, sessionId)
                        .orderByAsc(AiChatHistory::getCreateTime)
                        .last("LIMIT 20"));

        String enrichedMessage = enrichMessageWithBookData(userId, message);

        try {
            return callAiApi(config, history, enrichedMessage);
        } catch (Exception e) {
            log.error("调用AI API失败", e);
            throw new BusinessException("AI服务调用失败: " + e.getMessage());
        }
    }

    private String enrichMessageWithBookData(Long userId, String message) {
        StringBuilder context = new StringBuilder();
        context.append("系统图书数据参考:\n");

        List<BookInfo> hotBooks = bookInfoMapper.selectList(
                new LambdaQueryWrapper<BookInfo>()
                        .eq(BookInfo::getDeleted, 0)
                        .eq(BookInfo::getStatus, 1)
                        .orderByDesc(BookInfo::getBorrowedCount)
                        .last("LIMIT 10"));

        if (!hotBooks.isEmpty()) {
            context.append("热门图书:\n");
            hotBooks.forEach(book -> context.append(String.format("- %s (作者: %s, 分类ID: %d, 评分: %s)\n",
                    book.getTitle(), book.getAuthor(), book.getCategoryId(), book.getRating())));
        }

        List<BorrowRecord> userBorrows = borrowRecordMapper.selectList(
                new LambdaQueryWrapper<BorrowRecord>()
                        .eq(BorrowRecord::getUserId, userId)
                        .orderByDesc(BorrowRecord::getBorrowTime)
                        .last("LIMIT 10"));

        if (!userBorrows.isEmpty()) {
            List<Long> bookIds = userBorrows.stream()
                    .map(BorrowRecord::getBookId)
                    .distinct()
                    .collect(Collectors.toList());
            List<BookInfo> borrowedBooks = bookInfoMapper.selectBatchIds(bookIds);
            context.append("\n用户借阅历史:\n");
            borrowedBooks.forEach(book -> context.append(String.format("- %s (作者: %s)\n",
                    book.getTitle(), book.getAuthor())));
        }

        context.append("\n用户问题: ").append(message);
        return context.toString();
    }

    private String callAiApi(AiConfig config, List<AiChatHistory> history, String message) throws Exception {
        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", config.getModelName());
        requestBody.put("temperature", config.getTemperature());
        requestBody.put("max_tokens", config.getMaxTokens());

        ArrayNode messages = requestBody.putArray("messages");

        if (config.getSystemPrompt() != null && !config.getSystemPrompt().isEmpty()) {
            ObjectNode systemMsg = messages.addObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", config.getSystemPrompt());
        }

        for (AiChatHistory h : history) {
            ObjectNode msg = messages.addObject();
            msg.put("role", h.getRole());
            msg.put("content", h.getContent());
        }

        ObjectNode userMsg = messages.addObject();
        userMsg.put("role", "user");
        userMsg.put("content", message);

        String requestBodyStr = objectMapper.writeValueAsString(requestBody);

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(config.getApiUrl()))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBodyStr));

        if (config.getApiKey() != null && !config.getApiKey().isEmpty()) {
            requestBuilder.header("Authorization", "Bearer " + config.getApiKey());
        }

        HttpRequest request = requestBuilder.build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("API返回错误: " + response.statusCode() + " - " + response.body());
        }

        JsonNode responseJson = objectMapper.readTree(response.body());
        JsonNode choices = responseJson.get("choices");
        if (choices != null && choices.size() > 0) {
            return choices.get(0).get("message").get("content").asText();
        }

        throw new RuntimeException("API返回格式异常");
    }

    @Override
    public List<AiConfig> getConfigs() {
        return aiConfigMapper.selectList(new LambdaQueryWrapper<AiConfig>()
                .orderByDesc(AiConfig::getIsDefault));
    }

    @Override
    public AiConfig getDefaultConfig() {
        return aiConfigMapper.selectOne(new LambdaQueryWrapper<AiConfig>()
                .eq(AiConfig::getIsDefault, 1)
                .eq(AiConfig::getStatus, 1));
    }

    @Override
    public void saveConfig(AiConfig config) {
        if (config.getId() != null) {
            aiConfigMapper.updateById(config);
        } else {
            aiConfigMapper.insert(config);
        }
    }

    @Override
    public void deleteConfig(Long id) {
        aiConfigMapper.deleteById(id);
    }

    @Override
    public void setDefault(Long id) {
        AiConfig all = new AiConfig();
        all.setIsDefault(0);
        aiConfigMapper.update(all, new LambdaQueryWrapper<AiConfig>());

        AiConfig config = aiConfigMapper.selectById(id);
        if (config != null) {
            config.setIsDefault(1);
            aiConfigMapper.updateById(config);
        }
    }

    @Override
    public String testConnection(Long configId) {
        AiConfig config = aiConfigMapper.selectById(configId);
        if (config == null) {
            throw BusinessException.notFound("AI配置不存在");
        }

        try {
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", config.getModelName());
            requestBody.put("max_tokens", 50);

            ArrayNode messages = requestBody.putArray("messages");
            ObjectNode testMsg = messages.addObject();
            testMsg.put("role", "user");
            testMsg.put("content", "你好，请回复OK");

            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(config.getApiUrl()))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody)));

            if (config.getApiKey() != null && !config.getApiKey().isEmpty()) {
                requestBuilder.header("Authorization", "Bearer " + config.getApiKey());
            }

            HttpRequest request = requestBuilder.build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return "连接成功";
            } else {
                return "连接失败: HTTP " + response.statusCode();
            }
        } catch (Exception e) {
            return "连接失败: " + e.getMessage();
        }
    }
}
