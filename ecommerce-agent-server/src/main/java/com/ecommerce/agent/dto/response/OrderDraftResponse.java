package com.ecommerce.agent.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单草稿响应DTO
 */
@Data
public class OrderDraftResponse {

    private Long draftId;

    private String draftNo;

    private List<OrderDraftItemResponse> items;

    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    private BigDecimal shippingFee;

    private BigDecimal payableAmount;

    private BigDecimal couponDiscount;

    private String address;

    private LocalDateTime expireAt;

    private String status;

    // 兼容字段
    public Long getId() { return draftId; }
    public String getCoupon() { return couponDiscount != null ? couponDiscount.toString() : ""; }
}
