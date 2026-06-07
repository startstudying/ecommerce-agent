package com.ecommerce.agent.ai.gateway.metrics.service;

import com.ecommerce.agent.ai.gateway.eval.mapper.EvalResultMapper;
import com.ecommerce.agent.ai.gateway.feedback.service.FeedbackQueryService;
import com.ecommerce.agent.ai.gateway.guardrail.service.GuardrailLogQueryService;
import com.ecommerce.agent.ai.gateway.model.service.ModelCallLogQueryService;
import com.ecommerce.agent.ai.gateway.trace.AiTraceQueryService;
import com.ecommerce.agent.ai.gateway.trace.ToolCallLogQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * AI 质量指标服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiQualityMetricService {

    private final EvalResultMapper evalResultMapper;
    private final FeedbackQueryService feedbackQueryService;
    private final GuardrailLogQueryService guardrailLogQueryService;
    private final ToolCallLogQueryService toolCallLogQueryService;
    private final ModelCallLogQueryService modelCallLogQueryService;
    private final AiTraceQueryService aiTraceQueryService;

    /**
     * 获取质量指标
     *
     * @param tenantId 租户 ID
     * @param shopId   店铺 ID（可选，null 则查整个租户）
     * @return 质量指标 Map
     */
    public Map<String, Object> getQualityMetrics(Long tenantId, Long shopId) {
        Map<String, Object> metrics = new HashMap<>();

        // 1. 意图准确率：actual_intent = expected_intent 的比例
        long intentMatch = evalResultMapper.countIntentMatch(tenantId);
        long intentTotal = evalResultMapper.countIntentTotal(tenantId);
        metrics.put("intentAccuracy", intentTotal > 0 ? (double) intentMatch / intentTotal : 0.0);

        // 2. 工具准确率：actual_tool = expected_tool 的比例
        long toolMatch = evalResultMapper.countToolMatch(tenantId);
        long toolTotal = evalResultMapper.countToolTotal(tenantId);
        metrics.put("toolAccuracy", toolTotal > 0 ? (double) toolMatch / toolTotal : 0.0);

        // 3. RAG 命中率：actual_doc_ids 不为空的比例
        long ragHit = evalResultMapper.countRagHit(tenantId);
        long ragTotal = evalResultMapper.countRagTotal(tenantId);
        metrics.put("ragHitRate", ragTotal > 0 ? (double) ragHit / ragTotal : 0.0);

        // 4. 用户好评率：rating >= 4 的比例
        if (shopId != null) {
            double satisfactionRate = feedbackQueryService.getSatisfactionRate(tenantId, shopId);
            metrics.put("feedbackGoodRate", satisfactionRate / 100.0);
        } else {
            long satisfied = feedbackQueryService.countSatisfied(tenantId);
            long total = feedbackQueryService.countByTenantId(tenantId);
            metrics.put("feedbackGoodRate", total > 0 ? (double) satisfied / total : 0.0);
        }

        // 5. 风险事件数：blocked = 1
        long riskEventCount = guardrailLogQueryService.countBlocked(tenantId);
        metrics.put("riskEventCount", riskEventCount);

        // 6. 工具失败率：success = false / total
        long toolFailCount = toolCallLogQueryService.countFailedByTenantId(tenantId, shopId);
        long toolLogTotal = toolCallLogQueryService.countByTenantId(tenantId, shopId);
        metrics.put("toolFailRate", toolLogTotal > 0 ? (double) toolFailCount / toolLogTotal : 0.0);

        // 7. 模型失败率：success = 0 / total
        long modelFailCount = modelCallLogQueryService.countFailed(tenantId, shopId);
        long modelLogTotal = modelCallLogQueryService.countTotal(tenantId, shopId);
        metrics.put("modelFailRate", modelLogTotal > 0 ? (double) modelFailCount / modelLogTotal : 0.0);

        // 8. 平均延迟：from ai_request_trace
        metrics.put("avgLatencyMs", aiTraceQueryService.getAvgLatency(tenantId, shopId));

        return metrics;
    }
}
