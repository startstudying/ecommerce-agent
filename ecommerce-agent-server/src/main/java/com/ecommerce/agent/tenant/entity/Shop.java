package com.ecommerce.agent.tenant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 店铺表实体类
 */
@Data
@TableName("shop")
public class Shop {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID
     */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 店铺编码
     */
    @TableField("shop_code")
    private String shopCode;

    /**
     * 店铺名称
     */
    @TableField("shop_name")
    private String shopName;

    /**
     * 店铺类型：1-自营，2-入驻
     */
    @TableField("shop_type")
    private Integer shopType;

    /**
     * 店铺Logo
     */
    @TableField("logo_url")
    private String logoUrl;

    /**
     * 店铺横幅
     */
    @TableField("banner_url")
    private String bannerUrl;

    /**
     * 店铺描述
     */
    @TableField("description")
    private String description;

    /**
     * 客服电话
     */
    @TableField("contact_phone")
    private String contactPhone;

    /**
     * 客服邮箱
     */
    @TableField("contact_email")
    private String contactEmail;

    /**
     * 营业时间
     */
    @TableField("business_hours")
    private String businessHours;

    /**
     * 店铺地址
     */
    @TableField("address")
    private String address;

    /**
     * 状态：0-关闭，1-营业中，2-装修中
     */
    @TableField("status")
    private Integer status;

    /**
     * 排序号
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 是否主店铺：0-否，1-是
     */
    @TableField("is_main")
    private Integer isMain;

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

    /**
     * 软删除标记
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
