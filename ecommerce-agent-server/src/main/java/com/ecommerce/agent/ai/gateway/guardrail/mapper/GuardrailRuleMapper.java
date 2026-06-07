package com.ecommerce.agent.ai.gateway.guardrail.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.guardrail.entity.GuardrailRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 护栏规则 Mapper
 */
@Mapper
public interface GuardrailRuleMapper extends BaseMapper<GuardrailRule> {
}
