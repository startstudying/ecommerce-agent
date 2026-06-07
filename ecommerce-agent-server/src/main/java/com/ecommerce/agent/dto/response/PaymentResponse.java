package com.ecommerce.agent.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付响应DTO
 */
@Data
public class PaymentResponse {

    private Long paymentId;

    private String paymentNo;

    private String orderNo;

    private String paymentUrl;

    private BigDecimal paymentAmount;

    private Integer paymentStatus;

    private String statusDesc;

    private LocalDateTime expireAt;

    private LocalDateTime createdAt;
}
