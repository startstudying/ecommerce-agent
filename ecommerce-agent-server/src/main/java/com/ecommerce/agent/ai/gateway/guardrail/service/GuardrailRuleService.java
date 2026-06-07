package com.ecommerce.agent.ai.gateway.guardrail.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.ai.gateway.guardrail.entity.GuardrailRule;
import com.ecommerce.agent.ai.gateway.guardrail.mapper.GuardrailRuleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 护栏规则 CRUD 服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GuardrailRuleService {

    private final GuardrailRuleMapper guardrailRuleMapper;

    /**
     * 获取租户的所有活跃规则，按 priority 升序排列
     */
    public List<GuardrailRule> listActiveRules(Long tenantId) {
        return guardrailRuleMapper.selectList(
                new LambdaQueryWrapper<GuardrailRule>()
                        .eq(GuardrailRule::getTenantId, tenantId)
                        .eq(GuardrailRule::getStatus, "ACTIVE")
                        .orderByAsc(GuardrailRule::getPriority)
        );
    }

    /**
     * 根据规则编码获取规则
     */
    public GuardrailRule getByCode(Long tenantId, String ruleCode) {
        return guardrailRuleMapper.selectOne(
                new LambdaQueryWrapper<GuardrailRule>()
                        .eq(GuardrailRule::getTenantId, tenantId)
                        .eq(GuardrailRule::getRuleCode, ruleCode)
                        .last("LIMIT 1")
        );
    }

    /**
     * 保存/更新规则
     */
    public void saveRule(GuardrailRule rule) {
        if (rule.getId() == null) {
            rule.setCreatedAt(LocalDateTime.now());
            rule.setUpdatedAt(LocalDateTime.now());
            guardrailRuleMapper.insert(rule);
        } else {
            rule.setUpdatedAt(LocalDateTime.now());
            guardrailRuleMapper.updateById(rule);
        }
    }

    /**
     * 根据规则类型获取活跃规则
     */
    public List<GuardrailRule> listByType(Long tenantId, String ruleType) {
        return guardrailRuleMapper.selectList(
                new LambdaQueryWrapper<GuardrailRule>()
                        .eq(GuardrailRule::getTenantId, tenantId)
                        .eq(GuardrailRule::getRuleType, ruleType)
                        .eq(GuardrailRule::getStatus, "ACTIVE")
                        .orderByAsc(GuardrailRule::getPriority)
        );
    }

    /**
     * 根据检查阶段获取活跃规则。
     * phase=PRE 返回 PRE + BOTH 的规则，phase=POST 返回 POST + BOTH 的规则。
     */
    public List<GuardrailRule> listByPhase(Long tenantId, String phase) {
        return guardrailRuleMapper.selectList(
                new LambdaQueryWrapper<GuardrailRule>()
                        .eq(GuardrailRule::getTenantId, tenantId)
                        .eq(GuardrailRule::getStatus, "ACTIVE")
                        .and(w -> w.eq(GuardrailRule::getCheckPhase, phase)
                                .or()
                                .eq(GuardrailRule::getCheckPhase, "BOTH"))
                        .orderByAsc(GuardrailRule::getPriority)
        );
    }
}
