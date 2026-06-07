package com.ecommerce.agent.tenant.controller;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import com.ecommerce.agent.tenant.dto.TrialDashboardDTO;
import com.ecommerce.agent.tenant.service.TrialAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 平台试用运营看板 Controller
 * 仅平台管理员可访问
 */
@RestController
@RequestMapping("/api/admin/trials")
@RequiredArgsConstructor
public class TrialAdminController {

    private final TrialAdminService trialAdminService;

    /**
     * 试用统计概览
     */
    @GetMapping("/stats")
    public Result<TrialDashboardDTO> getStats() {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }
        TrialDashboardDTO stats = trialAdminService.getStats();
        return Result.ok(stats);
    }

    /**
     * 试用商户列表（分页）
     */
    @GetMapping("/merchants")
    public Result<Map<String, Object>> getMerchants(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }
        Map<String, Object> result = trialAdminService.getMerchantList(page, size);
        return Result.ok(result);
    }
}
