package com.ecommerce.agent.ai.gateway.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI 模型配置实体
 */
@Data
@TableName("ai_model_config")
public class AiModelConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private String modelCode;

    private String modelName;

    /** 供应商：openai, azure, aliyun, etc. */
    private String provider;

    /** 供应商编码：区分同一供应商的不同接入方式，如 xiaomi_mimo_token_plan */
    private String providerCode;

    /** 凭证类型：API_KEY=标准API密钥, TOKEN_PLAN_KEY=Token Plan密钥 */
    private String credentialType;

    /** 模型ID：gpt-4o, qwen-max, etc. */
    private String modelId;

    private String apiEndpoint;

    private String apiKeyEncrypted;

    private BigDecimal temperature;

    private Integer maxTokens;

    private Integer timeoutSeconds;

    private Integer rateLimitPerMinute;

    /** 状态：ACTIVE, DISABLED */
    private String status;

    /** 优先级，值越小优先级越高 */
    private Integer priority;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
