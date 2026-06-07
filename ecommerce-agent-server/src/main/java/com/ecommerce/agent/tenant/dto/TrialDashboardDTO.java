package com.ecommerce.agent.tenant.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 试用运营看板统计数据 DTO
 */
@Data
public class TrialDashboardDTO {

    /** 试用商户总数（trial_status = 'ACTIVE'） */
    private Integer activeTrialCount;

    /** 活跃商户数量（近 7 天有会话的试用商户） */
    private Integer activeMerchantCount;

    /** 试用即将到期商户（3 天内到期） */
    private Integer expiringCount;

    /** 总会话数（所有试用商户累计） */
    private Long totalSessions;

    /** 总 Token 成本 */
    private BigDecimal totalTokenCost;

    /** 平均满意率（rating >= 4 的比例，百分比） */
    private Double avgSatisfactionRate;

    /** 人工接管率（工单数 / 总会话数，百分比） */
    private Double humanTakeoverRate;

    /** 失败最多的场景 TOP 1 */
    private String topFailureScene;

    /** 高风险事件数量 */
    private Integer highRiskEventCount;
}
