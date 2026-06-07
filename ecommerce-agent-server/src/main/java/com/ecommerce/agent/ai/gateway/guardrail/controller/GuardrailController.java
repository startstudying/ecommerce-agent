package com.ecommerce.agent.ai.gateway.guardrail.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.agent.ai.gateway.guardrail.dto.GuardrailCheckResult;
import com.ecommerce.agent.ai.gateway.guardrail.entity.GuardrailCheckLog;
import com.ecommerce.agent.ai.gateway.guardrail.entity.GuardrailRule;
import com.ecommerce.agent.ai.gateway.guardrail.service.GuardrailRuleService;
import com.ecommerce.agent.ai.gateway.guardrail.service.GuardrailService;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 护栏规则管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/guardrails")
@RequiredArgsConstructor
public class GuardrailController {

    private final GuardrailRuleService guardrailRuleService;
    private final GuardrailService guardrailService;

    /**
     * 获取规则列表
     */
    @GetMapping
    public Result<List<GuardrailRule>> list() {
        Long tenantId = TenantContextHolder.getTenantId();
        return Result.ok(guardrailRuleService.listActiveRules(tenantId));
    }

    /**
     * 获取规则详情
     */
    @GetMapping("/{ruleCode}")
    public Result<GuardrailRule> detail(@PathVariable String ruleCode) {
        Long tenantId = TenantContextHolder.getTenantId();
        GuardrailRule rule = guardrailRuleService.getByCode(tenantId, ruleCode);
        if (rule == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "规则不存在: " + ruleCode);
        }
        return Result.ok(rule);
    }

    /**
     * 保存规则（创建/更新）
     */
    @PostMapping
    @SaCheckRole("merchant")
    public Result<Void> save(@RequestBody GuardrailRule rule) {
        Long tenantId = TenantContextHolder.getTenantId();
        rule.setTenantId(tenantId);
        guardrailRuleService.saveRule(rule);
        return Result.ok(null);
    }

    /**
     * 获取检查日志（分页）
     */
    @GetMapping("/logs")
    public Result<IPage<GuardrailCheckLog>> logs(
            @RequestParam(required = false) String ruleCode,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long tenantId = TenantContextHolder.getTenantId();
        IPage<GuardrailCheckLog> result = guardrailService.listCheckLogs(tenantId, ruleCode, page, size);
        return Result.ok(result);
    }

    /**
     * 手动测试检查
     */
    @PostMapping("/check")
    @SaCheckRole("merchant")
    public Result<GuardrailCheckResult> check(@Valid @RequestBody CheckRequest request) {
        Long tenantId = TenantContextHolder.getTenantId();
        GuardrailCheckResult result = guardrailService.doCheck(
                request.getText(), tenantId, request.getTraceId(), request.getPhase());
        return Result.ok(result);
    }

    /**
     * 手动测试检查请求体
     */
    @lombok.Data
    public static class CheckRequest {
        @NotBlank(message = "text 不能为空")
        private String text;
        private String traceId;
        /** PRE 或 POST */
        @NotBlank(message = "phase 不能为空")
        private String phase;
    }
}
