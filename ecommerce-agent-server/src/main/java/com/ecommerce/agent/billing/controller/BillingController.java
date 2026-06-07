package com.ecommerce.agent.billing.controller;

import com.ecommerce.agent.billing.dto.PackagePlanDTO;
import com.ecommerce.agent.billing.dto.SubscriptionDTO;
import com.ecommerce.agent.billing.dto.UsageStatsDTO;
import com.ecommerce.agent.billing.service.PackagePlanService;
import com.ecommerce.agent.billing.service.SubscriptionService;
import com.ecommerce.agent.billing.service.UsageLimitService;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 套餐与订阅 Controller
 */
@RestController
@RequestMapping("/billing")
@RequiredArgsConstructor
public class BillingController {

    private final PackagePlanService packagePlanService;
    private final SubscriptionService subscriptionService;
    private final UsageLimitService usageLimitService;

    /**
     * 获取所有公开套餐
     */
    @GetMapping("/plans")
    public Result<List<PackagePlanDTO>> getPlans() {
        return Result.ok(packagePlanService.getPublicPlans());
    }

    /**
     * 获取当前订阅信息
     */
    @GetMapping("/subscription")
    public Result<SubscriptionDTO> getCurrentSubscription() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            return Result.fail("租户信息未设置");
        }
        return Result.ok(subscriptionService.getSubscriptionInfo(tenantId));
    }

    /**
     * 获取用量统计
     */
    @GetMapping("/usage-stats")
    public Result<UsageStatsDTO> getUsageStats() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            return Result.fail("租户信息未设置");
        }

        SubscriptionDTO subscription = subscriptionService.getSubscriptionInfo(tenantId);
        if (subscription == null) {
            return Result.fail("未找到有效订阅");
        }

        return Result.ok(subscription.getUsageStats());
    }

    /**
     * 订阅套餐
     */
    @PostMapping("/subscribe")
    public Result<Void> subscribe(@RequestParam Long planId, @RequestParam String billingCycle) {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            return Result.fail("租户信息未设置");
        }

        subscriptionService.createSubscription(tenantId, planId, billingCycle);
        return Result.ok();
    }

    /**
     * 取消订阅
     */
    @PostMapping("/cancel")
    public Result<Void> cancelSubscription(@RequestParam String reason) {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            return Result.fail("租户信息未设置");
        }

        var subscription = subscriptionService.getCurrentSubscription(tenantId);
        if (subscription == null) {
            return Result.fail("未找到有效订阅");
        }

        subscriptionService.cancelSubscription(subscription.getId(), reason);
        return Result.ok();
    }

    /**
     * 检查 Agent 对话是否可用
     */
    @GetMapping("/check/agent-chat")
    public Result<Boolean> checkAgentChatAvailable() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            return Result.fail("租户信息未设置");
        }
        return Result.ok(usageLimitService.canUseAgentChat(tenantId));
    }
}
