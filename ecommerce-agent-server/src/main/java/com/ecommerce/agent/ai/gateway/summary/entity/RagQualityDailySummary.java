package com.ecommerce.agent.ai.gateway.summary.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * RAG 质量每日汇总实体
 */
@Data
@TableName("rag_quality_daily_summary")
public class RagQualityDailySummary {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    /** 统计日期 yyyy-MM-dd */
    private String summaryDate;

    private Integer totalSearches;

    private Integer hitCount;

    private Integer missCount;

    private BigDecimal hitRate;

    private Integer avgResultCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
