package com.ecommerce.agent.dto.request;

import lombok.Data;

/**
 * 申请换货请求
 */
@Data
public class ApplyExchangeRequest {

    private Long orderItemId;

    private Long newSkuId;

    private String reason;
}
