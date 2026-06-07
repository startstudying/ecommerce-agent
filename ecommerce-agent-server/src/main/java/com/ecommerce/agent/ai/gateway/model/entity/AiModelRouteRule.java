package com.ecommerce.agent.ai.gateway.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 模型路由规则实体
 */
@Data
@TableName("ai_model_route_rule")
public class AiModelRouteRule {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private String ruleName;

    /** 场景：CHAT, SKILL, A2A, etc. */
    private String scene;

    /** 渠道：WEB, APP, API, A2A */
    private String channel;

    /** 用户标签：vip, new, etc. */
    private String userTag;

    private String modelCode;

    private Integer priority;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
