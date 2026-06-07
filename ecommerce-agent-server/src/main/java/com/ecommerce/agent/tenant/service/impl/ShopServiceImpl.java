package com.ecommerce.agent.tenant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.tenant.entity.Shop;
import com.ecommerce.agent.tenant.entity.ShopConfig;
import com.ecommerce.agent.tenant.mapper.ShopConfigMapper;
import com.ecommerce.agent.tenant.mapper.ShopMapper;
import com.ecommerce.agent.tenant.service.ShopService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 店铺服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ShopServiceImpl implements ShopService {

    private final ShopMapper shopMapper;
    private final ShopConfigMapper shopConfigMapper;

    @Override
    public Shop getById(Long id) {
        return shopMapper.selectById(id);
    }

    @Override
    public Object getShopInfo(Long shopId) {
        Shop shop = shopMapper.selectById(shopId);
        if (shop == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "店铺不存在");
        }
        ShopConfig config = shopConfigMapper.selectByShopId(shopId);
        return new Object(); // TODO: 返回完整的店铺信息DTO
    }

    @Override
    public Shop createShop(Long tenantId, Shop shop) {
        shop.setTenantId(tenantId);
        shop.setCreatedAt(LocalDateTime.now());
        shop.setUpdatedAt(LocalDateTime.now());
        shopMapper.insert(shop);

        // 创建默认店铺配置
        ShopConfig config = new ShopConfig();
        config.setShopId(shop.getId());
        config.setTenantId(tenantId);
        config.setCreatedAt(LocalDateTime.now());
        config.setUpdatedAt(LocalDateTime.now());
        shopConfigMapper.insert(config);

        log.info("Created shop: {} for tenant: {}", shop.getShopCode(), tenantId);
        return shop;
    }

    @Override
    public void updateShop(Long shopId, Object shopInfo) {
        // TODO: 实现店铺更新
    }

    @Override
    public List<Shop> getShopsByTenant(Long tenantId) {
        return shopMapper.selectByTenantId(tenantId);
    }

    @Override
    public Shop getMainShop(Long tenantId) {
        return shopMapper.selectMainShop(tenantId);
    }

    @Override
    public int countShops(Long tenantId) {
        return shopMapper.countByTenantId(tenantId);
    }
}
