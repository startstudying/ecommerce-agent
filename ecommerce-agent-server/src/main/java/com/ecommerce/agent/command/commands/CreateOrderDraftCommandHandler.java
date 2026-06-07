package com.ecommerce.agent.command.commands;

import com.ecommerce.agent.command.CommandHandler;
import com.ecommerce.agent.dto.request.CreateOrderDraftRequest;
import com.ecommerce.agent.dto.request.OrderDraftItemRequest;
import com.ecommerce.agent.dto.response.OrderDraftResponse;
import com.ecommerce.agent.service.OrderDraftService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 创建订单草稿命令处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CreateOrderDraftCommandHandler implements CommandHandler<CreateOrderDraftCommand, OrderDraftResponse> {

    private final OrderDraftService orderDraftService;

    @Override
    public OrderDraftResponse handle(CreateOrderDraftCommand command) {
        List<OrderDraftItemRequest> items = new ArrayList<>();
        List<Long> skuIdList = command.getSkuIdList();
        List<Integer> quantities = command.getQuantities();

        if (skuIdList != null && quantities != null) {
            for (int i = 0; i < skuIdList.size(); i++) {
                OrderDraftItemRequest item = new OrderDraftItemRequest();
                item.setSkuId(skuIdList.get(i));
                item.setQuantity(i < quantities.size() ? quantities.get(i) : 1);
                items.add(item);
            }
        }

        CreateOrderDraftRequest request = new CreateOrderDraftRequest();
        request.setItems(items);
        request.setAddressId(command.getAddressId());

        return orderDraftService.createOrderDraft(command.getUserId(), request);
    }

    @Override
    public String getCommandType() {
        return "CREATE_ORDER_DRAFT";
    }
}
