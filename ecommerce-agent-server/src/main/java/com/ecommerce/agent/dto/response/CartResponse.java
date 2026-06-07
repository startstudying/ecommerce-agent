package com.ecommerce.agent.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车响应DTO
 */
@Data
public class CartResponse {

    private Long cartId;

    private Long cartItemId;

    private Long productId;

    private String productName;

    private String productImage;

    private Long skuId;

    private String skuName;

    private String skuSpecs;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal totalPrice;

    private Boolean checked;

    private Integer stockQuantity;

    private Boolean available;

    private String unavailableReason;
}
