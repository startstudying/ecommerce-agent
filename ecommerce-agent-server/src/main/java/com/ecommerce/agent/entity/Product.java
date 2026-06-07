package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品表实体类
 */
@Data
@TableName("product")
public class Product {

    /**
     * 商品ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商品编码
     */
    @TableField("product_code")
    private String productCode;

    /**
     * 商品名称
     */
    @TableField("product_name")
    private String productName;

    /**
     * 副标题/卖点
     */
    @TableField("subtitle")
    private String subtitle;

    /**
     * 分类ID
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 品牌
     */
    @TableField("brand")
    private String brand;

    /**
     * 主图URL
     */
    @TableField("main_image")
    private String mainImage;

    /**
     * 商品图片列表（JSON数组）
     */
    @TableField("images")
    private String images;

    /**
     * 商品详情（富文本/HTML）
     */
    @TableField("detail")
    private String detail;

    /**
     * 原价
     */
    @TableField("origin_price")
    private BigDecimal originPrice;

    /**
     * 售价
     */
    @TableField("price")
    private BigDecimal price;

    /**
     * 计量单位
     */
    @TableField("unit")
    private String unit;

    /**
     * 总库存
     */
    @TableField("stock")
    private Integer stock;

    /**
     * 销量
     */
    @TableField("sales_count")
    private Integer salesCount;

    /**
     * 状态：0-下架，1-上架，2-审核中
     */
    @TableField("status")
    private Integer status;

    /**
     * 是否热门：0-否，1-是
     */
    @TableField("is_hot")
    private Integer isHot;

    /**
     * 是否新品：0-否，1-是
     */
    @TableField("is_new")
    private Integer isNew;

    /**
     * 是否推荐：0-否，1-是
     */
    @TableField("is_recommend")
    private Integer isRecommend;

    /**
     * 重量（kg）
     */
    @TableField("weight")
    private BigDecimal weight;

    /**
     * 租户ID
     */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 商户ID（多商户系统使用）
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * SEO标题
     */
    @TableField("seo_title")
    private String seoTitle;

    /**
     * SEO关键词
     */
    @TableField("seo_keywords")
    private String seoKeywords;

    /**
     * SEO描述
     */
    @TableField("seo_description")
    private String seoDescription;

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
     * 软删除标志：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
