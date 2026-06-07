package com.ecommerce.agent.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 确认订单草稿请求DTO
 */
@Data
public class ConfirmOrderDraftRequest {

    @NotNull(message = "草稿ID不能为空")
    private Long draftId;
}
