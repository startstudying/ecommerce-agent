package com.ecommerce.agent.merchant.dto;

import lombok.Data;

/**
 * 线索转试用请求
 */
@Data
public class ConvertLeadRequest {

    /** 租户名称 */
    private String tenantName;

    /** 租户编码 */
    private String tenantCode;

    /** 试用套餐 */
    private String trialPlan;
}
