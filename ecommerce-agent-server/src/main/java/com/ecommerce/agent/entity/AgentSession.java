package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent会话表实体
 * 存储用户与Agent的会话信息
 */
@Data
@TableName("agent_session")
public class AgentSession {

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
     * 会话编号
     */
    @TableField("session_no")
    private String sessionNo;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 会话标题
     */
    @TableField("title")
    private String title;

    /**
     * 会话状态：ACTIVE-活跃，CLOSED-已关闭，EXPIRED-已过期
     */
    @TableField("status")
    private String status;

    /**
     * 来源：WEB-网页，APP-应用，MINI_PROGRAM-小程序
     */
    @TableField("source")
    private String source;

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
