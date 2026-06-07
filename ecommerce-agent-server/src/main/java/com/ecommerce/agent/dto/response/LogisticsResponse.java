package com.ecommerce.agent.dto.response;

import com.ecommerce.agent.entity.LogisticsTrace;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物流响应DTO
 */
@Data
public class LogisticsResponse {

    private Long logisticsId;

    private Long orderId;

    private String orderNo;

    private String companyCode;

    private String companyName;

    private String trackingNo;

    private String status;

    private String statusDesc;

    private String receiverPhone;

    private String receiverAddress;

    private LocalDateTime estimatedDeliveryTime;

    private List<LogisticsTrace> traces;
}
