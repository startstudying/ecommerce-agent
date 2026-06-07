package com.ecommerce.agent.tenant.dto;

import lombok.Data;

/**
 * 店铺配置 DTO
 */
@Data
public class ShopConfigDTO {

    private Long tenantId;

    // Agent 配置
    private boolean agentEnabled;
    private String agentWelcomeMessage;
    private String agentStyle;
    private boolean autoCreateDraft;
    private boolean autoRecommendProduct;
    private boolean enableAfterSale;

    // 业务政策
    private String returnPolicy;
    private String exchangePolicy;
    private String shippingPolicy;
    private String defaultShippingTime;
    private Integer defaultReturnDays;

    // 人工客服
    private boolean manualServiceEnabled;
    private String manualServiceWechat;
    private String manualServicePhone;
    private String manualServiceHours;
    private Integer escalationThreshold;

    // 外观配置
    private String primaryColor;
    private String chatBackground;
    private String customCss;
}
