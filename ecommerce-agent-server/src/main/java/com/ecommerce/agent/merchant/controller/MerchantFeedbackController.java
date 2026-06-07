package com.ecommerce.agent.merchant.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.entity.MerchantFeedback;
import com.ecommerce.agent.merchant.dto.MerchantFeedbackRequest;
import com.ecommerce.agent.merchant.service.MerchantFeedbackService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 商户反馈 Controller
 */
@RestController
@RequestMapping("/merchant/feedback")
@RequiredArgsConstructor
public class MerchantFeedbackController {

    private final MerchantFeedbackService merchantFeedbackService;

    /**
     * 提交反馈
     */
    @PostMapping
    public Result<MerchantFeedback> submitFeedback(@RequestBody MerchantFeedbackRequest request) {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            return Result.fail("租户信息未设置");
        }

        try {
            MerchantFeedback feedback = merchantFeedbackService.submitFeedback(request);
            return Result.ok(feedback);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 获取反馈列表
     */
    @GetMapping
    public Result<Page<MerchantFeedback>> getFeedbackList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String feedbackType) {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            return Result.fail("租户信息未设置");
        }

        Page<MerchantFeedback> result = merchantFeedbackService.getFeedbackList(page, size, status, feedbackType);
        return Result.ok(result);
    }

    /**
     * 获取反馈类型列表
     */
    @GetMapping("/types")
    public Result<List<Map<String, String>>> getFeedbackTypes() {
        return Result.ok(merchantFeedbackService.getFeedbackTypes());
    }
}
