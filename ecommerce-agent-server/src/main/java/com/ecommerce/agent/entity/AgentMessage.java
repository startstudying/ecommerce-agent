package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent消息表实体
 * 存储会话中的消息记录
 */
@Data
@TableName("agent_message")
public class AgentMessage {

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
     * 会话ID
     */
    @TableField("session_id")
    private Long sessionId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 角色：USER-用户，ASSISTANT-助手，SYSTEM-系统，TOOL-工具
     */
    @TableField("role")
    private String role;

    /**
     * 消息内容
     */
    @TableField("content")
    private String content;

    /**
     * 工具调用信息（JSON格式）
     */
    @TableField("tool_calls")
    private String toolCalls;

    /**
     * 工具执行结果（JSON格式）
     */
    @TableField("tool_results")
    private String toolResults;

    /**
     * Token总数
     */
    @TableField("token_count")
    private Integer tokenCount;

    /**
     * 输入Token数
     */
    @TableField("input_tokens")
    private Integer inputTokens;

    /**
     * 输出Token数
     */
    @TableField("output_tokens")
    private Integer outputTokens;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
