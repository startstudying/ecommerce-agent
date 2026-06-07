package com.ecommerce.agent.command.commands;

import com.ecommerce.agent.command.Command;
import com.ecommerce.agent.dto.response.ConfirmOrderResponse;
import lombok.Builder;
import lombok.Data;

/**
 * 确认订单命令（草稿转正式订单）
 */
@Data
@Builder
public class ConfirmOrderCommand implements Command<ConfirmOrderResponse> {

    private String idempotencyKey;

    private Long userId;

    private Long draftId;

    @Override
    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    @Override
    public String getCommandType() {
        return "CONFIRM_ORDER";
    }
}
