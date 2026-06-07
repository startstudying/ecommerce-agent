package com.ecommerce.agent.tenant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.ai.gateway.feedback.api.FeedbackQueryApi;
import com.ecommerce.agent.ai.gateway.trace.api.AiTraceQueryApi;
import com.ecommerce.agent.entity.AiRequestTrace;
import com.ecommerce.agent.entity.CustomerServiceTicket;
import com.ecommerce.agent.entity.RiskEvent;
import com.ecommerce.agent.mapper.AgentSessionMapper;
import com.ecommerce.agent.mapper.CustomerServiceTicketMapper;
import com.ecommerce.agent.mapper.RiskEventMapper;
import com.ecommerce.agent.tenant.dto.TrialDashboardDTO;
import com.ecommerce.agent.tenant.dto.TrialMerchantDTO;
import com.ecommerce.agent.tenant.entity.Tenant;
import com.ecommerce.agent.tenant.mapper.TenantMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 平台试用运营看板服务
 * 聚合所有试用商户的数据，供平台管理员查看
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrialAdminService {

    private final TenantMapper tenantMapper;
    private final AiTraceQueryApi aiTraceQueryService;
    private final CustomerServiceTicketMapper customerServiceTicketMapper;
    private final FeedbackQueryApi feedbackQueryService;
    private final AgentSessionMapper agentSessionMapper;
    private final RiskEventMapper riskEventMapper;

    /**
     * 获取试用统计概览
     */
    public TrialDashboardDTO getStats() {
        TrialDashboardDTO dto = new TrialDashboardDTO();
        LocalDateTime now = LocalDateTime.now();

        // 1. 试用商户总数（ACTIVE）
        List<Tenant> activeTrials = tenantMapper.selectList(
                new LambdaQueryWrapper<Tenant>()
                        .eq(Tenant::getTrialStatus, "ACTIVE")
                        .eq(Tenant::getDeleted, 0)
        );
        dto.setActiveTrialCount(activeTrials.size());

        // 2. 活跃商户数量（近 7 天有 Trace 的试用商户）
        LocalDateTime sevenDaysAgo = now.minusDays(7);
        Set<Long> activeMerchantIds = Set.of();
        if (!activeTrials.isEmpty()) {
            List<Long> trialTenantIds = activeTrials.stream().map(Tenant::getId).toList();
            activeMerchantIds = aiTraceQueryService.getActiveMerchantIds(trialTenantIds, sevenDaysAgo);
        }
        dto.setActiveMerchantCount(activeMerchantIds.size());

        // 3. 试用即将到期商户（3 天内到期）
        LocalDateTime threeDaysLater = now.plusDays(3);
        long expiringCount = activeTrials.stream()
                .filter(t -> t.getTrialEndAt() != null && t.getTrialEndAt().isBefore(threeDaysLater))
                .count();
        dto.setExpiringCount((int) expiringCount);

        // 4. 总会话数（所有试用商户累计）
        Long totalSessions = 0L;
        if (!activeTrials.isEmpty()) {
            List<Long> trialTenantIds = activeTrials.stream().map(Tenant::getId).toList();
            totalSessions = aiTraceQueryService.countTracesByTenantIds(trialTenantIds);
        }
        dto.setTotalSessions(totalSessions);

        // 5. 总 Token 成本
        BigDecimal totalCost = BigDecimal.ZERO;
        if (!activeTrials.isEmpty()) {
            List<Long> trialTenantIds = activeTrials.stream().map(Tenant::getId).toList();
            for (Long tid : trialTenantIds) {
                List<AiRequestTrace> traces = aiTraceQueryService.listTracesByTenantId(tid);
                for (AiRequestTrace t : traces) {
                    totalCost = totalCost.add(t.getTotalCost() != null ? t.getTotalCost() : BigDecimal.ZERO);
                }
            }
        }
        dto.setTotalTokenCost(totalCost);

        // 6. 平均满意率
        Double avgSatisfaction = 0.0;
        if (!activeTrials.isEmpty()) {
            List<Long> trialTenantIds = activeTrials.stream().map(Tenant::getId).toList();
            avgSatisfaction = feedbackQueryService.getSatisfactionRate(trialTenantIds);
        }
        dto.setAvgSatisfactionRate(avgSatisfaction);

        // 7. 人工接管率
        Double takeoverRate = 0.0;
        if (totalSessions > 0 && !activeTrials.isEmpty()) {
            List<Long> trialTenantIds = activeTrials.stream().map(Tenant::getId).toList();
            Long ticketCount = customerServiceTicketMapper.selectCount(
                    new LambdaQueryWrapper<CustomerServiceTicket>()
                            .in(CustomerServiceTicket::getTenantId, trialTenantIds)
            );
            takeoverRate = Math.round(ticketCount * 1000.0 / totalSessions) / 10.0;
        }
        dto.setHumanTakeoverRate(takeoverRate);

        // 8. 失败最多的场景
        String topFailureScene = findTopFailureScene(activeTrials);
        dto.setTopFailureScene(topFailureScene);

        // 9. 高风险事件数量
        Long highRiskCount = riskEventMapper.selectCount(
                new LambdaQueryWrapper<RiskEvent>()
                        .in(RiskEvent::getRiskLevel, "HIGH", "CRITICAL")
        );
        dto.setHighRiskEventCount(highRiskCount.intValue());

        return dto;
    }

    /**
     * 获取试用商户列表（分页）
     */
    public Map<String, Object> getMerchantList(int page, int size) {
        // 分页查询试用商户
        Page<Tenant> pageParam = new Page<>(page, size);
        Page<Tenant> tenantPage = tenantMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Tenant>()
                        .eq(Tenant::getTrialStatus, "ACTIVE")
                        .eq(Tenant::getDeleted, 0)
                        .orderByDesc(Tenant::getCreatedAt)
        );

        List<Tenant> tenants = tenantPage.getRecords();
        List<TrialMerchantDTO> merchantList = new ArrayList<>();

        for (Tenant tenant : tenants) {
            TrialMerchantDTO dto = buildMerchantDTO(tenant);
            merchantList.add(dto);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", merchantList);
        result.put("total", tenantPage.getTotal());
        result.put("page", page);
        result.put("size", size);
        return result;
    }

    /**
     * 构建单个试用商户 DTO
     */
    private TrialMerchantDTO buildMerchantDTO(Tenant tenant) {
        TrialMerchantDTO dto = new TrialMerchantDTO();
        dto.setTenantId(tenant.getId());
        dto.setTenantCode(tenant.getTenantCode());
        dto.setTenantName(tenant.getTenantName());
        dto.setContactName(tenant.getContactName());
        dto.setContactPhone(tenant.getContactPhone());
        dto.setTrialStatus(tenant.getTrialStatus());
        dto.setTrialPlan(tenant.getTrialPlan());
        dto.setTrialStartAt(tenant.getTrialStartAt());
        dto.setTrialEndAt(tenant.getTrialEndAt());

        // 剩余天数
        if (tenant.getTrialEndAt() != null) {
            long days = Duration.between(LocalDateTime.now(), tenant.getTrialEndAt()).toDays();
            dto.setDaysRemaining(Math.max(0, days));
        } else {
            dto.setDaysRemaining(0L);
        }

        // 会话数和 Token 消耗
        Long tenantId = tenant.getId();
        Long sessionCount = aiTraceQueryService.countByTenantId(tenantId);
        dto.setTotalSessions(sessionCount.intValue());

        List<AiRequestTrace> traces = aiTraceQueryService.listTracesByTenantId(tenantId);
        int totalTokens = traces.stream()
                .mapToInt(t -> t.getTotalTokens() != null ? t.getTotalTokens() : 0)
                .sum();
        BigDecimal tokenCost = traces.stream()
                .map(t -> t.getTotalCost() != null ? t.getTotalCost() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setTotalTokens(totalTokens);
        dto.setTokenCost(tokenCost);

        // 满意率
        Long feedbackCount = feedbackQueryService.countByTenantId(tenantId);
        if (feedbackCount > 0) {
            Long satisfied = feedbackQueryService.countSatisfied(tenantId);
            dto.setSatisfactionRate(Math.round(satisfied * 1000.0 / feedbackCount) / 10.0);
        } else {
            dto.setSatisfactionRate(0.0);
        }

        // 最后活跃时间
        LocalDateTime lastActiveAt = aiTraceQueryService.getLastActiveTime(tenantId);
        if (lastActiveAt != null) {
            dto.setLastActiveAt(lastActiveAt);
        }

        return dto;
    }

    /**
     * 找到失败最多的场景
     */
    private String findTopFailureScene(List<Tenant> activeTrials) {
        if (activeTrials.isEmpty()) {
            return null;
        }
        List<Long> trialTenantIds = activeTrials.stream().map(Tenant::getId).toList();
        return aiTraceQueryService.findTopFailureScene(trialTenantIds);
    }
}
