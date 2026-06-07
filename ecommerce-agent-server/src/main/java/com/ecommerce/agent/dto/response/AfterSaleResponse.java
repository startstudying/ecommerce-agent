package com.ecommerce.agent.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 售后响应DTO
 */
@Data
public class AfterSaleResponse {

    private Long afterSaleId;

    private String afterSaleNo;

    private String type;

    private String typeDesc;

    private Integer status;

    private String statusDesc;

    private BigDecimal refundAmount;

    private Boolean needManualReview;

    private LocalDateTime createdAt;
}
