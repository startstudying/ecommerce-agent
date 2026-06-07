package com.ecommerce.agent.ai.gateway.guardrail.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.guardrail.entity.GuardrailCheckLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 护栏检查日志 Mapper
 */
@Mapper
public interface GuardrailCheckLogMapper extends BaseMapper<GuardrailCheckLog> {
}
