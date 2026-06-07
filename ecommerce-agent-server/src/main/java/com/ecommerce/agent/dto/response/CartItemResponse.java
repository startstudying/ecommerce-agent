package com.ecommerce.agent.dto.response;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车项响应DTO
 */
@Data
public class CartItemResponse {

    private Long id;

    private Long productId;

    private String productName;

    private Long skuId;

    private String skuName;

    private String productImage;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal totalPrice;

    private Boolean checked;

    private Integer stockQuantity;
}
