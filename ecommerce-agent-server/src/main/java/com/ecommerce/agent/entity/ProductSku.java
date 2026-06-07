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
 * SKU表实体类
 */
@Data
@TableName("product_sku")
public class ProductSku {

    /**
     * SKU ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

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
     * SKU编码
     */
    @TableField("sku_code")
    private String skuCode;

    /**
     * 商品ID
     */
    @TableField("product_id")
    private Long productId;

    /**
     * SKU名称（如：红色-XL）
     */
    @TableField("sku_name")
    private String skuName;

    /**
     * 规格属性（JSON格式）
     */
    @TableField("sku_specs")
    private String skuSpecs;

    /**
     * SKU价格
     */
    @TableField("price")
    private BigDecimal price;

    /**
     * SKU原价
     */
    @TableField("origin_price")
    private BigDecimal originPrice;

    /**
     * 库存
     */
    @TableField("stock")
    private Integer stock;

    /**
     * 库存预警值
     */
    @TableField("stock_warning")
    private Integer stockWarning;

    /**
     * SKU图片
     */
    @TableField("sku_image")
    private String skuImage;

    /**
     * 条形码
     */
    @TableField("barcode")
    private String barcode;

    /**
     * 状态：0-禁用，1-启用
     */
    @TableField("status")
    private Integer status;

    /**
     * 销量
     */
    @TableField("sales_count")
    private Integer salesCount;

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

    // ===== 便捷方法 =====

    /**
     * 获取库存数量
     */
    public Integer getStockQuantity() {
        return this.stock;
    }

    /**
     * 获取颜色（从skuSpecs解析）
     */
    public String getColor() {
        return extractSpecFromJson("color", "颜色");
    }

    /**
     * 获取尺码（从skuSpecs解析）
     */
    public String getSize() {
        return extractSpecFromJson("size", "尺码");
    }

    /**
     * 获取版本（从skuSpecs解析）
     */
    public String getVersion() {
        return extractSpecFromJson("version", "版本");
    }

    /**
     * 从JSON规格中解析指定字段
     */
    private String extractSpecFromJson(String... keys) {
        if (this.skuSpecs == null || this.skuSpecs.isEmpty()) {
            return null;
        }
        try {
            com.alibaba.fastjson2.JSONObject json = com.alibaba.fastjson2.JSON.parseObject(this.skuSpecs);
            for (String key : keys) {
                if (json.containsKey(key)) {
                    return json.getString(key);
                }
            }
        } catch (Exception e) {
            // JSON解析失败，尝试简单文本匹配
            for (String key : keys) {
                String searchKey = key + "\"?:\\s*\"([^\"]+)\"";
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(searchKey);
                java.util.regex.Matcher matcher = pattern.matcher(this.skuSpecs);
                if (matcher.find()) {
                    return matcher.group(1);
                }
            }
        }
        return null;
    }
}
