package com.ecommerce.agent.dto.response;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单草稿明细响应DTO
 */
@Data
public class OrderDraftItemResponse {

    private Long productId;

    private String productName;

    private Long skuId;

    private String skuName;

    private String productImage;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal totalPrice;
}
