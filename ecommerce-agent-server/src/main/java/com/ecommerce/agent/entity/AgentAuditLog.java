package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent审计日志表实体
 * 记录用户操作审计信息
 */
@Data
@TableName("agent_audit_log")
public class AgentAuditLog {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 用户角色
     */
    @TableField("user_role")
    private String userRole;

    /**
     * 会话ID
     */
    @TableField("session_id")
    private Long sessionId;

    /**
     * 操作类型
     */
    @TableField("action_type")
    private String actionType;

    /**
     * 操作内容
     */
    @TableField("action_content")
    private String actionContent;

    /**
     * 关联订单ID
     */
    @TableField("related_order_id")
    private Long relatedOrderId;

    /**
     * 关联商品ID
     */
    @TableField("related_product_id")
    private Long relatedProductId;

    /**
     * IP地址
     */
    @TableField("ip_address")
    private String ipAddress;

    /**
     * 用户代理
     */
    @TableField("user_agent")
    private String userAgent;

    /**
     * 风险等级
     */
    @TableField("risk_level")
    private String riskLevel;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
