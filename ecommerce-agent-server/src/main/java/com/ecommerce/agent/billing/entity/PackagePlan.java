package com.ecommerce.agent.billing.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 套餐实体类
 */
@Data
@TableName("package_plan")
public class PackagePlan {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String planCode;
    private String planName;
    private Integer planType;
    private String description;
    private BigDecimal priceMonthly;
    private BigDecimal priceYearly;
    private String billingCycle;

    // 额度限制
    private Integer maxAgentChats;
    private Long maxTokens;
    private Integer maxShops;
    private Integer maxStaff;
    private Integer maxProducts;
    private Integer maxStorageGb;

    // 功能配置
    private String features;
    private String allowedTools;
    private String supportLevel;

    // 状态
    private Integer isPublic;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
