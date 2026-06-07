package com.ecommerce.agent.ai.gateway.feedback.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.ai.gateway.feedback.api.FeedbackApi;
import com.ecommerce.agent.ai.gateway.feedback.entity.AiQualityFeedback;
import com.ecommerce.agent.ai.gateway.feedback.mapper.AiQualityFeedbackMapper;
import com.ecommerce.agent.entity.AiRequestTrace;
import com.ecommerce.agent.ai.gateway.trace.AiTraceQueryService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI 质量反馈服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiFeedbackService implements FeedbackApi {

    private final AiQualityFeedbackMapper feedbackMapper;
    private final AiTraceQueryService aiTraceQueryService;

    /**
     * 提交反馈
     *
     * @param traceId      请求链路 ID
     * @param rating       评分 1-5
     * @param feedbackType 反馈类型
     * @param feedbackText 反馈文本
     */
    public void submitFeedback(Long traceId, Integer rating, String feedbackType, String feedbackText) {
        // 验证 traceId 存在
        AiRequestTrace trace = aiTraceQueryService.findTraceByTraceId(String.valueOf(traceId));
        if (trace == null) {
            throw new IllegalArgumentException("请求链路不存在: traceId=" + traceId);
        }

        AiQualityFeedback feedback = new AiQualityFeedback();
        feedback.setTraceId(String.valueOf(traceId));
        feedback.setTenantId(TenantContextHolder.getTenantId());
        feedback.setShopId(TenantContextHolder.getShopId());
        feedback.setUserId(TenantContextHolder.getUserId());
        feedback.setRating(rating);
        feedback.setFeedbackType(feedbackType);
        feedback.setFeedbackText(feedbackText);
        feedback.setCreatedAt(LocalDateTime.now());
        feedbackMapper.insert(feedback);
        log.info("Feedback submitted: traceId={}, rating={}, type={}", traceId, rating, feedbackType);
    }

    /**
     * 计算满意率（rating >= 4 的比例）
     *
     * @param tenantId  租户 ID
     * @param shopId    店铺 ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 满意率百分比（保留一位小数），无数据返回 0.0
     */
    public double getSatisfactionRate(Long tenantId, Long shopId,
                                      LocalDateTime startTime, LocalDateTime endTime) {
        Long total = feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .eq(AiQualityFeedback::getTenantId, tenantId)
                        .eq(AiQualityFeedback::getShopId, shopId)
                        .between(AiQualityFeedback::getCreatedAt, startTime, endTime)
        );
        if (total == 0) {
            return 0.0;
        }
        Long satisfied = feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .eq(AiQualityFeedback::getTenantId, tenantId)
                        .eq(AiQualityFeedback::getShopId, shopId)
                        .between(AiQualityFeedback::getCreatedAt, startTime, endTime)
                        .ge(AiQualityFeedback::getRating, 4)
        );
        return Math.round(satisfied * 1000.0 / total) / 10.0;
    }

    /**
     * 分页查询反馈列表
     *
     * @param page         页码
     * @param size         每页条数
     * @param feedbackType 反馈类型（可选）
     * @return 分页结果
     */
    public IPage<AiQualityFeedback> listFeedbacks(Integer page, Integer size, String feedbackType) {
        Long tenantId = TenantContextHolder.getTenantId();
        LambdaQueryWrapper<AiQualityFeedback> wrapper = new LambdaQueryWrapper<AiQualityFeedback>()
                .eq(AiQualityFeedback::getTenantId, tenantId)
                .eq(feedbackType != null && !feedbackType.isBlank(), AiQualityFeedback::getFeedbackType, feedbackType)
                .orderByDesc(AiQualityFeedback::getCreatedAt);
        return feedbackMapper.selectPage(new Page<>(page, size), wrapper);
    }

    // --- FeedbackQueryApi implementation ---

    @Override
    public double getSatisfactionRate(List<Long> tenantIds) {
        if (tenantIds == null || tenantIds.isEmpty()) return 0.0;
        Long total = feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .in(AiQualityFeedback::getTenantId, tenantIds)
        );
        if (total == 0) return 0.0;
        Long satisfied = feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .in(AiQualityFeedback::getTenantId, tenantIds)
                        .ge(AiQualityFeedback::getRating, 4)
        );
        return Math.round(satisfied * 1000.0 / total) / 10.0;
    }

    @Override
    public double getSatisfactionRate(Long tenantId, Long shopId) {
        Long total = feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .eq(AiQualityFeedback::getTenantId, tenantId)
                        .eq(AiQualityFeedback::getShopId, shopId)
        );
        if (total == 0) return 0.0;
        Long satisfied = feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .eq(AiQualityFeedback::getTenantId, tenantId)
                        .eq(AiQualityFeedback::getShopId, shopId)
                        .ge(AiQualityFeedback::getRating, 4)
        );
        return Math.round(satisfied * 1000.0 / total) / 10.0;
    }

    @Override
    public Long countByTenantId(Long tenantId) {
        return feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .eq(AiQualityFeedback::getTenantId, tenantId)
        );
    }

    @Override
    public Long countSatisfied(Long tenantId) {
        return feedbackMapper.selectCount(
                new LambdaQueryWrapper<AiQualityFeedback>()
                        .eq(AiQualityFeedback::getTenantId, tenantId)
                        .ge(AiQualityFeedback::getRating, 4)
        );
    }
}
