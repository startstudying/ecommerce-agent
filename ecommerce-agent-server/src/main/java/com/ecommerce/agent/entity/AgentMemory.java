package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent长期记忆表实体
 * 存储用户的长期偏好和记忆信息
 */
@Data
@TableName("agent_memory")
public class AgentMemory {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID
     */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 记忆类型：PREFERENCE-偏好，BUDGET-预算，SIZE-尺码，OTHER-其他
     */
    @TableField("memory_type")
    private String memoryType;

    /**
     * 记忆键
     */
    @TableField("memory_key")
    private String memoryKey;

    /**
     * 记忆值
     */
    @TableField("memory_value")
    private String memoryValue;

    /**
     * 置信度（0-1之间）
     */
    @TableField("confidence")
    private Double confidence;

    /**
     * 来源会话ID
     */
    @TableField("source_session_id")
    private Long sourceSessionId;

    /**
     * 过期时间
     */
    @TableField("expire_at")
    private LocalDateTime expireAt;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;

    /**
     * 软删除标记
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
