package com.ecommerce.agent.billing.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.agent.billing.dto.SubscriptionDTO;
import com.ecommerce.agent.billing.dto.UsageStatsDTO;
import com.ecommerce.agent.billing.entity.PackagePlan;
import com.ecommerce.agent.billing.entity.Subscription;
import com.ecommerce.agent.billing.mapper.SubscriptionMapper;
import com.ecommerce.agent.billing.service.*;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 订阅服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl extends ServiceImpl<SubscriptionMapper, Subscription> implements SubscriptionService {

    private final PackagePlanService packagePlanService;
    private final UsageService usageService;

    @Override
    public Subscription getCurrentSubscription(Long tenantId) {
        return baseMapper.selectCurrentByTenantId(tenantId);
    }

    @Override
    public SubscriptionDTO getSubscriptionInfo(Long tenantId) {
        Subscription subscription = getCurrentSubscription(tenantId);
        if (subscription == null) {
            return null;
        }

        SubscriptionDTO dto = new SubscriptionDTO();
        dto.setId(subscription.getId());
        dto.setSubscriptionNo(subscription.getSubscriptionNo());
        dto.setPlanId(subscription.getPlanId());
        dto.setBillingCycle(subscription.getBillingCycle());
        dto.setAmount(subscription.getAmount());
        dto.setStatus(subscription.getStatus());
        dto.setStartDate(subscription.getStartDate());
        dto.setEndDate(subscription.getEndDate());
        dto.setAutoRenew(subscription.getAutoRenew() == 1);
        dto.setNextBillingAt(subscription.getNextBillingAt() != null ?
            subscription.getNextBillingAt().toLocalDate() : null);

        // 设置套餐名称
        PackagePlan plan = packagePlanService.getById(subscription.getPlanId());
        if (plan != null) {
            dto.setPlanName(plan.getPlanName());
        }

        // 设置用量统计
        dto.setUsageStats(getUsageStats(tenantId, subscription.getPlanId()));

        return dto;
    }

    @Override
    public UsageStatsDTO getUsageStats(Long tenantId, Long planId) {
        PackagePlan plan = packagePlanService.getById(planId);
        if (plan == null) {
            return new UsageStatsDTO();
        }

        UsageStatsDTO stats = new UsageStatsDTO();

        // Agent 对话
        int agentChatsUsed = usageService.getCurrentMonthAgentChats(tenantId);
        stats.setAgentChatsUsed(agentChatsUsed);
        stats.setAgentChatsLimit(plan.getMaxAgentChats());
        stats.setAgentChatsRemaining(Math.max(0, plan.getMaxAgentChats() - agentChatsUsed));
        stats.setAgentChatsPercent((double) agentChatsUsed / plan.getMaxAgentChats() * 100);

        // Token
        long tokensUsed = usageService.getCurrentMonthTokens(tenantId);
        stats.setTokensUsed(tokensUsed);
        stats.setTokensLimit(plan.getMaxTokens());
        stats.setTokensRemaining(Math.max(0, plan.getMaxTokens() - tokensUsed));
        stats.setTokensPercent((double) tokensUsed / plan.getMaxTokens() * 100);

        // 店铺、员工、商品、存储 (mock 数据，实际需要实时统计)
        stats.setShopsUsed(1);
        stats.setShopsLimit(plan.getMaxShops());
        stats.setStaffUsed(3);
        stats.setStaffLimit(plan.getMaxStaff());
        stats.setProductsUsed(24);
        stats.setProductsLimit(plan.getMaxProducts());
        stats.setStorageUsedGb(2);
        stats.setStorageLimitGb(plan.getMaxStorageGb());

        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Subscription createSubscription(Long tenantId, Long planId, String billingCycle) {
        PackagePlan plan = packagePlanService.getById(planId);
        if (plan == null || plan.getStatus() != 1) {
            throw new BusinessException(ErrorCode.PACKAGE_NOT_FOUND, "套餐不存在或已下架");
        }

        // 检查是否已有有效订阅
        Subscription existing = getCurrentSubscription(tenantId);
        if (existing != null && existing.isValid()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "已有有效订阅，请先取消");
        }

        // 计算金额和周期
        java.math.BigDecimal amount = "YEARLY".equals(billingCycle) ?
            plan.getPriceYearly() : plan.getPriceMonthly();

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = "YEARLY".equals(billingCycle) ?
            startDate.plusYears(1) : startDate.plusMonths(1);

        // 创建订阅
        Subscription subscription = new Subscription();
        subscription.setTenantId(tenantId);
        subscription.setPlanId(planId);
        subscription.setSubscriptionNo(generateSubscriptionNo());
        subscription.setBillingCycle(billingCycle);
        subscription.setAmount(amount);
        subscription.setStatus(Subscription.STATUS_ACTIVE);
        subscription.setStartDate(startDate);
        subscription.setEndDate(endDate);
        subscription.setAutoRenew(1);
        subscription.setNextBillingAt(LocalDateTime.of(endDate, java.time.LocalTime.MIN));

        save(subscription);
        log.info("Created subscription for tenant {}: plan={}, cycle={}",
            tenantId, plan.getPlanName(), billingCycle);

        return subscription;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelSubscription(Long subscriptionId, String reason) {
        Subscription subscription = getById(subscriptionId);
        if (subscription == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订阅不存在");
        }

        baseMapper.cancelSubscription(subscriptionId, reason);
        log.info("Cancelled subscription {}: reason={}", subscriptionId, reason);
    }

    @Override
    public boolean isSubscriptionValid(Long tenantId) {
        Subscription subscription = getCurrentSubscription(tenantId);
        return subscription != null && subscription.isValid();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Subscription renewSubscription(Long subscriptionId) {
        Subscription oldSub = getById(subscriptionId);
        if (oldSub == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订阅不存在");
        }

        PackagePlan plan = packagePlanService.getById(oldSub.getPlanId());
        if (plan == null) {
            throw new BusinessException(ErrorCode.PACKAGE_NOT_FOUND, "套餐不存在");
        }

        // 计算新的周期
        LocalDate startDate = oldSub.getEndDate().plusDays(1);
        LocalDate endDate = "YEARLY".equals(oldSub.getBillingCycle()) ?
            startDate.plusYears(1) : startDate.plusMonths(1);

        // 创建新订阅
        Subscription newSub = new Subscription();
        newSub.setTenantId(oldSub.getTenantId());
        newSub.setPlanId(oldSub.getPlanId());
        newSub.setSubscriptionNo(generateSubscriptionNo());
        newSub.setBillingCycle(oldSub.getBillingCycle());
        newSub.setAmount(oldSub.getAmount());
        newSub.setStatus(Subscription.STATUS_ACTIVE);
        newSub.setStartDate(startDate);
        newSub.setEndDate(endDate);
        newSub.setAutoRenew(1);
        newSub.setNextBillingAt(LocalDateTime.of(endDate, java.time.LocalTime.MIN));

        save(newSub);

        // 更新旧订阅
        oldSub.setLastBillingAt(LocalDateTime.now());
        updateById(oldSub);

        log.info("Renewed subscription {}: oldEndDate={}, newStartDate={}",
            subscriptionId, oldSub.getEndDate(), startDate);

        return newSub;
    }

    /**
     * 生成订阅编号
     */
    private String generateSubscriptionNo() {
        return "SUB" + System.currentTimeMillis() + String.format("%04d", (int)(Math.random() * 10000));
    }
}
