package com.ecommerce.agent.merchant.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品 CSV 导入行 DTO
 */
@Data
public class ProductImportRow {

    /** 行号（1-based，用于错误定位） */
    private int rowNumber;

    /** 商品名称 */
    private String productName;

    /** 分类名称 */
    private String categoryName;

    /** 售价 */
    private BigDecimal price;

    /** 库存 */
    private Integer stock;

    /** 商品描述 */
    private String description;

    /** 卖点 */
    private String sellingPoints;

    /** 主图 URL（可选） */
    private String imageUrl;

    /** SKU 名称（可选） */
    private String skuName;

    /** 校验错误列表 */
    private java.util.List<String> errors;

    /** 是否校验通过 */
    public boolean isValid() {
        return errors == null || errors.isEmpty();
    }
}
