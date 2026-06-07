package com.ecommerce.agent.tenant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 店铺配置表实体类
 */
@Data
@TableName("shop_config")
public class ShopConfig {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 租户ID
     */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * Agent是否启用：0-禁用，1-启用
     */
    @TableField("agent_enabled")
    private Integer agentEnabled;

    /**
     * 欢迎语
     */
    @TableField("agent_welcome_message")
    private String agentWelcomeMessage;

    /**
     * Agent风格：FRIENDLY-友好，PROFESSIONAL-专业，CONCISE-简洁
     */
    @TableField("agent_style")
    private String agentStyle;

    /**
     * 自定义Agent系统Prompt
     */
    @TableField("agent_system_prompt")
    private String agentSystemPrompt;

    /**
     * 是否自动创建订单草稿：0-否，1-是
     */
    @TableField("auto_create_draft")
    private Integer autoCreateDraft;

    /**
     * 是否自动推荐商品：0-否，1-是
     */
    @TableField("auto_recommend_product")
    private Integer autoRecommendProduct;

    /**
     * 是否启用售后：0-否，1-是
     */
    @TableField("enable_after_sale")
    private Integer enableAfterSale;

    /**
     * 退货政策
     */
    @TableField("return_policy")
    private String returnPolicy;

    /**
     * 换货政策
     */
    @TableField("exchange_policy")
    private String exchangePolicy;

    /**
     * 发货政策
     */
    @TableField("shipping_policy")
    private String shippingPolicy;

    /**
     * 默认发货时效
     */
    @TableField("default_shipping_time")
    private String defaultShippingTime;

    /**
     * 默认退货天数
     */
    @TableField("default_return_days")
    private Integer defaultReturnDays;

    /**
     * 人工客服是否启用：0-否，1-是
     */
    @TableField("manual_service_enabled")
    private Integer manualServiceEnabled;

    /**
     * 客服微信号
     */
    @TableField("manual_service_wechat")
    private String manualServiceWechat;

    /**
     * 客服电话
     */
    @TableField("manual_service_phone")
    private String manualServicePhone;

    /**
     * 人工服务时间
     */
    @TableField("manual_service_hours")
    private String manualServiceHours;

    /**
     * 转人工阈值（连续失败次数）
     */
    @TableField("escalation_threshold")
    private Integer escalationThreshold;

    /**
     * 大额订单转人工金额阈值
     */
    @TableField("escalation_amount")
    private BigDecimal escalationAmount;

    /**
     * 主题色
     */
    @TableField("primary_color")
    private String primaryColor;

    /**
     * 聊天背景图
     */
    @TableField("chat_background")
    private String chatBackground;

    /**
     * 自定义CSS
     */
    @TableField("custom_css")
    private String customCss;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
