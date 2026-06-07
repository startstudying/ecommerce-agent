package com.ecommerce.agent.billing.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用量记录实体类
 */
@Data
@TableName("usage_record")
public class UsageRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long tenantId;
    private Long shopId;
    private String usageType;
    private Integer usageCount;
    private BigDecimal usageAmount;
    private String period;
    private String relatedSessionId;
    private Long relatedUserId;
    private String metadata;
    private LocalDateTime createdAt;

    /**
     * 用量类型常量
     */
    public static final String TYPE_AGENT_CHAT = "AGENT_CHAT";
    public static final String TYPE_TOKEN = "TOKEN";
    public static final String TYPE_TOOL_CALL = "TOOL_CALL";
    public static final String TYPE_ORDER_DRAFT = "ORDER_DRAFT";
    public static final String TYPE_STORAGE = "STORAGE";
    public static final String TYPE_PRODUCT = "PRODUCT";
    public static final String TYPE_STAFF = "STAFF";
}
