package com.ecommerce.agent.command.commands;

import com.ecommerce.agent.command.Command;
import com.ecommerce.agent.dto.response.OrderDraftResponse;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 创建订单草稿命令
 */
@Data
@Builder
public class CreateOrderDraftCommand implements Command<OrderDraftResponse> {

    private String idempotencyKey;

    private Long userId;

    private List<Long> skuIdList;

    private List<Integer> quantities;

    private Long addressId;

    @Override
    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    @Override
    public String getCommandType() {
        return "CREATE_ORDER_DRAFT";
    }
}
