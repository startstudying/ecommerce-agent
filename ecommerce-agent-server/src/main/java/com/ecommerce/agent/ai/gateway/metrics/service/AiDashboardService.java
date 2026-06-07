package com.ecommerce.agent.ai.gateway.metrics.service;

import com.ecommerce.agent.ai.gateway.metrics.entity.AiCostDailySummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 仪表盘服务：聚合成本汇总与质量指标
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiDashboardService {

    private final AiCostSummaryService costSummaryService;
    private final AiQualityMetricService qualityMetricService;

    /**
     * 获取仪表盘数据：成本汇总 + 质量指标
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param tenantId  租户 ID
     * @return 仪表盘数据
     */
    public Map<String, Object> getDashboard(LocalDate startDate, LocalDate endDate, Long tenantId) {
        Map<String, Object> dashboard = new HashMap<>();

        // 成本汇总
        List<AiCostDailySummary> costs = costSummaryService.listSummaries(startDate, endDate, tenantId, null, null);
        dashboard.put("costs", costs);

        // 质量指标（tenant 级别，shopId 为 null）
        Map<String, Object> quality = qualityMetricService.getQualityMetrics(tenantId, null);
        dashboard.put("quality", quality);

        log.info("Dashboard loaded: tenantId={}, dateRange=[{}, {}], costRecords={}",
                tenantId, startDate, endDate, costs.size());
        return dashboard;
    }
}
