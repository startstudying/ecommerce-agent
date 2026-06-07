package com.ecommerce.agent.ai.gateway.summary.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工具调用每日汇总实体
 */
@Data
@TableName("tool_call_daily_summary")
public class ToolCallDailySummary {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    /** 统计日期 yyyy-MM-dd */
    private String summaryDate;

    private String toolCode;

    private Integer callCount;

    private Integer successCount;

    private Integer failureCount;

    private Integer avgLatencyMs;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
