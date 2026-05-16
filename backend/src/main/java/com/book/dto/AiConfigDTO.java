package com.book.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class AiConfigDTO {

    private Long id;

    @NotBlank(message = "服务商不能为空")
    private String provider;

    private String providerName;

    @NotBlank(message = "API Key不能为空")
    private String apiKey;

    @NotBlank(message = "API地址不能为空")
    private String apiUrl;

    @NotBlank(message = "模型名称不能为空")
    private String modelName;

    private BigDecimal temperature;

    private Integer maxTokens;

    private BigDecimal topP;

    private String systemPrompt;

    private Integer isDefault;

    private Integer status;
}
