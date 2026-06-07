package com.ecommerce.agent.ai.gateway.metrics.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.ai.gateway.metrics.entity.AiCostDailySummary;
import com.ecommerce.agent.ai.gateway.metrics.mapper.AiCostDailySummaryMapper;
import com.ecommerce.agent.ai.gateway.model.service.ModelCallLogQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * AI 成本汇总服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiCostSummaryService {

    private final ModelCallLogQueryService modelCallLogQueryService;
    private final AiCostDailySummaryMapper summaryMapper;

    /** 每 token 估算成本 */
    private static final BigDecimal COST_PER_TOKEN = new BigDecimal("0.00002");

    /**
     * 重建指定日期的成本日汇总
     */
    @Transactional(rollbackFor = Exception.class)
    public void rebuildDailySummary(LocalDate date) {
        log.info("Rebuilding cost daily summary for date: {}", date);

        List<AiCostDailySummary> aggregates = modelCallLogQueryService.aggregateByDate(date);
        if (aggregates == null || aggregates.isEmpty()) {
            log.info("No data to aggregate for date: {}", date);
            return;
        }

        for (AiCostDailySummary agg : aggregates) {
            AiCostDailySummary existing = summaryMapper.selectOne(
                    new LambdaQueryWrapper<AiCostDailySummary>()
                            .eq(AiCostDailySummary::getStatDate, date)
                            .eq(AiCostDailySummary::getTenantId, agg.getTenantId())
                            .eq(AiCostDailySummary::getShopId, agg.getShopId())
                            .eq(AiCostDailySummary::getScene, agg.getScene())
                            .eq(AiCostDailySummary::getModelCode, agg.getModelCode())
                            .last("LIMIT 1")
            );

            BigDecimal estimatedCost = BigDecimal.valueOf(agg.getTotalTokens())
                    .multiply(COST_PER_TOKEN)
                    .setScale(6, RoundingMode.HALF_UP);

            if (existing != null) {
                existing.setRequestCount(agg.getRequestCount());
                existing.setSuccessCount(agg.getSuccessCount());
                existing.setFailCount(agg.getFailCount());
                existing.setInputTokens(agg.getInputTokens());
                existing.setOutputTokens(agg.getOutputTokens());
                existing.setTotalTokens(agg.getTotalTokens());
                existing.setAvgLatencyMs(agg.getAvgLatencyMs());
                existing.setEstimatedCost(estimatedCost);
                summaryMapper.updateById(existing);
            } else {
                AiCostDailySummary summary = new AiCostDailySummary();
                summary.setStatDate(date);
                summary.setTenantId(agg.getTenantId());
                summary.setShopId(agg.getShopId());
                summary.setScene(agg.getScene());
                summary.setModelCode(agg.getModelCode());
                summary.setRequestCount(agg.getRequestCount());
                summary.setSuccessCount(agg.getSuccessCount());
                summary.setFailCount(agg.getFailCount());
                summary.setInputTokens(agg.getInputTokens());
                summary.setOutputTokens(agg.getOutputTokens());
                summary.setTotalTokens(agg.getTotalTokens());
                summary.setAvgLatencyMs(agg.getAvgLatencyMs());
                summary.setEstimatedCost(estimatedCost);
                summary.setCreatedAt(LocalDateTime.now());
                summaryMapper.insert(summary);
            }
        }
        log.info("Rebuilt {} cost summary records for date: {}", aggregates.size(), date);
    }

    /**
     * 查询成本汇总列表，支持多条件过滤
     *
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @param tenantId  租户 ID
     * @param scene     场景（可选）
     * @param modelCode 模型编码（可选）
     * @return 成本汇总列表
     */
    public List<AiCostDailySummary> listSummaries(LocalDate startDate, LocalDate endDate,
                                                   Long tenantId, String scene, String modelCode) {
        return summaryMapper.selectList(
                new LambdaQueryWrapper<AiCostDailySummary>()
                        .eq(AiCostDailySummary::getTenantId, tenantId)
                        .ge(startDate != null, AiCostDailySummary::getStatDate, startDate)
                        .le(endDate != null, AiCostDailySummary::getStatDate, endDate)
                        .eq(scene != null && !scene.isBlank(), AiCostDailySummary::getScene, scene)
                        .eq(modelCode != null && !modelCode.isBlank(), AiCostDailySummary::getModelCode, modelCode)
                        .orderByDesc(AiCostDailySummary::getStatDate)
        );
    }
}
