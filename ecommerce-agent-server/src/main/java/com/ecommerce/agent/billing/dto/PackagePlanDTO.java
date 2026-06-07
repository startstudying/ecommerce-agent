package com.ecommerce.agent.billing.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 套餐 DTO
 */
@Data
public class PackagePlanDTO {

    private Long id;
    private String planCode;
    private String planName;
    private Integer planType;
    private String description;
    private BigDecimal priceMonthly;
    private BigDecimal priceYearly;
    private String billingCycle;

    // 额度
    private Integer maxAgentChats;
    private Long maxTokens;
    private Integer maxShops;
    private Integer maxStaff;
    private Integer maxProducts;
    private Integer maxStorageGb;

    // 功能
    private Object features;
    private Object allowedTools;
    private String supportLevel;

    // 是否推荐
    private boolean recommended;
}
