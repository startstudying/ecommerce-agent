package com.ecommerce.agent.tenant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.tenant.entity.Shop;
import com.ecommerce.agent.tenant.entity.ShopConfig;
import com.ecommerce.agent.tenant.mapper.ShopConfigMapper;
import com.ecommerce.agent.tenant.mapper.ShopMapper;
import com.ecommerce.agent.tenant.dto.ShopConfigDTO;
import com.ecommerce.agent.tenant.service.ShopConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 店铺配置服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ShopConfigServiceImpl implements ShopConfigService {

    private final ShopConfigMapper shopConfigMapper;

    @Override
    public ShopConfigDTO getConfig(Long shopId) {
        ShopConfig config = shopConfigMapper.selectByShopId(shopId);
        if (config == null) {
            // 返回默认配置
            return getDefaultConfig();
        }

        ShopConfigDTO dto = new ShopConfigDTO();
        BeanUtils.copyProperties(config, dto);
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConfig(Long shopId, ShopConfigDTO dto) {
        ShopConfig existing = shopConfigMapper.selectByShopId(shopId);

        if (existing == null) {
            // 创建新配置
            existing = new ShopConfig();
            existing.setShopId(shopId);
            existing.setTenantId(dto.getTenantId());
            existing.setCreatedAt(LocalDateTime.now());
        }

        BeanUtils.copyProperties(dto, existing);
        existing.setUpdatedAt(LocalDateTime.now());

        if (existing.getId() == null) {
            shopConfigMapper.insert(existing);
        } else {
            shopConfigMapper.updateById(existing);
        }

        log.info("Updated shop config: shopId={}", shopId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initConfig(Long tenantId, Long shopId) {
        ShopConfig config = new ShopConfig();
        config.setTenantId(tenantId);
        config.setShopId(shopId);
        config.setAgentEnabled(1);
        config.setAgentWelcomeMessage("你好！我是您的智能购物助手，有什么可以帮您的吗？");
        config.setAgentStyle("FRIENDLY");
        config.setAutoCreateDraft(0);
        config.setAutoRecommendProduct(1);
        config.setEnableAfterSale(1);
        config.setManualServiceEnabled(1);
        config.setManualServiceHours("9:00-18:00");
        config.setEscalationThreshold(3);
        config.setPrimaryColor("#1677ff");
        config.setCreatedAt(LocalDateTime.now());
        config.setUpdatedAt(LocalDateTime.now());

        shopConfigMapper.insert(config);
        log.info("Initialized shop config: tenantId={}, shopId={}", tenantId, shopId);
    }

    @Override
    public ShopConfig getConfigEntity(Long shopId) {
        return shopConfigMapper.selectByShopId(shopId);
    }

    @Override
    public String buildAgentSystemPrompt(Long shopId) {
        ShopConfig config = getConfigEntity(shopId);
        if (config == null) {
            return getDefaultSystemPrompt();
        }

        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个电商智能购物助手。\n\n");

        // 欢迎语
        prompt.append("欢迎语：").append(config.getAgentWelcomeMessage()).append("\n\n");

        // 业务政策
        if (config.getReturnPolicy() != null) {
            prompt.append("退货政策：").append(config.getReturnPolicy()).append("\n");
        }
        if (config.getExchangePolicy() != null) {
            prompt.append("换货政策：").append(config.getExchangePolicy()).append("\n");
        }
        if (config.getShippingPolicy() != null) {
            prompt.append("发货政策：").append(config.getShippingPolicy()).append("\n");
        }

        // 人工客服
        if (config.getManualServiceEnabled() != null && config.getManualServiceEnabled() == 1) {
            prompt.append("\n如有需要，用户可以联系人工客服。\n");
            if (config.getManualServiceHours() != null) {
                prompt.append("人工客服时间：").append(config.getManualServiceHours()).append("\n");
            }
        }

        return prompt.toString();
    }

    /**
     * 获取默认配置
     */
    private ShopConfigDTO getDefaultConfig() {
        ShopConfigDTO dto = new ShopConfigDTO();
        dto.setAgentEnabled(true);
        dto.setAgentWelcomeMessage("你好！我是您的智能购物助手，有什么可以帮您的吗？");
        dto.setAgentStyle("FRIENDLY");
        dto.setAutoCreateDraft(false);
        dto.setAutoRecommendProduct(true);
        dto.setEnableAfterSale(true);
        dto.setManualServiceEnabled(true);
        dto.setManualServiceHours("9:00-18:00");
        dto.setEscalationThreshold(3);
        dto.setPrimaryColor("#1677ff");
        return dto;
    }

    /**
     * 获取默认系统 Prompt
     */
    private String getDefaultSystemPrompt() {
        return "你是一个电商智能购物助手，可以帮助用户查询商品、创建订单、查询物流和处理售后。";
    }
}
