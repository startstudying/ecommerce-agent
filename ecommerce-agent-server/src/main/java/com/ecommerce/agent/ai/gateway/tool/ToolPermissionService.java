package com.ecommerce.agent.ai.gateway.tool;

import com.ecommerce.agent.ai.gateway.tool.entity.ToolDefinition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 工具权限服务 - 检查工具可用性、确认需求和风险等级。
 * <p>
 * 包含 Agent 调用权限控制和工具治理功能。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolPermissionService {

    private final ToolRegistry toolRegistry;

    /**
     * 检查工具是否可用
     */
    public boolean isToolAvailable(Long tenantId, String toolCode) {
        ToolDefinition tool = toolRegistry.getByCode(tenantId, toolCode);
        return tool != null && "ACTIVE".equals(tool.getStatus());
    }

    /**
     * 检查工具是否需要用户确认
     */
    public boolean requiresConfirm(Long tenantId, String toolCode) {
        ToolDefinition tool = toolRegistry.getByCode(tenantId, toolCode);
        return tool != null && tool.getRequiresConfirm() != null && tool.getRequiresConfirm() == 1;
    }

    /**
     * 获取工具风险等级
     */
    public String getRiskLevel(Long tenantId, String toolCode) {
        ToolDefinition tool = toolRegistry.getByCode(tenantId, toolCode);
        return tool != null ? tool.getRiskLevel() : "LOW";
    }

    /**
     * 检查工具调用是否需要人工审核
     * 高风险工具需要人工审核
     */
    public boolean needsHumanReview(Long tenantId, String toolCode) {
        String riskLevel = getRiskLevel(tenantId, toolCode);
        return "HIGH".equals(riskLevel);
    }

    /**
     * 检查 Agent 是否可以自动调用指定工具。
     * <p>
     * 规则：
     * - CRITICAL 工具：禁止 Agent 自动调用
     * - HIGH 工具：禁止 Agent 自动调用（需要人工确认）
     * - MEDIUM 工具：允许 Agent 调用
     * - LOW 工具：允许 Agent 调用
     *
     * @param toolCode  工具编码
     * @param agentRole Agent 角色标识
     * @return true 表示允许调用
     */
    public boolean canAgentCallTool(String toolCode, String agentRole) {
        // 通过全局租户 ID=1 查询（Agent 工具定义在种子数据中以 tenant_id=1 创建）
        ToolDefinition def = toolRegistry.getByCode(1L, toolCode);
        if (def == null) {
            log.warn("Agent {} attempted to call undefined tool {}", agentRole, toolCode);
            return false;
        }

        // CRITICAL 工具不能被 Agent 调用
        if ("CRITICAL".equals(def.getRiskLevel())) {
            log.warn("Agent {} blocked from calling CRITICAL tool {}", agentRole, toolCode);
            return false;
        }

        // HIGH 工具需要人工确认，Agent 不能自动调用
        if ("HIGH".equals(def.getRiskLevel())) {
            log.warn("Agent {} blocked from calling HIGH-risk tool {} (needs confirmation)", agentRole, toolCode);
            return false;
        }

        // LOW 和 MEDIUM 工具可以被 Agent 自由调用
        return true;
    }

    /**
     * 检查工具是否需要用户确认才能执行。
     * <p>
     * HIGH 风险等级的工具需要用户确认。
     *
     * @param toolCode 工具编码
     * @return true 表示需要确认
     */
    public boolean needsConfirmation(String toolCode) {
        ToolDefinition def = toolRegistry.getByCode(1L, toolCode);
        return def != null && "HIGH".equals(def.getRiskLevel());
    }
}
