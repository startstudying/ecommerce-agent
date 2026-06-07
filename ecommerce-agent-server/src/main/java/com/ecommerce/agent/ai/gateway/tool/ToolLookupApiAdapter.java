package com.ecommerce.agent.ai.gateway.tool;

import com.ecommerce.agent.ai.gateway.tool.entity.ToolDefinition;
import com.ecommerce.agent.policy.api.ToolLookupApi;
import com.ecommerce.agent.policy.api.ToolLookupResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * ToolLookupApi 适配器 — 委托给 ToolRegistry，映射为 DTO。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolLookupApiAdapter implements ToolLookupApi {

    private final ToolRegistry toolRegistry;

    @Override
    public ToolLookupResult lookupTool(Long tenantId, String toolCode) {
        ToolDefinition tool = toolRegistry.getByCode(tenantId, toolCode);
        if (tool == null) {
            return null;
        }
        return new ToolLookupResult(tool.getStatus(), tool.getRiskLevel(), tool.getRequiresConfirm());
    }
}
