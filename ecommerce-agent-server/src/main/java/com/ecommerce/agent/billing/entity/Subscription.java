package com.ecommerce.agent.billing.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 订阅实体类
 */
@Data
@TableName("subscription")
public class Subscription {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long tenantId;
    private Long planId;
    private String subscriptionNo;
    private String billingCycle;
    private BigDecimal amount;
    private String currency;
    private Integer status;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer autoRenew;
    private LocalDateTime cancelledAt;
    private String cancelReason;
    private LocalDateTime lastBillingAt;
    private LocalDateTime nextBillingAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 状态常量
     */
    public static final int STATUS_ACTIVE = 1;
    public static final int STATUS_EXPIRED = 2;
    public static final int STATUS_CANCELLED = 3;
    public static final int STATUS_SUSPENDED = 4;

    /**
     * 检查订阅是否有效
     */
    public boolean isValid() {
        return status == STATUS_ACTIVE &&
               (endDate == null || !endDate.isBefore(LocalDate.now()));
    }
}
