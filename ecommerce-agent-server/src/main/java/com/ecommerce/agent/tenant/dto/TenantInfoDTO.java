package com.ecommerce.agent.tenant.dto;

import lombok.Data;

/**
 * 租户信息 DTO
 */
@Data
public class TenantInfoDTO {

    private Long id;
    private String tenantCode;
    private String tenantName;
    private String contactName;
    private String contactPhone;
    private String logoUrl;
    private String domain;
    private Integer status;
    private String planName;
    private String planExpireDate;
}
