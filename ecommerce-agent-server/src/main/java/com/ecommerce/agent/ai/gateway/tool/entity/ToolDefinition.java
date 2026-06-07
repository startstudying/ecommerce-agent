package com.ecommerce.agent.ai.gateway.tool.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工具定义实体
 */
@Data
@TableName("tool_definition")
public class ToolDefinition {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private String toolCode;

    private String toolName;

    private String description;

    /** 分类：PRODUCT, ORDER, PAYMENT, LOGISTICS, AFTER_SALE, USER, CART, RAG, SKILL */
    private String category;

    /** 工具实现类全限定名 */
    private String toolClass;

    /** 输入参数定义（JSON） */
    private String inputSchema;

    /** 输出参数定义（JSON） */
    private String outputSchema;

    /** 风险等级：LOW, MEDIUM, HIGH */
    private String riskLevel;

    /** 是否需要用户确认：0-否，1-是 */
    private Integer requiresConfirm;

    /** 每分钟最大调用次数 */
    private Integer maxCallsPerMinute;

    /** 状态：ACTIVE, DISABLED */
    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
