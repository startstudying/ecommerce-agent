package com.ecommerce.agent.policy.api;

/**
 * 工具查找结果 DTO — 用于 policy 模块的工具访问控制。
 */
public record ToolLookupResult(
        String status,
        String riskLevel,
        Integer requiresConfirm
) {}
