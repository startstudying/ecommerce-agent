package com.ecommerce.agent.dto.response;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 确认订单响应
 */
@Data
public class ConfirmOrderResponse {

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 支付单号
     */
    private String paymentNo;

    /**
     * 支付链接
     */
    private String paymentUrl;

    /**
     * 应付金额
     */
    private BigDecimal payableAmount;

    /**
     * 订单状态
     */
    private Integer orderStatus;

    /**
     * 支付状态
     */
    private Integer paymentStatus;

    /**
     * 订单状态描述
     */
    private String statusDesc;
}
