package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 人工接管工单实体类
 * 映射 customer_service_ticket 表
 */
@Data
@TableName("customer_service_ticket")
public class CustomerServiceTicket {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 工单编号
     */
    @TableField("ticket_no")
    private String ticketNo;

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
     * 关联会话ID
     */
    @TableField("session_id")
    private String sessionId;

    /**
     * 来源：USER-用户发起, AGENT-Agent转人工, SYSTEM-系统创建, RISK-风控触发
     */
    @TableField("source")
    private String source;

    /**
     * 工单类型：1=咨询, 2=投诉, 3=售后, 4=其他
     */
    @TableField("ticket_type")
    private Integer ticketType;

    /**
     * 优先级：1=低, 2=中, 3=高, 4=紧急
     */
    @TableField("priority")
    private Integer priority;

    /**
     * 工单主题
     */
    @TableField("subject")
    private String subject;

    /**
     * 工单描述
     */
    @TableField("description")
    private String description;

    /**
     * 状态：1=待处理, 2=处理中, 3=待回复, 4=已解决, 5=已关闭
     */
    @TableField("status")
    private Integer status;

    /**
     * 指派给（客服用户ID）
     */
    @TableField("assigned_to")
    private Long assignedTo;

    /**
     * 指派时间
     */
    @TableField("assigned_at")
    private LocalDateTime assignedAt;

    /**
     * 开始处理时间
     */
    @TableField("started_at")
    private LocalDateTime startedAt;

    /**
     * 解决时间
     */
    @TableField("resolved_at")
    private LocalDateTime resolvedAt;

    /**
     * 关闭时间
     */
    @TableField("closed_at")
    private LocalDateTime closedAt;

    /**
     * 满意度评分：1-5星
     */
    @TableField("satisfaction")
    private Integer satisfaction;

    /**
     * 满意度评论
     */
    @TableField("satisfaction_comment")
    private String satisfactionComment;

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
}
