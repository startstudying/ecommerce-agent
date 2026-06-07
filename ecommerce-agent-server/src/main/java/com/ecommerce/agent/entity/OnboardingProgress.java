package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商户引导进度实体
 * 映射 onboarding_progress 表
 */
@Data
@TableName("onboarding_progress")
public class OnboardingProgress {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("tenant_id")
    private Long tenantId;

    @TableField("shop_id")
    private Long shopId;

    @TableField("step_key")
    private String stepKey;

    @TableField("step_name")
    private String stepName;

    @TableField("completed")
    private Integer completed;

    @TableField("completed_at")
    private LocalDateTime completedAt;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
