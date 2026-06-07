package com.ecommerce.agent.ai.gateway.feedback.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.ai.gateway.feedback.api.FeedbackQueryApi;
import com.ecommerce.agent.ai.gateway.feedback.entity.AiQualityFeedback;
import com.ecommerce.agent.ai.gateway.feedback.mapper.AiQualityFeedbackMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI 质量反馈只读查询服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackQueryService implements FeedbackQueryApi {

    private final AiQualityFeedbackMapper feedbackMapper;

    /**
     * 计算多个租户的满意率（rating >= 4 的比例）
     *
     * @return 满意率百分比（保留一位小数），无数据返回 0.0
     */
    public double getSatisfactionRate(List<Long> tenantIds) {
        Long total = feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .in(AiQualityFeedback::getTenantId, tenantIds)
        );
        if (total == 0) {
            return 0.0;
        }
        Long satisfied = feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .in(AiQualityFeedback::getTenantId, tenantIds)
                        .ge(AiQualityFeedback::getRating, 4)
        );
        return Math.round(satisfied * 1000.0 / total) / 10.0;
    }

    /**
     * 计算单个租户+店铺的满意率
     *
     * @return 满意率百分比（保留一位小数），无数据返回 0.0
     */
    public double getSatisfactionRate(Long tenantId, Long shopId) {
        Long total = feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .eq(AiQualityFeedback::getTenantId, tenantId)
                        .eq(AiQualityFeedback::getShopId, shopId)
        );
        if (total == 0) {
            return 0.0;
        }
        Long satisfied = feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .eq(AiQualityFeedback::getTenantId, tenantId)
                        .eq(AiQualityFeedback::getShopId, shopId)
                        .ge(AiQualityFeedback::getRating, 4)
        );
        return Math.round(satisfied * 1000.0 / total) / 10.0;
    }

    /**
     * 统计指定租户的反馈总数
     */
    public Long countByTenantId(Long tenantId) {
        return feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .eq(AiQualityFeedback::getTenantId, tenantId)
        );
    }

    /**
     * 统计指定租户的满意反馈数（rating >= 4）
     */
    public Long countSatisfied(Long tenantId) {
        return feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .eq(AiQualityFeedback::getTenantId, tenantId)
                        .ge(AiQualityFeedback::getRating, 4)
        );
    }
}
