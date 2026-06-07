package com.ecommerce.agent.command.commands;

import com.ecommerce.agent.command.CommandHandler;
import com.ecommerce.agent.dto.response.AfterSaleResponse;
import com.ecommerce.agent.service.AfterSaleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 申请售后命令处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApplyAfterSaleCommandHandler implements CommandHandler<ApplyAfterSaleCommand, AfterSaleResponse> {

    private final AfterSaleService afterSaleService;

    @Override
    public AfterSaleResponse handle(ApplyAfterSaleCommand command) {
        return afterSaleService.applyRefund(
                command.getUserId(),
                command.getOrderItemId(),
                command.getReason()
        );
    }

    @Override
    public String getCommandType() {
        return "APPLY_AFTER_SALE";
    }
}
