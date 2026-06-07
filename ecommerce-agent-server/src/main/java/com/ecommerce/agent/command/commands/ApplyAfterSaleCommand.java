package com.ecommerce.agent.command.commands;

import com.ecommerce.agent.command.Command;
import com.ecommerce.agent.dto.response.AfterSaleResponse;
import lombok.Builder;
import lombok.Data;

/**
 * 申请售后命令
 */
@Data
@Builder
public class ApplyAfterSaleCommand implements Command<AfterSaleResponse> {

    private String idempotencyKey;

    private Long userId;

    private Long orderItemId;

    private String reason;

    private String description;

    @Override
    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    @Override
    public String getCommandType() {
        return "APPLY_AFTER_SALE";
    }
}
