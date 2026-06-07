package com.ecommerce.agent.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 创建订单草稿请求DTO
 */
@Data
public class CreateOrderDraftRequest {

    /**
     * 购物车项ID列表（从购物车创建时使用）
     */
    private List<Long> cartItemIds;

    /**
     * 直接购买的商品项（直接购买时使用）
     */
    private List<OrderDraftItemRequest> items;

    @NotNull(message = "地址ID不能为空")
    private Long addressId;

    private Long couponId;

    private String remark;
}
