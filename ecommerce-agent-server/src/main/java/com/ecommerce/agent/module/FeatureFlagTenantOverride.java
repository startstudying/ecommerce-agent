package com.ecommerce.agent.module;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 功能开关租户级覆盖实体
 */
@Data
@TableName("feature_flag_tenant_override")
public class FeatureFlagTenantOverride {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 开关标识
     */
    private String flagKey;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 是否启用: 1=启用, 0=禁用
     */
    private Integer enabled;

    private LocalDateTime createdAt;
}
