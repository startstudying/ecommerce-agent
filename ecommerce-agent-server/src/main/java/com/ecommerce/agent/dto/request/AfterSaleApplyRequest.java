package com.ecommerce.agent.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 售后申请请求DTO
 */
@Data
public class AfterSaleApplyRequest {

    @NotNull(message = "订单项ID不能为空")
    private Long orderItemId;

    @NotBlank(message = "售后类型不能为空")
    private String type;

    @NotBlank(message = "售后原因不能为空")
    private String reason;

    private String description;
}
