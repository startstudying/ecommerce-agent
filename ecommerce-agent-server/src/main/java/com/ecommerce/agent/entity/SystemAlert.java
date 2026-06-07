package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统告警实体
 */
@Data
@TableName("system_alert")
public class SystemAlert {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 告警类型: MODEL_FAILURE/TOOL_FAILURE/RISK_EVENT/TOKEN_ANOMALY/DB_ERROR/REDIS_ERROR */
    private String alertType;

    /** 告警级别: INFO/WARNING/CRITICAL */
    private String level;

    /** 告警标题 */
    private String title;

    /** 告警详情 */
    private String content;

    /** 状态: ACTIVE/RESOLVED/IGNORED */
    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime handledAt;

    private String handledBy;
}
