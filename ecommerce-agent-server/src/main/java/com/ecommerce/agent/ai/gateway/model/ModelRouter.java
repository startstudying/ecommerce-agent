package com.ecommerce.agent.ai.gateway.model;

import com.ecommerce.agent.ai.gateway.AiRequestContext;
import com.ecommerce.agent.ai.gateway.model.entity.AiModelConfig;
import com.ecommerce.agent.ai.gateway.model.service.ModelConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 模型路由器
 * 根据请求上下文路由到合适的模型配置。
 * 优先级：精确匹配路由规则 > 默认模型（priority 最低的 ACTIVE 模型）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ModelRouter {

    private final ModelConfigService configService;

    /**
     * 根据请求上下文路由到合适的模型配置。
     *
     * @param ctx AI 请求上下文
     * @return 匹配的模型配置，无可用模型时返回 null
     */
    public AiModelConfig route(AiRequestContext ctx) {
        Long tenantId = ctx.getTenantId();
        String scene = ctx.getScene();
        String channel = ctx.getChannel();

        // 1. 尝试匹配路由规则
        String modelCode = configService.resolveModelCode(tenantId, scene, channel);
        if (modelCode != null) {
            AiModelConfig config = configService.getByCode(tenantId, modelCode);
            if (config != null && "ACTIVE".equals(config.getStatus())) {
                log.info("[{}] Routed to model {} by rule (scene={}, channel={})",
                        ctx.getTraceId(), modelCode, scene, channel);
                return config;
            }
        }

        // 2. 降级到默认模型（priority 最低的 ACTIVE 模型）
        List<AiModelConfig> activeModels = configService.listActiveModels(tenantId);
        if (!activeModels.isEmpty()) {
            AiModelConfig defaultModel = activeModels.get(0);
            log.info("[{}] Routed to default model {} (priority={})",
                    ctx.getTraceId(), defaultModel.getModelCode(), defaultModel.getPriority());
            return defaultModel;
        }

        log.warn("[{}] No active model found for tenant {}", ctx.getTraceId(), tenantId);
        return null;
    }
}
