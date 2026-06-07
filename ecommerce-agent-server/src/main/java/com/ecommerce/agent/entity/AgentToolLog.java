package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工具调用日志表实体
 * 记录Agent工具调用的详细日志
 */
@Data
@TableName("agent_tool_log")
public class AgentToolLog {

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
     * 消息ID
     */
    @TableField("message_id")
    private Long messageId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 工具名称
     */
    @TableField("tool_name")
    private String toolName;

    /**
     * 输入参数（JSON格式）
     */
    @TableField("input_json")
    private String inputJson;

    /**
     * 输出结果（JSON格式）
     */
    @TableField("output_json")
    private String outputJson;

    /**
     * 是否成功
     */
    @TableField("success")
    private Boolean success;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 执行耗时（毫秒）
     */
    @TableField("cost_ms")
    private Long costMs;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
