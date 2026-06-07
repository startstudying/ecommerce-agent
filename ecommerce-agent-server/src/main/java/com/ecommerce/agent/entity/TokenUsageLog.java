package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Token消耗日志表实体
 * 记录LLM模型的Token使用情况和成本
 */
@Data
@TableName("token_usage_log")
public class TokenUsageLog {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID
     */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 会话ID
     */
    @TableField("session_id")
    private Long sessionId;

    /**
     * 消息ID
     */
    @TableField("message_id")
    private Long messageId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 模型名称
     */
    @TableField("model_name")
    private String modelName;

    /**
     * 提示词Token数
     */
    @TableField("prompt_tokens")
    private Integer promptTokens;

    /**
     * 完成Token数
     */
    @TableField("completion_tokens")
    private Integer completionTokens;

    /**
     * 总Token数
     */
    @TableField("total_tokens")
    private Integer totalTokens;

    /**
     * 预估成本
     */
    @TableField("estimated_cost")
    private BigDecimal estimatedCost;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
