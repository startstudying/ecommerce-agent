package com.ecommerce.agent.command.commands;

import com.ecommerce.agent.command.Command;
import com.ecommerce.agent.dto.response.PaymentResponse;
import lombok.Builder;
import lombok.Data;

/**
 * 模拟支付命令
 */
@Data
@Builder
public class MockPayCommand implements Command<PaymentResponse> {

    private String idempotencyKey;

    private Long userId;

    private String paymentNo;

    @Override
    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    @Override
    public String getCommandType() {
        return "MOCK_PAY";
    }
}
