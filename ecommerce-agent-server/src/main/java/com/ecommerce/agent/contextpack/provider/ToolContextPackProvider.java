package com.ecommerce.agent.contextpack.provider;

import com.ecommerce.agent.contextpack.ContextPack;
import com.ecommerce.agent.contextpack.ContextPackProvider;
import com.ecommerce.agent.contextpack.ContextPackRequest;
import com.ecommerce.agent.contextpack.api.ToolQueryApi;
import com.ecommerce.agent.contextpack.api.ToolSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 可用工具上下文包提供者
 * 列出当前租户可用的工具，帮助模型了解可调用的能力。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolContextPackProvider implements ContextPackProvider {

    private final ToolQueryApi toolQueryApi;

    @Override
    public String getName() {
        return "tool-context";
    }

    @Override
    public int getDefaultPriority() {
        return 8;
    }

    @Override
    public int getDefaultTokenBudget() {
        return 800;
    }

    @Override
    public ContextPack build(ContextPackRequest request) {
        Long tenantId = request.getTenantId();
        if (tenantId == null) {
            return null;
        }

        try {
            List<ToolSummary> tools = toolQueryApi.listActiveToolSummaries(tenantId);
            if (tools == null || tools.isEmpty()) {
                return null;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("可用工具 (").append(tools.size()).append(" 个):\n");
            for (ToolSummary tool : tools) {
                sb.append("- ").append(tool.toolCode());
                sb.append(": ").append(tool.toolName());
                if (tool.description() != null && !tool.description().isEmpty()) {
                    sb.append(" — ").append(tool.description());
                }
                if ("HIGH".equals(tool.riskLevel())) {
                    sb.append(" [高风险操作，需用户确认]");
                }
                sb.append("\n");
            }

            return ContextPack.builder()
                    .name(getName())
                    .priority(getDefaultPriority())
                    .tokenBudget(getDefaultTokenBudget())
                    .content(sb.toString())
                    .compressed(false)
                    .metadata(Map.of("toolCount", tools.size()))
                    .build();
        } catch (Exception e) {
            log.debug("Failed to load tools for tenant={}: {}", tenantId, e.getMessage());
            return null;
        }
    }
}
