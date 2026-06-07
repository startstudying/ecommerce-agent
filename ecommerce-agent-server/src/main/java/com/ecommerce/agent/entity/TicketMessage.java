package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单消息实体类
 * 映射 ticket_message 表
 */
@Data
@TableName("ticket_message")
public class TicketMessage {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 工单ID
     */
    @TableField("ticket_id")
    private Long ticketId;

    /**
     * 发送者类型：1=用户, 2=客服, 3=系统
     */
    @TableField("sender_type")
    private Integer senderType;

    /**
     * 发送者ID
     */
    @TableField("sender_id")
    private Long senderId;

    /**
     * 发送者名称
     */
    @TableField("sender_name")
    private String senderName;

    /**
     * 消息内容
     */
    @TableField("content")
    private String content;

    /**
     * 内容类型：TEXT/IMAGE/FILE
     */
    @TableField("content_type")
    private String contentType;

    /**
     * 附件（JSON格式）
     */
    @TableField("attachments")
    private String attachments;

    /**
     * 是否已读：0=未读, 1=已读
     */
    @TableField("is_read")
    private Integer isRead;

    /**
     * 已读时间
     */
    @TableField("read_at")
    private LocalDateTime readAt;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
