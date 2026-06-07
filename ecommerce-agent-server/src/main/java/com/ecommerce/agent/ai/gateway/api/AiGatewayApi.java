package com.ecommerce.agent.ai.gateway.api;

import com.ecommerce.agent.dto.response.AgentChatResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * AI Gateway API - cross-module contract for AI chat operations.
 */
public interface AiGatewayApi {

    AgentChatResponse chat(Long userId, String sessionId, String message);

    SseEmitter chatStream(Long userId, String sessionId, String message);
}
