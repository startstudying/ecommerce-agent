package com.ecommerce.agent.command.commands;

import com.ecommerce.agent.command.CommandHandler;
import com.ecommerce.agent.dto.response.ConfirmOrderResponse;
import com.ecommerce.agent.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 确认订单命令处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConfirmOrderCommandHandler implements CommandHandler<ConfirmOrderCommand, ConfirmOrderResponse> {

    private final OrderService orderService;

    @Override
    public ConfirmOrderResponse handle(ConfirmOrderCommand command) {
        return orderService.confirmOrderDraft(command.getUserId(), command.getDraftId());
    }

    @Override
    public String getCommandType() {
        return "CONFIRM_ORDER";
    }
}
