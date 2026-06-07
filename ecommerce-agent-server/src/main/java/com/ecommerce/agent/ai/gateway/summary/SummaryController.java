package com.ecommerce.agent.ai.gateway.summary;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.ai.gateway.summary.entity.AiMetricDailySummary;
import com.ecommerce.agent.ai.gateway.summary.entity.MerchantDashboardSummary;
import com.ecommerce.agent.ai.gateway.summary.entity.RagQualityDailySummary;
import com.ecommerce.agent.ai.gateway.summary.entity.ToolCallDailySummary;
import com.ecommerce.agent.ai.gateway.summary.mapper.AiMetricDailySummaryMapper;
import com.ecommerce.agent.ai.gateway.summary.mapper.MerchantDashboardSummaryMapper;
import com.ecommerce.agent.ai.gateway.summary.mapper.RagQualityDailySummaryMapper;
import com.ecommerce.agent.ai.gateway.summary.mapper.ToolCallDailySummaryMapper;
import com.ecommerce.agent.common.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * CQRS 汇总查询管理 API
 */
@Slf4j
@RestController
@RequestMapping("/admin/summary")
@RequiredArgsConstructor
public class SummaryController {

    private final MerchantDashboardSummaryMapper merchantSummaryMapper;
    private final AiMetricDailySummaryMapper aiMetricSummaryMapper;
    private final ToolCallDailySummaryMapper toolCallSummaryMapper;
    private final RagQualityDailySummaryMapper ragQualitySummaryMapper;
    private final SummaryAggregationService summaryAggregationService;

    /**
     * 查询商户仪表盘汇总
     */
    @GetMapping("/merchant")
    public Result<List<MerchantDashboardSummary>> getMerchantSummary(
            @RequestParam Long tenantId,
            @RequestParam Long shopId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<MerchantDashboardSummary> list = merchantSummaryMapper.selectList(
                new LambdaQueryWrapper<MerchantDashboardSummary>()
                        .eq(MerchantDashboardSummary::getTenantId, tenantId)
                        .eq(MerchantDashboardSummary::getShopId, shopId)
                        .eq(MerchantDashboardSummary::getSummaryDate, date.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .orderByDesc(MerchantDashboardSummary::getId)
        );
        return Result.ok(list);
    }

    /**
     * 查询 AI 指标汇总
     */
    @GetMapping("/ai-metrics")
    public Result<List<AiMetricDailySummary>> getAiMetricSummary(
            @RequestParam Long tenantId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<AiMetricDailySummary> list = aiMetricSummaryMapper.selectList(
                new LambdaQueryWrapper<AiMetricDailySummary>()
                        .eq(AiMetricDailySummary::getTenantId, tenantId)
                        .eq(AiMetricDailySummary::getSummaryDate, date.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .orderByDesc(AiMetricDailySummary::getId)
        );
        return Result.ok(list);
    }

    /**
     * 查询工具调用汇总
     */
    @GetMapping("/tool-calls")
    public Result<List<ToolCallDailySummary>> getToolCallSummary(
            @RequestParam Long tenantId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<ToolCallDailySummary> list = toolCallSummaryMapper.selectList(
                new LambdaQueryWrapper<ToolCallDailySummary>()
                        .eq(ToolCallDailySummary::getTenantId, tenantId)
                        .eq(ToolCallDailySummary::getSummaryDate, date.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .orderByDesc(ToolCallDailySummary::getCallCount)
        );
        return Result.ok(list);
    }

    /**
     * 查询 RAG 质量汇总
     */
    @GetMapping("/rag-quality")
    public Result<List<RagQualityDailySummary>> getRagQualitySummary(
            @RequestParam Long tenantId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<RagQualityDailySummary> list = ragQualitySummaryMapper.selectList(
                new LambdaQueryWrapper<RagQualityDailySummary>()
                        .eq(RagQualityDailySummary::getTenantId, tenantId)
                        .eq(RagQualityDailySummary::getSummaryDate, date.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        .orderByDesc(RagQualityDailySummary::getId)
        );
        return Result.ok(list);
    }

    /**
     * 触发汇总重算（日期范围）
     */
    @PostMapping("/recalculate")
    public Result<Void> recalculate(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        log.info("Recalculate summaries requested: startDate={}, endDate={}", startDate, endDate);
        summaryAggregationService.recalculateAll(startDate, endDate);
        return Result.ok(null);
    }
}
