package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 行业模板实体类
 * 映射 industry_template 表
 */
@Data
@TableName("industry_template")
public class IndustryTemplate {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 行业编码 */
    @TableField("industry_code")
    private String industryCode;

    /** 行业名称 */
    @TableField("industry_name")
    private String industryName;

    /** FAQ模板数据(JSON) */
    @TableField("faq_template")
    private String faqTemplate;

    /** 商品字段模板(JSON) */
    @TableField("product_fields")
    private String productFields;

    /** Agent欢迎语模板 */
    @TableField("agent_welcome")
    private String agentWelcome;

    /** 发货政策模板 */
    @TableField("shipping_policy")
    private String shippingPolicy;

    /** 退货政策模板 */
    @TableField("return_policy")
    private String returnPolicy;

    @TableField("is_active")
    private Boolean isActive;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
