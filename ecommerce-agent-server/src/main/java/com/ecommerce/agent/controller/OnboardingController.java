package com.ecommerce.agent.controller;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.entity.OnboardingProgress;
import com.ecommerce.agent.service.OnboardingProgressService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商户引导进度 Controller
 */
@Slf4j
@RestController
@RequestMapping("/merchant/onboarding")
@RequiredArgsConstructor
public class OnboardingController {

    private final OnboardingProgressService onboardingService;

    /**
     * 获取引导进度列表
     */
    @GetMapping
    public Result<List<OnboardingProgress>> getProgress() {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            return Result.fail("租户信息未设置");
        }

        List<OnboardingProgress> list = onboardingService.getProgress(tenantId, shopId);
        return Result.ok(list);
    }

    /**
     * 完成某个引导步骤
     */
    @PostMapping("/{stepKey}/complete")
    public Result<OnboardingProgress> completeStep(@PathVariable String stepKey) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            return Result.fail("租户信息未设置");
        }

        OnboardingProgress progress = onboardingService.completeStep(tenantId, shopId, stepKey);
        return Result.ok(progress);
    }
}
