package com.ecommerce.agent.dto.vo;

import com.ecommerce.agent.ai.gateway.model.entity.AiModelConfig;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI 模型配置 VO — 对外展示，隐藏内部字段
 */
@Data
public class AiModelConfigVO {

    private Long id;
    private String modelCode;
    private String modelName;
    private String provider;
    private String modelId;
    private String apiEndpoint;
    private BigDecimal temperature;
    private Integer maxTokens;
    private Integer timeoutSeconds;
    private Integer rateLimitPerMinute;
    private String status;
    private Integer priority;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    public static AiModelConfigVO from(AiModelConfig e) {
        AiModelConfigVO vo = new AiModelConfigVO();
        vo.setId(e.getId());
        vo.setModelCode(e.getModelCode());
        vo.setModelName(e.getModelName());
        vo.setProvider(e.getProvider());
        vo.setModelId(e.getModelId());
        vo.setApiEndpoint(e.getApiEndpoint());
        vo.setTemperature(e.getTemperature());
        vo.setMaxTokens(e.getMaxTokens());
        vo.setTimeoutSeconds(e.getTimeoutSeconds());
        vo.setRateLimitPerMinute(e.getRateLimitPerMinute());
        vo.setStatus(e.getStatus());
        vo.setPriority(e.getPriority());
        vo.setCreatedAt(e.getCreatedAt());
        vo.setUpdatedAt(e.getUpdatedAt());
        return vo;
    }
}
