package com.ecommerce.agent.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 正式订单响应DTO
 */
@Data
public class SalesOrderResponse {

    private Long orderId;

    private String orderNo;

    private List<OrderDraftItemResponse> items;

    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    private BigDecimal shippingFee;

    private BigDecimal payableAmount;

    private Integer orderStatus;

    private Integer paymentStatus;

    private Integer logisticsStatus;

    private String statusDesc;

    private String paymentStatusDesc;

    private String address;

    private LocalDateTime createdAt;
}
