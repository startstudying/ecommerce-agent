package com.ecommerce.agent.ai.gateway;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * AI 请求上下文
 * 包含一次 AI 请求的全部上下文信息
 */
@Data
public class AiRequestContext {

    /** 链路追踪ID（后端生成） */
    private String traceId;

    /** 租户ID（从 TenantContext 获取） */
    private Long tenantId;

    /** 店铺ID（从 TenantContext 获取） */
    private Long shopId;

    /** 用户ID（从 UserContext 获取） */
    private Long userId;

    /** 会话ID */
    private String sessionId;

    /** 场景：CHAT, ORDER, AFTER_SALE 等 */
    private String scene;

    /** 渠道：WEB, APP, API */
    private String channel;

    /** 用户消息 */
    private String userMessage;

    /** 请求开始时间 */
    private LocalDateTime startTime;

    /** 风险等级 */
    private String riskLevel;
}
