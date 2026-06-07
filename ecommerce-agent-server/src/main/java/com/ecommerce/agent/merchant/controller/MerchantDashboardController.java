package com.ecommerce.agent.merchant.controller;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.merchant.dto.DashboardStatsDTO;
import com.ecommerce.agent.merchant.service.MerchantDashboardService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商户数据概览 Controller
 */
@RestController
@RequestMapping("/merchant/dashboard")
@RequiredArgsConstructor
public class MerchantDashboardController {

    private final MerchantDashboardService merchantDashboardService;

    /**
     * 获取数据概览
     */
    @GetMapping("/stats")
    public Result<DashboardStatsDTO> getDashboardStats() {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        if (tenantId == null || shopId == null) {
            return Result.fail("租户或店铺信息未设置");
        }

        DashboardStatsDTO stats = merchantDashboardService.getDashboardStats(tenantId, shopId);
        return Result.ok(stats);
    }
}
