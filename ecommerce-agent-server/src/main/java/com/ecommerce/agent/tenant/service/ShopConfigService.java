package com.ecommerce.agent.tenant.service;

import com.ecommerce.agent.tenant.entity.ShopConfig;
import com.ecommerce.agent.tenant.dto.ShopConfigDTO;

/**
 * 店铺配置服务
 */
public interface ShopConfigService {

    /**
     * 获取店铺配置
     */
    ShopConfigDTO getConfig(Long shopId);

    /**
     * 更新店铺配置
     */
    void updateConfig(Long shopId, ShopConfigDTO config);

    /**
     * 初始化店铺配置
     */
    void initConfig(Long tenantId, Long shopId);

    /**
     * 获取原始配置实体
     */
    ShopConfig getConfigEntity(Long shopId);

    /**
     * 构建 Agent System Prompt
     */
    String buildAgentSystemPrompt(Long shopId);
}
