package com.ecommerce.agent.ai.gateway.feedback.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.agent.ai.gateway.feedback.entity.AiQualityFeedback;
import com.ecommerce.agent.ai.gateway.feedback.service.AiFeedbackService;
import com.ecommerce.agent.common.Result;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * AI 反馈管理 Controller
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class AiFeedbackController {

    private final AiFeedbackService feedbackService;

    /**
     * 提交反馈（任何已认证用户）
     */
    @PostMapping("/api/ai/feedback")
    public Result<Void> submit(@RequestBody FeedbackRequest request) {
        feedbackService.submitFeedback(
                request.traceId(), request.rating(),
                request.feedbackType(), request.feedbackText());
        return Result.ok(null);
    }

    /**
     * 分页查询反馈列表（管理员/商户）
     */
    @GetMapping("/api/admin/ai/feedback")
    @SaCheckRole("merchant")
    public Result<IPage<AiQualityFeedback>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String feedbackType) {
        return Result.ok(feedbackService.listFeedbacks(page, size, feedbackType));
    }

    /**
     * 反馈请求体
     */
    public record FeedbackRequest(
            @NotNull(message = "traceId 不能为空") Long traceId,
            @NotNull(message = "rating 不能为空")
            @Min(value = 1, message = "rating 最小为 1")
            @Max(value = 5, message = "rating 最大为 5") Integer rating,
            String feedbackType,
            String feedbackText
    ) {}
}
