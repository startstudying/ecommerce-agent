package com.ecommerce.agent.contextpack.api;

import java.util.List;

/**
 * 护栏规则查询 API — contextpack 模块的稳定契约。
 * 由 ai.gateway.guardrail 模块提供实现。
 */
public interface GuardrailRuleQueryApi {

    /**
     * 获取租户的高严重度活跃规则摘要。
     *
     * @param tenantId 租户 ID
     * @return 高严重度规则摘要列表
     */
    List<GuardrailRuleSummary> listActiveHighSeverityRules(Long tenantId);
}
