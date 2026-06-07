package com.ecommerce.agent.contextpack.api;

/**
 * 工具摘要 DTO — 用于 contextpack 工具上下文构建。
 */
public record ToolSummary(
        String toolCode,
        String toolName,
        String description,
        String riskLevel
) {}
