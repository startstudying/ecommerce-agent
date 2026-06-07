package com.ecommerce.agent.tenant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 租户/商户实体类
 */
@Data
@TableName("tenant")
public class Tenant {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String tenantCode;
    private String tenantName;
    private Integer tenantType;
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private String businessLicense;
    private String legalPerson;
    private String logoUrl;
    private String domain;
    private String apiKey;
    private String apiSecret;
    private Integer status;
    private Integer isPlatform;
    private Long currentPlanId;
    private LocalDateTime planExpireAt;

    /** 试用状态: NOT_STARTED / ACTIVE / EXPIRED / CONVERTED / SUSPENDED */
    private String trialStatus;
    /** 试用开始时间 */
    private LocalDateTime trialStartAt;
    /** 试用结束时间 */
    private LocalDateTime trialEndAt;
    /** 试用套餐类型: BASIC / PROFESSIONAL */
    private String trialPlan;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
