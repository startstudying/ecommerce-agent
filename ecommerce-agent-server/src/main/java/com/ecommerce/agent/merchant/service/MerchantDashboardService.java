package com.ecommerce.agent.merchant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.ai.gateway.feedback.api.FeedbackApi;
import com.ecommerce.agent.billing.dto.SubscriptionDTO;
import com.ecommerce.agent.billing.service.SubscriptionService;
import com.ecommerce.agent.billing.service.UsageLimitService;
import com.ecommerce.agent.entity.AgentSession;
import com.ecommerce.agent.entity.AfterSale;
import com.ecommerce.agent.entity.AiRequestTrace;
import com.ecommerce.agent.entity.AiTraceStep;
import com.ecommerce.agent.entity.AgentToolLog;
import com.ecommerce.agent.entity.CustomerServiceTicket;
import com.ecommerce.agent.entity.RiskEvent;
import com.ecommerce.agent.entity.TokenUsageLog;
import com.ecommerce.agent.mapper.AgentSessionMapper;
import com.ecommerce.agent.mapper.AfterSaleMapper;
import com.ecommerce.agent.mapper.AiRequestTraceMapper;
import com.ecommerce.agent.mapper.AiTraceStepMapper;
import com.ecommerce.agent.mapper.AgentToolLogMapper;
import com.ecommerce.agent.mapper.CustomerServiceTicketMapper;
import com.ecommerce.agent.mapper.RiskEventMapper;
import com.ecommerce.agent.mapper.TokenUsageLogMapper;
import com.ecommerce.agent.merchant.dto.DashboardStatsDTO;
import com.ecommerce.agent.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商户看板数据聚合服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantDashboardService {

    private final OrderService orderService;
    private final SubscriptionService subscriptionService;
    private final UsageLimitService usageLimitService;

    private final AgentSessionMapper agentSessionMapper;
    private final TokenUsageLogMapper tokenUsageLogMapper;
    private final AfterSaleMapper afterSaleMapper;
    private final RiskEventMapper riskEventMapper;
    private final AiRequestTraceMapper aiRequestTraceMapper;
    private final CustomerServiceTicketMapper customerServiceTicketMapper;
    private final AiTraceStepMapper aiTraceStepMapper;
    private final AgentToolLogMapper agentToolLogMapper;
    private final FeedbackApi feedbackApi;

    /**
     * 获取商户看板统计数据
     */
    public DashboardStatsDTO getDashboardStats(Long tenantId, Long shopId) {
        DashboardStatsDTO stats = new DashboardStatsDTO();
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        // 今日订单数
        stats.setTodayOrders((int) orderService.getTodayOrderCount(tenantId, shopId));

        // 今日销售额
        stats.setTodaySales(orderService.getTodaySalesAmount(tenantId, shopId));

        // Agent 会话数
        stats.setTodayAgentSessions(countTodayAgentSessions(tenantId, shopId, todayStart, todayEnd));

        // Agent 自动解决率
        stats.setAgentResolutionRate(calculateResolutionRate(tenantId, shopId));

        // 售后申请数
        stats.setPendingAfterSales(countTodayAfterSales(tenantId, shopId, todayStart, todayEnd));

        // Token 消耗
        stats.setTodayTokenUsage(sumTodayTokenUsage(tenantId, shopId, todayStart, todayEnd));

        // 套餐剩余额度
        stats.setRemainingAgentChats(usageLimitService.getRemainingAgentChats(tenantId));

        // 风险事件数
        stats.setTodayRiskEvents(countTodayRiskEvents(todayStart, todayEnd));

        // 套餐信息
        SubscriptionDTO subscription = subscriptionService.getSubscriptionInfo(tenantId);
        if (subscription != null) {
            stats.setPlanName(subscription.getPlanName());
            stats.setPlanExpireDate(subscription.getEndDate());
        }

        // === Phase 6 新增指标 ===

        // 自动回答次数
        stats.setAutoAnswerCount(countAutoAnswers(tenantId, shopId, todayStart, todayEnd));

        // 人工接管次数
        stats.setHumanTakeoverCount(countHumanTakeovers(tenantId, shopId, todayStart, todayEnd));

        // 知识库命中率
        stats.setKnowledgeHitRate(calculateKnowledgeHitRate(tenantId, shopId, todayStart, todayEnd));

        // 商品推荐次数
        stats.setProductRecommendCount(countProductRecommends(tenantId, shopId, todayStart, todayEnd));

        // 用户满意率
        stats.setUserSatisfactionRate(calculateSatisfactionRate(tenantId, shopId, todayStart, todayEnd));

        // 平均响应时间
        stats.setAvgResponseTime(calculateAvgResponseTime(tenantId, shopId, todayStart, todayEnd));

        // === Phase 26: 运营看板新增指标 ===
        stats.setHotQuestions(getHotQuestions(tenantId, shopId, todayStart, todayEnd));
        stats.setHotProducts(getHotProducts(tenantId, shopId, todayStart, todayEnd));
        stats.setUnresolvedQuestionCount(countUnresolvedQuestions(tenantId, shopId));
        stats.setOptimizationSuggestions(generateOptimizationSuggestions(stats));

        return stats;
    }

    /**
     * 今日 Agent 会话数
     */
    private int countTodayAgentSessions(Long tenantId, Long shopId,
                                         LocalDateTime todayStart, LocalDateTime todayEnd) {
        Long count = agentSessionMapper.selectCount(
                new LambdaQueryWrapper<AgentSession>()
                        .eq(AgentSession::getTenantId, tenantId)
                        .eq(AgentSession::getShopId, shopId)
                        .between(AgentSession::getCreatedAt, todayStart, todayEnd)
        );
        return count.intValue();
    }

    /**
     * Agent 自动解决率：status=CLOSED 的会话占总会话的比例
     */
    private double calculateResolutionRate(Long tenantId, Long shopId) {
        Long total = agentSessionMapper.selectCount(
                new LambdaQueryWrapper<AgentSession>()
                        .eq(AgentSession::getTenantId, tenantId)
                        .eq(AgentSession::getShopId, shopId)
        );
        if (total == 0) {
            return 0.0;
        }
        Long closed = agentSessionMapper.selectCount(
                new LambdaQueryWrapper<AgentSession>()
                        .eq(AgentSession::getTenantId, tenantId)
                        .eq(AgentSession::getShopId, shopId)
                        .eq(AgentSession::getStatus, "CLOSED")
        );
        return Math.round(closed * 1000.0 / total) / 10.0; // 保留一位小数
    }

    /**
     * 今日售后申请数
     */
    private int countTodayAfterSales(Long tenantId, Long shopId,
                                      LocalDateTime todayStart, LocalDateTime todayEnd) {
        Long count = afterSaleMapper.selectCount(
                new LambdaQueryWrapper<AfterSale>()
                        .eq(AfterSale::getTenantId, tenantId)
                        .eq(AfterSale::getShopId, shopId)
                        .between(AfterSale::getCreatedAt, todayStart, todayEnd)
        );
        return count.intValue();
    }

    /**
     * 今日 Token 消耗总量
     */
    private int sumTodayTokenUsage(Long tenantId, Long shopId,
                                    LocalDateTime todayStart, LocalDateTime todayEnd) {
        List<TokenUsageLog> logs = tokenUsageLogMapper.selectList(
                new LambdaQueryWrapper<TokenUsageLog>()
                        .eq(TokenUsageLog::getTenantId, tenantId)
                        .eq(TokenUsageLog::getShopId, shopId)
                        .between(TokenUsageLog::getCreatedAt, todayStart, todayEnd)
                        .select(TokenUsageLog::getTotalTokens)
        );
        return logs.stream()
                .mapToInt(log -> log.getTotalTokens() != null ? log.getTotalTokens() : 0)
                .sum();
    }

    /**
     * 今日风险事件数（risk_event 表无 tenant_id，统计全局今日事件）
     */
    private int countTodayRiskEvents(LocalDateTime todayStart, LocalDateTime todayEnd) {
        Long count = riskEventMapper.selectCount(
                new LambdaQueryWrapper<RiskEvent>()
                        .between(RiskEvent::getCreatedAt, todayStart, todayEnd)
        );
        return count.intValue();
    }

    /**
     * 自动回答次数：ai_request_trace 中今日 success=true 的请求数
     */
    private int countAutoAnswers(Long tenantId, Long shopId,
                                  LocalDateTime todayStart, LocalDateTime todayEnd) {
        Long count = aiRequestTraceMapper.selectCount(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .eq(AiRequestTrace::getTenantId, tenantId)
                        .eq(AiRequestTrace::getShopId, shopId)
                        .eq(AiRequestTrace::getSuccess, true)
                        .between(AiRequestTrace::getCreatedAt, todayStart, todayEnd)
        );
        return count.intValue();
    }

    /**
     * 人工接管次数：customer_service_ticket 中今日创建的工单数
     */
    private int countHumanTakeovers(Long tenantId, Long shopId,
                                     LocalDateTime todayStart, LocalDateTime todayEnd) {
        Long count = customerServiceTicketMapper.selectCount(
                new LambdaQueryWrapper<CustomerServiceTicket>()
                        .eq(CustomerServiceTicket::getTenantId, tenantId)
                        .eq(CustomerServiceTicket::getShopId, shopId)
                        .between(CustomerServiceTicket::getCreatedAt, todayStart, todayEnd)
        );
        return count.intValue();
    }

    /**
     * 知识库命中率：KNOWLEDGE_SEARCH 步骤中 success=true 的比例
     * 通过 ai_request_trace 子查询限定租户范围
     */
    private double calculateKnowledgeHitRate(Long tenantId, Long shopId,
                                              LocalDateTime todayStart, LocalDateTime todayEnd) {
        // 先获取该租户今日的 traceId 列表
        List<String> traceIds = aiRequestTraceMapper.selectList(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .eq(AiRequestTrace::getTenantId, tenantId)
                        .eq(AiRequestTrace::getShopId, shopId)
                        .between(AiRequestTrace::getCreatedAt, todayStart, todayEnd)
                        .select(AiRequestTrace::getTraceId)
        ).stream().map(AiRequestTrace::getTraceId).toList();

        if (traceIds.isEmpty()) {
            return 0.0;
        }

        // 统计 KNOWLEDGE_SEARCH 步骤总数
        Long total = aiTraceStepMapper.selectCount(
                new LambdaQueryWrapper<AiTraceStep>()
                        .in(AiTraceStep::getTraceId, traceIds)
                        .like(AiTraceStep::getStepType, "KNOWLEDGE_SEARCH")
        );
        if (total == 0) {
            return 0.0;
        }

        // 统计 KNOWLEDGE_SEARCH 成功数
        Long hit = aiTraceStepMapper.selectCount(
                new LambdaQueryWrapper<AiTraceStep>()
                        .in(AiTraceStep::getTraceId, traceIds)
                        .like(AiTraceStep::getStepType, "KNOWLEDGE_SEARCH")
                        .eq(AiTraceStep::getSuccess, true)
        );
        return Math.round(hit * 1000.0 / total) / 10.0;
    }

    /**
     * 商品推荐次数：agent_tool_log 中 tool_name='product-query' 的今日调用数
     */
    private int countProductRecommends(Long tenantId, Long shopId,
                                        LocalDateTime todayStart, LocalDateTime todayEnd) {
        Long count = agentToolLogMapper.selectCount(
                new LambdaQueryWrapper<AgentToolLog>()
                        .eq(AgentToolLog::getTenantId, tenantId)
                        .eq(AgentToolLog::getShopId, shopId)
                        .eq(AgentToolLog::getToolName, "product-query")
                        .between(AgentToolLog::getCreatedAt, todayStart, todayEnd)
        );
        return count.intValue();
    }

    /**
     * 用户满意率：ai_quality_feedback 中 rating >= 4 的比例
     */
    private double calculateSatisfactionRate(Long tenantId, Long shopId,
                                              LocalDateTime todayStart, LocalDateTime todayEnd) {
        return feedbackApi.getSatisfactionRate(tenantId, shopId, todayStart, todayEnd);
    }

    /**
     * 平均响应时间（毫秒）
     */
    private long calculateAvgResponseTime(Long tenantId, Long shopId,
                                           LocalDateTime todayStart, LocalDateTime todayEnd) {
        List<AiRequestTrace> traces = aiRequestTraceMapper.selectList(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .eq(AiRequestTrace::getTenantId, tenantId)
                        .eq(AiRequestTrace::getShopId, shopId)
                        .between(AiRequestTrace::getCreatedAt, todayStart, todayEnd)
                        .select(AiRequestTrace::getLatencyMs)
                        .isNotNull(AiRequestTrace::getLatencyMs)
        );
        if (traces.isEmpty()) {
            return 0L;
        }
        return (long) traces.stream()
                .mapToLong(t -> t.getLatencyMs() != null ? t.getLatencyMs() : 0L)
                .average()
                .orElse(0.0);
    }

    /**
     * 热门咨询问题 TOP 5：从 ai_request_trace 中统计出现频率最高的用户输入
     */
    private List<DashboardStatsDTO.HotQuestionDTO> getHotQuestions(Long tenantId, Long shopId,
                                                                    LocalDateTime todayStart, LocalDateTime todayEnd) {
        List<AiRequestTrace> traces = aiRequestTraceMapper.selectList(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .eq(AiRequestTrace::getTenantId, tenantId)
                        .eq(AiRequestTrace::getShopId, shopId)
                        .between(AiRequestTrace::getCreatedAt, todayStart, todayEnd)
                        .isNotNull(AiRequestTrace::getUserInput)
                        .select(AiRequestTrace::getUserInput)
        );

        Map<String, Long> questionCounts = traces.stream()
                .map(t -> t.getUserInput() != null ? t.getUserInput().trim() : "")
                .filter(q -> !q.isEmpty())
                .collect(Collectors.groupingBy(q -> q.length() > 50 ? q.substring(0, 50) + "..." : q,
                        Collectors.counting()));

        return questionCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> {
                    DashboardStatsDTO.HotQuestionDTO dto = new DashboardStatsDTO.HotQuestionDTO();
                    dto.setQuestion(e.getKey());
                    dto.setCount(e.getValue().intValue());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 热门推荐商品 TOP 5：从 agent_tool_log 中统计 product-query 调用涉及的商品
     */
    private List<DashboardStatsDTO.HotProductDTO> getHotProducts(Long tenantId, Long shopId,
                                                                  LocalDateTime todayStart, LocalDateTime todayEnd) {
        List<AgentToolLog> logs = agentToolLogMapper.selectList(
                new LambdaQueryWrapper<AgentToolLog>()
                        .eq(AgentToolLog::getTenantId, tenantId)
                        .eq(AgentToolLog::getShopId, shopId)
                        .eq(AgentToolLog::getToolName, "product-query")
                        .between(AgentToolLog::getCreatedAt, todayStart, todayEnd)
                        .select(AgentToolLog::getInputJson)
        );

        Map<String, Long> productCounts = logs.stream()
                .map(l -> l.getInputJson() != null ? l.getInputJson() : "")
                .filter(json -> !json.isEmpty())
                .collect(Collectors.groupingBy(json -> {
                    // 尝试从 JSON 中提取关键词，截取前 30 字符作为标识
                    return json.length() > 30 ? json.substring(0, 30) : json;
                }, Collectors.counting()));

        return productCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> {
                    DashboardStatsDTO.HotProductDTO dto = new DashboardStatsDTO.HotProductDTO();
                    dto.setProductName(e.getKey());
                    dto.setRecommendCount(e.getValue().intValue());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 未解决问题数：customer_service_ticket 中 status < 4（待处理/处理中/待回复）的工单数
     */
    private int countUnresolvedQuestions(Long tenantId, Long shopId) {
        Long count = customerServiceTicketMapper.selectCount(
                new LambdaQueryWrapper<CustomerServiceTicket>()
                        .eq(CustomerServiceTicket::getTenantId, tenantId)
                        .eq(CustomerServiceTicket::getShopId, shopId)
                        .lt(CustomerServiceTicket::getStatus, 4)
        );
        return count.intValue();
    }

    /**
     * Agent 优化建议：根据当前指标生成改进建议
     */
    private List<String> generateOptimizationSuggestions(DashboardStatsDTO stats) {
        List<String> suggestions = new ArrayList<>();

        if (stats.getAgentResolutionRate() < 60) {
            suggestions.add("Agent自动解决率偏低（" + stats.getAgentResolutionRate() + "%），建议优化知识库内容和Agent Prompt。");
        }
        if (stats.getKnowledgeHitRate() < 50) {
            suggestions.add("知识库命中率较低（" + stats.getKnowledgeHitRate() + "%），建议补充FAQ和常见问题文档。");
        }
        if (stats.getHumanTakeoverCount() > stats.getAutoAnswerCount() * 0.3 && stats.getAutoAnswerCount() > 0) {
            suggestions.add("人工接管率过高，建议分析接管原因并增强Agent在相关场景的回答能力。");
        }
        if (stats.getAvgResponseTime() > 5000) {
            suggestions.add("平均响应时间较长（" + stats.getAvgResponseTime() + "ms），建议检查模型配置或升级模型。");
        }
        if (stats.getUserSatisfactionRate() < 70 && stats.getUserSatisfactionRate() > 0) {
            suggestions.add("用户满意率偏低（" + stats.getUserSatisfactionRate() + "%），建议收集差评反馈并改进回答质量。");
        }
        if (stats.getTodayRiskEvents() > 5) {
            suggestions.add("今日风险事件较多（" + stats.getTodayRiskEvents() + "个），建议检查Guardrail规则配置。");
        }
        if (stats.getUnresolvedQuestionCount() > 10) {
            suggestions.add("未解决问题积压（" + stats.getUnresolvedQuestionCount() + "个），建议安排客服及时处理。");
        }
        if (suggestions.isEmpty()) {
            suggestions.add("各项指标运行正常，请继续保持。");
        }
        return suggestions;
    }
}
