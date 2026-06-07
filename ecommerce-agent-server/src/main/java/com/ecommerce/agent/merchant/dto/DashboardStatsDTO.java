package com.ecommerce.agent.merchant.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 商户数据概览 DTO
 */
@Data
public class DashboardStatsDTO {

    // 订单相关
    private int todayOrders;
    private BigDecimal todaySales;
    private int pendingAfterSales;

    // Agent 相关
    private int todayAgentSessions;
    private double agentResolutionRate;
    private int todayTokenUsage;
    private int remainingAgentChats;

    // 安全相关
    private int todayRiskEvents;

    // 套餐信息
    private String planName;
    private LocalDate planExpireDate;

    // === Phase 6: 试用效果看板新增指标 ===

    /** 自动回答次数（AI 请求成功数） */
    private int autoAnswerCount;

    /** 人工接管次数（客服工单数） */
    private int humanTakeoverCount;

    /** 知识库命中率（0.0 ~ 1.0） */
    private double knowledgeHitRate;

    /** 商品推荐次数（product-query 工具调用数） */
    private int productRecommendCount;

    /** 用户满意率（rating >= 4 的比例，0.0 ~ 1.0） */
    private double userSatisfactionRate;

    /** 平均响应时间（毫秒） */
    private long avgResponseTime;

    // === Phase 26: 商户运营看板新增指标 ===

    /** 热门咨询问题列表（TOP 5） */
    private java.util.List<HotQuestionDTO> hotQuestions;

    /** 热门推荐商品列表（TOP 5） */
    private java.util.List<HotProductDTO> hotProducts;

    /** 未解决问题数 */
    private int unresolvedQuestionCount;

    /** Agent优化建议列表 */
    private java.util.List<String> optimizationSuggestions;

    /**
     * 热门咨询问题
     */
    @lombok.Data
    public static class HotQuestionDTO {
        private String question;
        private int count;
    }

    /**
     * 热门推荐商品
     */
    @lombok.Data
    public static class HotProductDTO {
        private Long productId;
        private String productName;
        private int recommendCount;
    }
}
