package com.ecommerce.agent.dto.request;

import lombok.Data;

/**
 * 更新购物车商品请求
 */
@Data
public class UpdateCartItemRequest {

    private Integer quantity;
}
