package com.ecommerce.agent.command.commands;

import com.ecommerce.agent.command.CommandHandler;
import com.ecommerce.agent.dto.response.PaymentResponse;
import com.ecommerce.agent.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 模拟支付命令处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MockPayCommandHandler implements CommandHandler<MockPayCommand, PaymentResponse> {

    private final PaymentService paymentService;

    @Override
    public PaymentResponse handle(MockPayCommand command) {
        return paymentService.mockPaySuccess(command.getUserId(), command.getPaymentNo());
    }

    @Override
    public String getCommandType() {
        return "MOCK_PAY";
    }
}
