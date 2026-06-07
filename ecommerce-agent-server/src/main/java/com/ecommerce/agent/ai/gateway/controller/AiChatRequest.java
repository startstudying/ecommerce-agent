package com.ecommerce.agent.ai.gateway.controller;

import lombok.Data;

/**
 * AI 网关聊天请求 DTO
 */
@Data
public class AiChatRequest {

    /** 用户消息 */
    private String message;

    /** 会话 ID */
    private String sessionId;
}
