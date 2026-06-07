package com.ecommerce.agent.billing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.agent.billing.dto.SubscriptionDTO;
import com.ecommerce.agent.billing.dto.UsageStatsDTO;
import com.ecommerce.agent.billing.entity.Subscription;

/**
 * 订阅服务接口
 */
public interface SubscriptionService extends IService<Subscription> {

    /**
     * 获取租户的当前订阅
     */
    Subscription getCurrentSubscription(Long tenantId);

    /**
     * 获取租户订阅信息（包含用量统计）
     */
    SubscriptionDTO getSubscriptionInfo(Long tenantId);

    /**
     * 获取用量统计
     */
    UsageStatsDTO getUsageStats(Long tenantId, Long planId);

    /**
     * 创建新订阅
     */
    Subscription createSubscription(Long tenantId, Long planId, String billingCycle);

    /**
     * 取消订阅
     */
    void cancelSubscription(Long subscriptionId, String reason);

    /**
     * 检查订阅是否有效
     */
    boolean isSubscriptionValid(Long tenantId);

    /**
     * 续订
     */
    Subscription renewSubscription(Long subscriptionId);
}
