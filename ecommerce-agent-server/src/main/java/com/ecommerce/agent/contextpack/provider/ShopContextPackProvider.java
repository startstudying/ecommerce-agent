package com.ecommerce.agent.contextpack.provider;

import com.ecommerce.agent.contextpack.ContextPack;
import com.ecommerce.agent.contextpack.ContextPackProvider;
import com.ecommerce.agent.contextpack.ContextPackRequest;
import com.ecommerce.agent.tenant.entity.Shop;
import com.ecommerce.agent.tenant.service.ShopConfigService;
import com.ecommerce.agent.tenant.service.ShopService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 店铺信息上下文包提供者
 * 包含店铺名称、政策、配送规则等信息。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ShopContextPackProvider implements ContextPackProvider {

    private final ShopService shopService;
    private final ShopConfigService shopConfigService;

    @Override
    public String getName() {
        return "shop-context";
    }

    @Override
    public int getDefaultPriority() {
        return 3;
    }

    @Override
    public int getDefaultTokenBudget() {
        return 500;
    }

    @Override
    public ContextPack build(ContextPackRequest request) {
        Long shopId = request.getShopId();
        if (shopId == null) {
            return null;
        }

        StringBuilder sb = new StringBuilder();

        try {
            Shop shop = shopService.getById(shopId);
            if (shop != null) {
                sb.append("店铺: ").append(shop.getShopName());
                if (shop.getDescription() != null && !shop.getDescription().isEmpty()) {
                    sb.append("\n简介: ").append(shop.getDescription());
                }
                if (shop.getBusinessHours() != null) {
                    sb.append("\n营业时间: ").append(shop.getBusinessHours());
                }
                if (shop.getContactPhone() != null) {
                    sb.append("\n客服电话: ").append(shop.getContactPhone());
                }
                sb.append("\n");
            }
        } catch (Exception e) {
            log.debug("Failed to load shop info for shopId={}: {}", shopId, e.getMessage());
        }

        // 获取店铺配置中的 Agent 提示词（含政策、配送规则）
        try {
            String agentPrompt = shopConfigService.buildAgentSystemPrompt(shopId);
            if (agentPrompt != null && !agentPrompt.isEmpty()) {
                sb.append("店铺政策:\n").append(agentPrompt);
            }
        } catch (Exception e) {
            log.debug("Failed to load shop config for shopId={}: {}", shopId, e.getMessage());
        }

        if (sb.length() == 0) {
            return null;
        }

        return ContextPack.builder()
                .name(getName())
                .priority(getDefaultPriority())
                .tokenBudget(getDefaultTokenBudget())
                .content(sb.toString())
                .compressed(false)
                .metadata(Map.of("shopId", shopId))
                .build();
    }
}
