package com.ecommerce.agent.ai.gateway.model.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.model.entity.AiModelRouteRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI 模型路由规则 Mapper
 */
@Mapper
public interface AiModelRouteRuleMapper extends BaseMapper<AiModelRouteRule> {
}
