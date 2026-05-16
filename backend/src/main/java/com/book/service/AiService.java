package com.book.service;

import com.book.entity.AiConfig;

import java.util.List;

public interface AiService {

    String chat(Long userId, String sessionId, String message);

    List<AiConfig> getConfigs();

    AiConfig getDefaultConfig();

    void saveConfig(AiConfig config);

    void deleteConfig(Long id);

    void setDefault(Long id);

    String testConnection(Long configId);
}
