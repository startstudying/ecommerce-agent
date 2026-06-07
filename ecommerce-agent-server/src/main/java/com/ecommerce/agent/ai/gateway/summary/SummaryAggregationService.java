package com.ecommerce.agent.ai.gateway.summary;

import com.ecommerce.agent.ai.gateway.summary.mapper.AiMetricDailySummaryMapper;
import com.ecommerce.agent.ai.gateway.summary.mapper.MerchantDashboardSummaryMapper;
import com.ecommerce.agent.ai.gateway.summary.mapper.RagQualityDailySummaryMapper;
import com.ecommerce.agent.ai.gateway.summary.mapper.ToolCallDailySummaryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * CQRS 汇总聚合服务
 * <p>
 * 每个聚合方法使用 INSERT ... SELECT 从源表写入汇总表。
 * 幂等保证：先 DELETE 当天已有数据，再 INSERT。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SummaryAggregationService {

    private final MerchantDashboardSummaryMapper merchantSummaryMapper;
    private final AiMetricDailySummaryMapper aiMetricSummaryMapper;
    private final ToolCallDailySummaryMapper toolCallSummaryMapper;
    private final RagQualityDailySummaryMapper ragQualitySummaryMapper;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ==================== 商户仪表盘汇总 ====================

    /**
     * 聚合商户仪表盘数据（单个租户+店铺）
     */
    @Transactional(rollbackFor = Exception.class)
    public void aggregateMerchantDashboard(Long tenantId, Long shopId, LocalDate date) {
        String dateStr = date.format(DATE_FMT);
        LocalDateTime now = LocalDateTime.now();

        merchantSummaryMapper.deleteByDateAndShop(tenantId, shopId, dateStr);
        merchantSummaryMapper.aggregateFromSources(tenantId, shopId, dateStr, now);

        log.info("Aggregated merchant dashboard summary: tenant={}, shop={}, date={}", tenantId, shopId, dateStr);
    }

    // ==================== AI 指标汇总 ====================

    /**
     * 聚合 AI 指标数据（单个租户）
     */
    @Transactional(rollbackFor = Exception.class)
    public void aggregateAiMetrics(Long tenantId, LocalDate date) {
        String dateStr = date.format(DATE_FMT);
        LocalDateTime now = LocalDateTime.now();

        aiMetricSummaryMapper.deleteByTenantAndDate(tenantId, dateStr);
        aiMetricSummaryMapper.aggregateFromSources(tenantId, dateStr, now);

        log.info("Aggregated AI metric summary: tenant={}, date={}", tenantId, dateStr);
    }

    // ==================== 工具调用汇总 ====================

    /**
     * 聚合工具调用数据（单个租户）
     */
    @Transactional(rollbackFor = Exception.class)
    public void aggregateToolCalls(Long tenantId, LocalDate date) {
        String dateStr = date.format(DATE_FMT);
        LocalDateTime now = LocalDateTime.now();

        toolCallSummaryMapper.deleteByTenantAndDate(tenantId, dateStr);
        toolCallSummaryMapper.aggregateFromSources(tenantId, dateStr, now);

        log.info("Aggregated tool call summary: tenant={}, date={}", tenantId, dateStr);
    }

    // ==================== RAG 质量汇总 ====================

    /**
     * 聚合 RAG 质量数据（单个租户）
     */
    @Transactional(rollbackFor = Exception.class)
    public void aggregateRagQuality(Long tenantId, LocalDate date) {
        String dateStr = date.format(DATE_FMT);
        LocalDateTime now = LocalDateTime.now();

        ragQualitySummaryMapper.deleteByTenantAndDate(tenantId, dateStr);
        ragQualitySummaryMapper.aggregateFromSources(tenantId, dateStr, now);

        log.info("Aggregated RAG quality summary: tenant={}, date={}", tenantId, dateStr);
    }

    // ==================== 全量聚合 ====================

    /**
     * 聚合所有租户的汇总数据（指定日期）
     */
    @Transactional(rollbackFor = Exception.class)
    public void aggregateAll(LocalDate date) {
        log.info("Starting full aggregation for date: {}", date);

        List<Long> tenantIds = merchantSummaryMapper.selectAllTenantIds();
        if (tenantIds == null || tenantIds.isEmpty()) {
            log.info("No tenants found for aggregation");
            return;
        }

        for (Long tenantId : tenantIds) {
            try {
                aggregateAiMetrics(tenantId, date);
                aggregateToolCalls(tenantId, date);
                aggregateRagQuality(tenantId, date);

                // 商户仪表盘按店铺聚合
                List<Long> shopIds = merchantSummaryMapper.selectShopIdsByTenant(tenantId);
                if (shopIds != null) {
                    for (Long shopId : shopIds) {
                        aggregateMerchantDashboard(tenantId, shopId, date);
                    }
                }
            } catch (Exception e) {
                log.error("Failed to aggregate for tenant={}: {}", tenantId, e.getMessage(), e);
            }
        }

        log.info("Full aggregation completed for date: {}", date);
    }

    /**
     * 批量重算日期范围内的所有汇总
     */
    @Transactional(rollbackFor = Exception.class)
    public void recalculateAll(LocalDate startDate, LocalDate endDate) {
        log.info("Recalculating summaries from {} to {}", startDate, endDate);

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            aggregateAll(current);
            current = current.plusDays(1);
        }

        log.info("Recalculation completed from {} to {}", startDate, endDate);
    }
}
