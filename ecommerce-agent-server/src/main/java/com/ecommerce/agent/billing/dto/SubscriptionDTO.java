package com.ecommerce.agent.billing.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 订阅信息 DTO
 */
@Data
public class SubscriptionDTO {

    private Long id;
    private String subscriptionNo;
    private Long planId;
    private String planName;
    private String billingCycle;
    private BigDecimal amount;
    private Integer status;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean autoRenew;
    private LocalDate nextBillingAt;

    // 使用情况
    private UsageStatsDTO usageStats;
}
