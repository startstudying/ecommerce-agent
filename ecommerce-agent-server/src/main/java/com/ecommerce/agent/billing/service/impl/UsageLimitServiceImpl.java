package com.ecommerce.agent.billing.service.impl;

import com.ecommerce.agent.billing.entity.PackagePlan;
import com.ecommerce.agent.billing.entity.Subscription;
import com.ecommerce.agent.billing.service.*;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.tenant.usage.api.TrialStatusApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * 用量限制服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UsageLimitServiceImpl implements UsageLimitService {

    private final SubscriptionService subscriptionService;
    private final UsageService usageService;
    private final PackagePlanService packagePlanService;
    private final StringRedisTemplate redisTemplate;
    private final TrialStatusApi trialStatusApi;

    private static final String USAGE_KEY_PREFIX = "usage:tenant:";
    private static final String RATE_LIMIT_PREFIX = "rate:tenant:";

    /** 试用限制常量 */
    private static final int TRIAL_DAILY_SESSIONS = 50;
    private static final int TRIAL_DAILY_TOKENS = 100_000;
    private static final int TRIAL_MAX_PRODUCTS = 100;
    private static final int TRIAL_MAX_KNOWLEDGE = 200;

    @Override
    public boolean canUseAgentChat(Long tenantId) {
        // 检查是否是试用租户
        String trialStatus = trialStatusApi.getTrialStatus(tenantId);
        if ("ACTIVE".equals(trialStatus)) {
            // 试用租户使用试用额度
            int usedChats = usageService.getCurrentMonthAgentChats(tenantId);
            return usedChats < TRIAL_DAILY_SESSIONS;
        }

        // 1. 检查订阅有效性
        if (!subscriptionService.isSubscriptionValid(tenantId)) {
            return false;
        }

        // 2. 获取套餐额度
        Subscription subscription = subscriptionService.getCurrentSubscription(tenantId);
        if (subscription == null) {
            return false;
        }

        PackagePlan plan = packagePlanService.getById(subscription.getPlanId());
        if (plan == null) {
            return false;
        }

        // 3. 获取已用量
        int usedChats = usageService.getCurrentMonthAgentChats(tenantId);

        // 4. 检查是否超限
        return usedChats < plan.getMaxAgentChats();
    }

    @Override
    public void checkAgentChatLimit(Long tenantId) {
        if (!canUseAgentChat(tenantId)) {
            // 检查是否是试用过期
            String trialStatus = trialStatusApi.getTrialStatus(tenantId);
            if ("EXPIRED".equals(trialStatus)) {
                throw new BusinessException(ErrorCode.TRIAL_EXPIRED, "试用已过期，请升级正式套餐");
            }
            if ("ACTIVE".equals(trialStatus)) {
                throw new BusinessException(ErrorCode.TRIAL_LIMIT_EXCEEDED, "试用今日会话额度已用完，请升级正式套餐");
            }
            // 检查是否是套餐过期
            if (!subscriptionService.isSubscriptionValid(tenantId)) {
                throw new BusinessException(ErrorCode.SUBSCRIPTION_EXPIRED, "套餐已过期，请续费");
            }
            throw new BusinessException(ErrorCode.USAGE_LIMIT_EXCEEDED, "本月Agent对话次数已用完，请升级套餐");
        }

        // 检查速率限制（每分钟最大请求数）
        checkRateLimit(tenantId, "agent_chat", 10);
    }

    @Override
    public boolean canCreateOrderDraft(Long tenantId) {
        // 订单草稿一般在套餐内不严格限制，只检查订阅有效
        String trialStatus = trialStatusApi.getTrialStatus(tenantId);
        if ("ACTIVE".equals(trialStatus)) {
            return true; // 试用期内允许创建订单草稿
        }
        return subscriptionService.isSubscriptionValid(tenantId);
    }

    @Override
    public boolean canAddProduct(Long tenantId, Long shopId) {
        String trialStatus = trialStatusApi.getTrialStatus(tenantId);
        if ("ACTIVE".equals(trialStatus)) {
            // 试用期商品限制
            return true; // TODO: 查询当前商品数量与 TRIAL_MAX_PRODUCTS 比较
        }

        if (!subscriptionService.isSubscriptionValid(tenantId)) {
            return false;
        }

        Subscription subscription = subscriptionService.getCurrentSubscription(tenantId);
        PackagePlan plan = packagePlanService.getById(subscription.getPlanId());
        if (plan == null) {
            return false;
        }

        // TODO: 查询当前商品数量并比较
        return true;
    }

    @Override
    public boolean canAddStaff(Long tenantId) {
        String trialStatus = trialStatusApi.getTrialStatus(tenantId);
        if ("ACTIVE".equals(trialStatus)) {
            return false; // 试用期不允许添加员工
        }

        if (!subscriptionService.isSubscriptionValid(tenantId)) {
            return false;
        }

        Subscription subscription = subscriptionService.getCurrentSubscription(tenantId);
        PackagePlan plan = packagePlanService.getById(subscription.getPlanId());
        if (plan == null) {
            return false;
        }

        // TODO: 查询当前员工数量并比较
        return true;
    }

    @Override
    public boolean canCreateShop(Long tenantId) {
        String trialStatus = trialStatusApi.getTrialStatus(tenantId);
        if ("ACTIVE".equals(trialStatus)) {
            return false; // 试用期只允许一个店铺
        }

        if (!subscriptionService.isSubscriptionValid(tenantId)) {
            return false;
        }

        Subscription subscription = subscriptionService.getCurrentSubscription(tenantId);
        PackagePlan plan = packagePlanService.getById(subscription.getPlanId());
        if (plan == null) {
            return false;
        }

        // TODO: 查询当前店铺数量并比较
        return true;
    }

    @Override
    public int getRemainingAgentChats(Long tenantId) {
        String trialStatus = trialStatusApi.getTrialStatus(tenantId);
        if ("ACTIVE".equals(trialStatus)) {
            int used = usageService.getCurrentMonthAgentChats(tenantId);
            return Math.max(0, TRIAL_DAILY_SESSIONS - used);
        }

        Subscription subscription = subscriptionService.getCurrentSubscription(tenantId);
        if (subscription == null) {
            return 0;
        }

        PackagePlan plan = packagePlanService.getById(subscription.getPlanId());
        if (plan == null) {
            return 0;
        }

        int used = usageService.getCurrentMonthAgentChats(tenantId);
        return Math.max(0, plan.getMaxAgentChats() - used);
    }

    @Override
    public int getRemainingProducts(Long tenantId, Long shopId) {
        // TODO: 实现剩余商品额度计算
        return 100;
    }

    @Override
    public void checkProductLimit(Long tenantId, Long shopId) {
        if (!canAddProduct(tenantId, shopId)) {
            throw new BusinessException(ErrorCode.USAGE_LIMIT_EXCEEDED, "商品数量已达套餐上限，请升级套餐");
        }
    }

    @Override
    public void checkTrialLimit(Long tenantId, String resourceType) {
        String trialStatus = trialStatusApi.getTrialStatus(tenantId);
        if (trialStatus == null) {
            throw new BusinessException(ErrorCode.TENANT_NOT_FOUND);
        }
        if (!"ACTIVE".equals(trialStatus)) {
            throw new BusinessException(ErrorCode.TRIAL_NOT_STARTED, "试用未激活");
        }
        // 检查试用是否过期
        java.time.LocalDateTime trialEndAt = trialStatusApi.getTrialEndAt(tenantId);
        if (trialEndAt != null && trialEndAt.isBefore(java.time.LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.TRIAL_EXPIRED, "试用已过期，请升级正式套餐");
        }

        switch (resourceType) {
            case "session":
                int usedSessions = usageService.getCurrentMonthAgentChats(tenantId);
                if (usedSessions >= TRIAL_DAILY_SESSIONS) {
                    throw new BusinessException(ErrorCode.TRIAL_LIMIT_EXCEEDED, "试用今日会话额度已用完");
                }
                break;
            case "token":
                // Token 限制通过 AI Gateway 层拦截
                break;
            case "product":
                // TODO: 查询商品数量与 TRIAL_MAX_PRODUCTS 比较
                break;
            case "knowledge":
                // TODO: 查询知识库条目与 TRIAL_MAX_KNOWLEDGE 比较
                break;
            default:
                log.warn("Unknown trial resource type: {}", resourceType);
        }
    }

    /**
     * 检查速率限制（使用Redis）
     */
    private void checkRateLimit(Long tenantId, String action, int maxRequestsPerMinute) {
        String key = RATE_LIMIT_PREFIX + tenantId + ":" + action + ":" + LocalDate.now();
        String countStr = redisTemplate.opsForValue().get(key);
        int count = countStr == null ? 0 : Integer.parseInt(countStr);

        if (count >= maxRequestsPerMinute) {
            throw new BusinessException(ErrorCode.RATE_LIMIT_EXCEEDED, "操作过于频繁，请稍后再试");
        }

        // 增加计数，设置1分钟过期
        redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, 1, TimeUnit.MINUTES);
    }
}
