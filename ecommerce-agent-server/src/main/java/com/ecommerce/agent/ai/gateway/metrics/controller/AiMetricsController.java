package com.ecommerce.agent.ai.gateway.metrics.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.ecommerce.agent.ai.gateway.metrics.entity.AiCostDailySummary;
import com.ecommerce.agent.ai.gateway.metrics.service.AiCostSummaryService;
import com.ecommerce.agent.ai.gateway.metrics.service.AiDashboardService;
import com.ecommerce.agent.ai.gateway.metrics.service.AiQualityMetricService;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * AI 指标管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/ai/metrics")
@SaCheckRole("merchant")
@RequiredArgsConstructor
public class AiMetricsController {

    private final AiCostSummaryService costSummaryService;
    private final AiQualityMetricService qualityMetricService;
    private final AiDashboardService dashboardService;

    /**
     * 触发成本日汇总重建
     */
    @PostMapping("/costs/rebuild")
    public Result<Void> rebuildCosts(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        costSummaryService.rebuildDailySummary(date);
        return Result.ok(null);
    }

    /**
     * 查询成本汇总列表
     */
    @GetMapping("/costs")
    public Result<List<AiCostDailySummary>> listCosts(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String scene,
            @RequestParam(required = false) String modelCode) {
        Long tenantId = TenantContextHolder.getTenantId();
        return Result.ok(costSummaryService.listSummaries(startDate, endDate, tenantId, scene, modelCode));
    }

    /**
     * 获取质量指标
     */
    @GetMapping("/quality")
    public Result<Map<String, Object>> qualityMetrics(
            @RequestParam(required = false) Long shopId) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long resolvedShopId = shopId != null ? shopId : TenantContextHolder.getShopId();
        return Result.ok(qualityMetricService.getQualityMetrics(tenantId, resolvedShopId));
    }

    /**
     * 获取仪表盘数据（成本 + 质量）
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Long tenantId = TenantContextHolder.getTenantId();
        return Result.ok(dashboardService.getDashboard(startDate, endDate, tenantId));
    }
}
