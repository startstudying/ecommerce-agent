package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 风险事件表实体
 * 记录系统检测到的风险事件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("risk_event")
public class RiskEvent {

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
     * 事件类型
     */
    @TableField("event_type")
    private String eventType;

    /**
     * 风险等级：LOW-低，MEDIUM-中，HIGH-高，CRITICAL-严重
     */
    @TableField("risk_level")
    private String riskLevel;

    /**
     * 关联订单ID
     */
    @TableField("related_order_id")
    private Long relatedOrderId;

    /**
     * 关联草稿ID
     */
    @TableField("related_draft_id")
    private Long relatedDraftId;

    /**
     * 事件描述
     */
    @TableField("description")
    private String description;

    /**
     * 触发规则
     */
    @TableField("trigger_rule")
    private String triggerRule;

    /**
     * 是否已处理
     */
    @TableField("handled")
    private Boolean handled;

    /**
     * 处理人
     */
    @TableField("handled_by")
    private String handledBy;

    /**
     * 处理时间
     */
    @TableField("handled_at")
    private LocalDateTime handledAt;

    /**
     * 处理结果
     */
    @TableField("handle_result")
    private String handleResult;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 软删除标记
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
