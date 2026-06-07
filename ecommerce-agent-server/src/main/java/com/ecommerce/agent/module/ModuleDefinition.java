package com.ecommerce.agent.module;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 模块注册实体
 */
@Data
@TableName("module_registry")
public class ModuleDefinition {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 模块编码，唯一标识
     */
    private String moduleCode;

    /**
     * 模块名称
     */
    private String moduleName;

    /**
     * 模块分类: CORE / OPTIONAL / EXPERIMENTAL
     */
    private String category;

    /**
     * 模块状态: ENABLED / DISABLED / EXPERIMENTAL / DEPRECATED
     */
    private String status;

    /**
     * 模块描述
     */
    private String description;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
