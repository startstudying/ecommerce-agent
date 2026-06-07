package com.ecommerce.agent.dto.response;

import lombok.Data;

import java.math.BigDecimal;

/**
 * SKU响应DTO
 */
@Data
public class ProductSkuResponse {

    private Long id;

    private String skuCode;

    private String skuName;

    private String color;

    private String size;

    private String version;

    private String material;

    private BigDecimal price;

    private Integer stockQuantity;
}
