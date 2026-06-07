package com.ecommerce.agent.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品响应DTO
 */
@Data
public class ProductResponse {

    private Long id;

    private String productName;

    private String brand;

    private String mainImage;

    private String subtitle;

    private String detail;

    private BigDecimal originPrice;

    private BigDecimal price;

    private Integer salesCount;

    // 新增字段
    private BigDecimal priceMin;

    private BigDecimal priceMax;

    private Integer stockQuantity;

    private Integer status;

    private List<ProductSkuResponse> skus;
}
