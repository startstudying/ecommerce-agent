package com.ecommerce.agent.dto.request;

import lombok.Data;

/**
 * 添加到购物车请求
 */
@Data
public class AddToCartRequest {

    private Long skuId;

    private Integer quantity;
}
