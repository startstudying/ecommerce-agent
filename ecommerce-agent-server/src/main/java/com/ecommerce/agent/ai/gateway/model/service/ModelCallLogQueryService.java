package com.ecommerce.agent.ai.gateway.model.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.ai.gateway.metrics.entity.AiCostDailySummary;
import com.ecommerce.agent.ai.gateway.model.api.ModelCallLogQueryApi;
import com.ecommerce.agent.ai.gateway.model.entity.AiModelCallLog;
import com.ecommerce.agent.ai.gateway.model.mapper.AiModelCallLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * AI 模型调用日志只读查询服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModelCallLogQueryService implements ModelCallLogQueryApi {

    private final AiModelCallLogMapper callLogMapper;

    /**
     * 统计指定租户（可选店铺）的失败调用数
     */
    public Long countFailed(Long tenantId, Long shopId) {
        return callLogMapper.selectCount(
                new LambdaQueryWrapper<AiModelCallLog>()
                        .eq(AiModelCallLog::getTenantId, tenantId)
                        .eq(shopId != null, AiModelCallLog::getShopId, shopId)
                        .eq(AiModelCallLog::getSuccess, 0)
        );
    }

    /**
     * 统计指定租户（可选店铺）的调用总数
     */
    public Long countTotal(Long tenantId, Long shopId) {
        return callLogMapper.selectCount(
                new LambdaQueryWrapper<AiModelCallLog>()
                        .eq(AiModelCallLog::getTenantId, tenantId)
                        .eq(shopId != null, AiModelCallLog::getShopId, shopId)
        );
    }

    /**
     * 按日期聚合成本数据
     */
    public List<AiCostDailySummary> aggregateByDate(LocalDate date) {
        return callLogMapper.aggregateByDate(date);
    }
}
