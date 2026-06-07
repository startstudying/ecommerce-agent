package com.ecommerce.agent.policy;

import com.ecommerce.agent.policy.api.ToolLookupApi;
import com.ecommerce.agent.policy.api.ToolLookupResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 工具访问控制策略
 * 检查 tool_definition.risk_level, requires_confirm
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolPolicy implements Policy {

    /** 策略名称 */
    private static final String POLICY_NAME = "ToolPolicy";

    private final ToolLookupApi toolLookupApi;

    @Override
    public String getName() {
        return POLICY_NAME;
    }

    @Override
    public int getOrder() {
        return 50;
    }

    @Override
    public PolicyResult evaluate(PolicyContext context) {
        // 只检查 tool_call 类型的操作
        if (!"tool_call".equals(context.getAction())) {
            return PolicyResult.allow(POLICY_NAME);
        }

        String toolCode = context.getStringParam("toolCode");
        if (toolCode == null || toolCode.isBlank()) {
            return PolicyResult.deny(POLICY_NAME, "工具编码不能为空");
        }

        Long tenantId = context.getTenantId();
        if (tenantId == null) {
            return PolicyResult.deny(POLICY_NAME, "租户ID不能为空");
        }

        // 查询工具定义
        ToolLookupResult tool = toolLookupApi.lookupTool(tenantId, toolCode);
        if (tool == null) {
            return PolicyResult.deny(POLICY_NAME, "工具不存在: " + toolCode);
        }

        // 检查工具状态
        if (!"ACTIVE".equals(tool.status())) {
            return PolicyResult.deny(POLICY_NAME, "工具已禁用: " + toolCode);
        }

        // 根据风险等级决定
        String riskLevel = tool.riskLevel();
        if (riskLevel == null) {
            riskLevel = "LOW";
        }

        switch (riskLevel) {
            case "CRITICAL":
                log.warn("CRITICAL tool access denied: tenant={}, tool={}", tenantId, toolCode);
                return PolicyResult.deny(POLICY_NAME,
                        "高危工具禁止使用: " + toolCode)
                        .withContext("toolCode", toolCode)
                        .withContext("riskLevel", riskLevel);

            case "HIGH":
                log.warn("HIGH risk tool requires confirmation: tenant={}, tool={}", tenantId, toolCode);
                return PolicyResult.requireConfirmation(POLICY_NAME,
                        "高风险工具需要确认: " + toolCode)
                        .withContext("toolCode", toolCode)
                        .withContext("riskLevel", riskLevel);

            case "MEDIUM":
                // 检查是否需要确认
                if (tool.requiresConfirm() != null && tool.requiresConfirm() == 1) {
                    return PolicyResult.requireConfirmation(POLICY_NAME,
                            "工具需要确认: " + toolCode)
                            .withContext("toolCode", toolCode)
                            .withContext("riskLevel", riskLevel);
                }
                return PolicyResult.allow(POLICY_NAME);

            case "LOW":
            default:
                return PolicyResult.allow(POLICY_NAME);
        }
    }
}
