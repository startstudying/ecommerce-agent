package com.ecommerce.agent.ai.gateway.model.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.agent.ai.gateway.model.entity.AiModelCallLog;
import com.ecommerce.agent.ai.gateway.model.entity.AiModelConfig;
import com.ecommerce.agent.ai.gateway.model.entity.AiModelRouteRule;
import com.ecommerce.agent.ai.gateway.model.service.ModelConfigService;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI 模型配置管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/models")
@RequiredArgsConstructor
public class ModelConfigController {

    private final ModelConfigService configService;

    /**
     * 获取模型列表
     */
    @GetMapping
    public Result<List<AiModelConfig>> list() {
        Long tenantId = TenantContextHolder.getTenantId();
        return Result.ok(configService.listActiveModels(tenantId));
    }

    /**
     * 保存模型配置
     */
    @PostMapping
    @SaCheckRole("merchant")
    public Result<Void> save(@RequestBody @Valid AiModelConfig config) {
        Long tenantId = TenantContextHolder.getTenantId();
        config.setTenantId(tenantId);
        configService.saveConfig(config);
        return Result.ok(null);
    }

    /**
     * 获取路由规则
     */
    @GetMapping("/routes")
    public Result<List<AiModelRouteRule>> listRoutes() {
        Long tenantId = TenantContextHolder.getTenantId();
        return Result.ok(configService.listRouteRules(tenantId));
    }

    /**
     * 获取调用日志
     */
    @GetMapping("/call-logs")
    public Result<IPage<AiModelCallLog>> callLogs(
            @RequestParam(required = false) String modelCode,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long tenantId = TenantContextHolder.getTenantId();
        return Result.ok(configService.listCallLogs(tenantId, modelCode, page, size));
    }
}
