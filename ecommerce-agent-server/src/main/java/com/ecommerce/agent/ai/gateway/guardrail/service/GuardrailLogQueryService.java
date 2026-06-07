package com.ecommerce.agent.ai.gateway.guardrail.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.ai.gateway.guardrail.api.GuardrailLogQueryApi;
import com.ecommerce.agent.ai.gateway.guardrail.entity.GuardrailCheckLog;
import com.ecommerce.agent.ai.gateway.guardrail.mapper.GuardrailCheckLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 护栏检查日志只读查询服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GuardrailLogQueryService implements GuardrailLogQueryApi {

    private final GuardrailCheckLogMapper guardrailCheckLogMapper;

    /**
     * 统计指定租户被阻断的次数
     */
    public Long countBlocked(Long tenantId) {
        return guardrailCheckLogMapper.selectCount(
                new LambdaQueryWrapper<GuardrailCheckLog>()
                        .eq(GuardrailCheckLog::getTenantId, tenantId)
                        .eq(GuardrailCheckLog::getBlocked, 1)
        );
    }
}
