package com.ecommerce.agent.ai.gateway.summary.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI 指标每日汇总实体
 */
@Data
@TableName("ai_metric_daily_summary")
public class AiMetricDailySummary {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    /** 统计日期 yyyy-MM-dd */
    private String summaryDate;

    private Integer totalRequests;

    private Integer fastPathCount;

    private Integer ragPathCount;

    private Integer toolPathCount;

    private Integer agentPathCount;

    private Integer totalTokens;

    private BigDecimal totalCost;

    private Integer avgLatencyMs;

    private Integer modelCallCount;

    private Integer modelFailureCount;

    private Integer toolCallCount;

    private Integer toolFailureCount;

    private Integer guardrailBlockCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
