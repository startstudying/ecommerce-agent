package com.ecommerce.agent.tenant.controller;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import com.ecommerce.agent.tenant.dto.ShopConfigDTO;
import com.ecommerce.agent.tenant.dto.ShopInfoDTO;
import com.ecommerce.agent.tenant.service.ShopConfigService;
import com.ecommerce.agent.tenant.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺配置 Controller
 */
@RestController
@RequestMapping("/merchant/shop")
@RequiredArgsConstructor
public class ShopConfigController {

    private final ShopService shopService;
    private final ShopConfigService shopConfigService;

    /**
     * 获取当前店铺信息
     */
    @GetMapping("/info")
    public Result<ShopInfoDTO> getShopInfo() {
        Long shopId = TenantContextHolder.getShopId();
        if (shopId == null) {
            return Result.fail("店铺信息未设置");
        }
        Object shopInfo = shopService.getShopInfo(shopId);
        return Result.success((ShopInfoDTO) shopInfo);
    }

    /**
     * 获取店铺配置
     */
    @GetMapping("/config")
    public Result<ShopConfigDTO> getShopConfig() {
        Long shopId = TenantContextHolder.getShopId();
        if (shopId == null) {
            return Result.fail("店铺信息未设置");
        }
        return Result.ok(shopConfigService.getConfig(shopId));
    }

    /**
     * 更新店铺配置
     */
    @PutMapping("/config")
    public Result<Void> updateShopConfig(@RequestBody ShopConfigDTO config) {
        Long shopId = TenantContextHolder.getShopId();
        if (shopId == null) {
            return Result.fail("店铺信息未设置");
        }
        shopConfigService.updateConfig(shopId, config);
        return Result.ok();
    }

    /**
     * 更新店铺基本信息
     */
    @PutMapping("/info")
    public Result<Void> updateShopInfo(@RequestBody ShopInfoDTO info) {
        Long shopId = TenantContextHolder.getShopId();
        if (shopId == null) {
            return Result.fail("店铺信息未设置");
        }
        shopService.updateShop(shopId, info);
        return Result.success();
    }
}
