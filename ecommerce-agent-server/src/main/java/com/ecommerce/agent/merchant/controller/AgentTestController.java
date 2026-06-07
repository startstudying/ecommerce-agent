package com.ecommerce.agent.merchant.controller;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.merchant.dto.AgentTestFeedbackRequest;
import com.ecommerce.agent.merchant.dto.AgentTestRequest;
import com.ecommerce.agent.merchant.dto.AgentTestResponse;
import com.ecommerce.agent.merchant.service.AgentTestService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Agent 测试台 Controller
 */
@Slf4j
@RestController
@RequestMapping("/merchant/agent")
@RequiredArgsConstructor
public class AgentTestController {

    private final AgentTestService agentTestService;

    /**
     * 发送测试问题
     */
    @PostMapping("/test")
    public Result<AgentTestResponse> testAgent(@RequestBody AgentTestRequest request) {
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return Result.fail("测试问题不能为空");
        }

        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            return Result.fail("租户或店铺信息未设置");
        }

        try {
            AgentTestResponse response = agentTestService.testAgent(request.getMessage());
            return Result.ok(response);
        } catch (Exception e) {
            log.error("Agent test failed: message={}", request.getMessage(), e);
            return Result.error("Agent 测试失败: " + e.getMessage());
        }
    }

    /**
     * 提交测试反馈
     */
    @PostMapping("/test/feedback")
    public Result<Void> submitFeedback(@RequestBody AgentTestFeedbackRequest request) {
        if (request.getTraceId() == null || request.getTraceId().isBlank()) {
            return Result.fail("traceId 不能为空");
        }
        if (request.getFeedbackType() == null || request.getFeedbackType().isBlank()) {
            return Result.fail("反馈类型不能为空");
        }

        try {
            agentTestService.submitFeedback(request);
            return Result.ok();
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("Submit feedback failed: traceId={}", request.getTraceId(), e);
            return Result.error("反馈提交失败");
        }
    }
}
