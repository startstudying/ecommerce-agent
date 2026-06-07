package com.ecommerce.agent.tenant.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 试用商户信息 DTO（用于试用商户列表）
 */
@Data
public class TrialMerchantDTO {

    /** 租户 ID */
    private Long tenantId;

    /** 租户编码 */
    private String tenantCode;

    /** 商户名称 */
    private String tenantName;

    /** 联系人 */
    private String contactName;

    /** 联系电话 */
    private String contactPhone;

    /** 试用状态 */
    private String trialStatus;

    /** 试用套餐 */
    private String trialPlan;

    /** 试用开始时间 */
    private LocalDateTime trialStartAt;

    /** 试用结束时间 */
    private LocalDateTime trialEndAt;

    /** 剩余天数 */
    private Long daysRemaining;

    /** 总会话数 */
    private Integer totalSessions;

    /** 总 Token 消耗 */
    private Integer totalTokens;

    /** Token 成本 */
    private BigDecimal tokenCost;

    /** 满意率（百分比） */
    private Double satisfactionRate;

    /** 最后活跃时间 */
    private LocalDateTime lastActiveAt;
}
