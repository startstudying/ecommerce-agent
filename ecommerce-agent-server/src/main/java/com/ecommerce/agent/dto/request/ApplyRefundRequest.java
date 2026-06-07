package com.ecommerce.agent.dto.request;

import lombok.Data;

/**
 * 申请退款请求
 */
@Data
public class ApplyRefundRequest {

    private Long orderItemId;

    private String reason;
}
