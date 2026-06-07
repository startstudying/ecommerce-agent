package com.ecommerce.agent.ai.gateway;

import com.ecommerce.agent.security.UserContextHolder;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * AI 请求上下文构建器
 * 从 TenantContext / UserContext 安全地构建 AiRequestContext
 */
@Component
public class AiRequestContextBuilder {

    /**
     * 构建 AI 请求上下文
     */
    public AiRequestContext build(String sessionId, String message, String scene, String channel) {
        AiRequestContext ctx = new AiRequestContext();
        ctx.setTraceId(UUID.randomUUID().toString().replace("-", ""));
        ctx.setTenantId(TenantContextHolder.getTenantId());
        ctx.setShopId(TenantContextHolder.getShopId());
        ctx.setUserId(UserContextHolder.getUserId());
        ctx.setSessionId(sessionId);
        ctx.setScene(scene);
        ctx.setChannel(channel);
        ctx.setUserMessage(message);
        ctx.setStartTime(LocalDateTime.now());
        return ctx;
    }
}
