package com.ecommerce.agent.tenant.service;

import com.ecommerce.agent.tenant.entity.Shop;
import com.ecommerce.agent.tenant.entity.ShopConfig;

import java.util.List;

/**
 * 店铺服务接口
 */
public interface ShopService {

    /**
     * 根据ID获取店铺
     */
    Shop getById(Long id);

    /**
     * 获取店铺信息（包含统计）
     */
    Object getShopInfo(Long shopId);

    /**
     * 创建店铺
     */
    Shop createShop(Long tenantId, Shop shop);

    /**
     * 更新店铺信息
     */
    void updateShop(Long shopId, Object shopInfo);

    /**
     * 获取租户的所有店铺
     */
    List<Shop> getShopsByTenant(Long tenantId);

    /**
     * 获取租户的主店铺
     */
    Shop getMainShop(Long tenantId);

    /**
     * 统计店铺数量
     */
    int countShops(Long tenantId);
}
