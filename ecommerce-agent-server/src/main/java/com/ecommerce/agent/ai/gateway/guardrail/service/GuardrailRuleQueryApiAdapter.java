package com.ecommerce.agent.ai.gateway.guardrail.service;

import com.ecommerce.agent.ai.gateway.guardrail.entity.GuardrailRule;
import com.ecommerce.agent.contextpack.api.GuardrailRuleQueryApi;
import com.ecommerce.agent.contextpack.api.GuardrailRuleSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * GuardrailRuleQueryApi 适配器 — 委托给 GuardrailRuleService，映射为 DTO。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GuardrailRuleQueryApiAdapter implements GuardrailRuleQueryApi {

    private final GuardrailRuleService guardrailRuleService;

    @Override
    public List<GuardrailRuleSummary> listActiveHighSeverityRules(Long tenantId) {
        return guardrailRuleService.listActiveRules(tenantId).stream()
                .filter(r -> "HIGH".equals(r.getSeverity()) || "CRITICAL".equals(r.getSeverity()))
                .map(r -> new GuardrailRuleSummary(
                        r.getRuleCode(), r.getRuleName(), r.getDescription(), r.getSeverity()))
                .toList();
    }
}
