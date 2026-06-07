package com.ecommerce.agent.dto.request;

import lombok.Data;

/**
 * 申请退货退款请求
 */
@Data
public class ApplyReturnRefundRequest {

    private Long orderItemId;

    private String reason;

    private String description;
}
