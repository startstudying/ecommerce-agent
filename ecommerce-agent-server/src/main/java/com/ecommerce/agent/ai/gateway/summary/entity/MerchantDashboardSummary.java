package com.ecommerce.agent.ai.gateway.summary.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商户仪表盘每日汇总实体
 */
@Data
@TableName("merchant_dashboard_summary")
public class MerchantDashboardSummary {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private Long shopId;

    /** 统计日期 yyyy-MM-dd */
    private String summaryDate;

    private Integer todayOrders;

    private BigDecimal todaySales;

    private Integer agentSessions;

    private Integer autoRepliedCount;

    private Integer humanTakeoverCount;

    private Integer knowledgeHits;

    private Integer unresolvedQuestions;

    private Integer afterSaleCount;

    private Integer riskEventCount;

    private Integer tokenUsage;

    private BigDecimal satisfactionRate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
