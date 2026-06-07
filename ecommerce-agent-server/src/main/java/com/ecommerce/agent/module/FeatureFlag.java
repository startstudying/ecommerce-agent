package com.ecommerce.agent.module;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 功能开关实体
 */
@Data
@TableName("feature_flag")
public class FeatureFlag {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 开关标识，如 agent.chat.enabled
     */
    private String flagKey;

    /**
     * 开关名称
     */
    private String flagName;

    /**
     * 是否启用: 1=启用, 0=禁用
     */
    private Integer enabled;

    /**
     * 关联模块编码
     */
    private String moduleCode;

    /**
     * 描述
     */
    private String description;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
