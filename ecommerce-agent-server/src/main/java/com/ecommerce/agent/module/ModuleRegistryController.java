package com.ecommerce.agent.module;

import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 模块注册 & 功能开关管理接口（仅平台管理员）
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class ModuleRegistryController {

    private final ModuleRegistry moduleRegistry;
    private final FeatureFlagService featureFlagService;

    /**
     * 查询所有模块及状态
     */
    @GetMapping("/modules")
    public Result<List<ModuleDefinition>> listModules() {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error(ErrorCode.FORBIDDEN);
        }
        return Result.ok(moduleRegistry.listModules());
    }

    /**
     * 启用/禁用模块
     */
    @PutMapping("/modules/{code}/status")
    public Result<Void> updateModuleStatus(@PathVariable String code, @RequestBody Map<String, String> body) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error(ErrorCode.FORBIDDEN);
        }
        String status = body.get("status");
        if (status == null || status.isBlank()) {
            return Result.error(ErrorCode.PARAM_EMPTY);
        }
        try {
            moduleRegistry.updateModuleStatus(code, status);
            return Result.ok();
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 查询所有功能开关
     */
    @GetMapping("/feature-flags")
    public Result<List<FeatureFlag>> listFeatureFlags() {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error(ErrorCode.FORBIDDEN);
        }
        return Result.ok(featureFlagService.listFlags());
    }

    /**
     * 启用/禁用功能开关
     */
    @PutMapping("/feature-flags/{key}")
    public Result<Void> updateFeatureFlag(@PathVariable String key, @RequestBody Map<String, Boolean> body) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error(ErrorCode.FORBIDDEN);
        }
        Boolean enabled = body.get("enabled");
        if (enabled == null) {
            return Result.error(ErrorCode.PARAM_EMPTY);
        }
        try {
            featureFlagService.setFlag(key, enabled);
            return Result.ok();
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
}
