package com.ecommerce.agent.contextpack.api;

/**
 * 护栏规则摘要 DTO — 用于 contextpack 安全上下文构建。
 */
public record GuardrailRuleSummary(
        String ruleCode,
        String ruleName,
        String description,
        String severity
) {}
