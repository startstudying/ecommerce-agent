package com.ecommerce.agent.ai.gateway.metrics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("ai_cost_daily_summary")
public class AiCostDailySummary {
    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDate statDate;
    private Long tenantId;
    private Long shopId;
    private String scene;
    private String modelCode;
    private Integer requestCount;
    private Integer successCount;
    private Integer failCount;
    private Long inputTokens;
    private Long outputTokens;
    private Long totalTokens;
    private BigDecimal estimatedCost;
    private Long avgLatencyMs;
    private LocalDateTime createdAt;
}
