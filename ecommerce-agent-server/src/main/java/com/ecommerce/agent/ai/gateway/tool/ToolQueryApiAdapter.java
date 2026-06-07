package com.ecommerce.agent.ai.gateway.tool;

import com.ecommerce.agent.ai.gateway.tool.entity.ToolDefinition;
import com.ecommerce.agent.contextpack.api.ToolQueryApi;
import com.ecommerce.agent.contextpack.api.ToolSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ToolQueryApi 适配器 — 委托给 ToolRegistry，映射为 DTO。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolQueryApiAdapter implements ToolQueryApi {

    private final ToolRegistry toolRegistry;

    @Override
    public List<ToolSummary> listActiveToolSummaries(Long tenantId) {
        return toolRegistry.listActiveTools(tenantId).stream()
                .map(t -> new ToolSummary(
                        t.getToolCode(), t.getToolName(), t.getDescription(), t.getRiskLevel()))
                .toList();
    }
}
