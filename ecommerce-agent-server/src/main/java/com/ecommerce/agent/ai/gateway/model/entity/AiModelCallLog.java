package com.ecommerce.agent.ai.gateway.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 模型调用日志实体
 */
@Data
@TableName("ai_model_call_log")
public class AiModelCallLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private Long shopId;

    private String traceId;

    private String modelCode;

    private String modelId;

    /** 供应商编码 */
    private String providerCode;

    /** 基础URL类型：PAY_AS_YOU_GO=按量付费, TOKEN_PLAN=Token Plan套餐 */
    private String baseUrlType;

    private String scene;

    private Integer inputTokens;

    private Integer outputTokens;

    private Integer totalTokens;

    private Long latencyMs;

    /** 是否成功：0-失败，1-成功 */
    private Integer success;

    private String errorMessage;

    private LocalDateTime createdAt;
}
