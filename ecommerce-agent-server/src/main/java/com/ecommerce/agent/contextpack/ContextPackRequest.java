package com.ecommerce.agent.contextpack;

import lombok.Builder;
import lombok.Data;

/**
 * 上下文包构建请求
 * 包含构建上下文包所需的全部请求信息。
 */
@Data
@Builder
public class ContextPackRequest {

    /** 租户 ID */
    private Long tenantId;

    /** 店铺 ID */
    private Long shopId;

    /** 用户 ID */
    private Long userId;

    /** 会话 ID */
    private String sessionId;

    /** 用户消息 */
    private String userMessage;

    /** 总 Token 预算（上下文窗口大小） */
    @Builder.Default
    private int totalTokenBudget = 8000;
}
