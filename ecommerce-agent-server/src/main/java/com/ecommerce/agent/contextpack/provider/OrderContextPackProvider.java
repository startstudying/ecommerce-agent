package com.ecommerce.agent.contextpack.provider;

import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.contextpack.ContextPack;
import com.ecommerce.agent.contextpack.ContextPackProvider;
import com.ecommerce.agent.contextpack.ContextPackRequest;
import com.ecommerce.agent.dto.response.SalesOrderResponse;
import com.ecommerce.agent.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 订单上下文包提供者
 * 包含用户的近期订单信息。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderContextPackProvider implements ContextPackProvider {

    private final OrderService orderService;

    @Override
    public String getName() {
        return "order-context";
    }

    @Override
    public int getDefaultPriority() {
        return 5;
    }

    @Override
    public int getDefaultTokenBudget() {
        return 800;
    }

    @Override
    public ContextPack build(ContextPackRequest request) {
        Long userId = request.getUserId();
        if (userId == null) {
            return null;
        }

        try {
            PageResult<SalesOrderResponse> orders = orderService.getUserOrders(userId, null, 1, 5);
            if (orders == null || orders.getList() == null || orders.getList().isEmpty()) {
                return null;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("用户近期订单 (共 ").append(orders.getTotal()).append(" 笔):\n");
            for (SalesOrderResponse order : orders.getList()) {
                sb.append("- 订单号: ").append(order.getOrderNo());
                sb.append(" | 状态: ").append(order.getStatusDesc());
                sb.append(" | 金额: ¥").append(order.getPayableAmount());
                if (order.getItems() != null && !order.getItems().isEmpty()) {
                    sb.append(" | 商品: ");
                    for (int i = 0; i < Math.min(order.getItems().size(), 3); i++) {
                        if (i > 0) sb.append(", ");
                        sb.append(order.getItems().get(i).getProductName());
                    }
                    if (order.getItems().size() > 3) {
                        sb.append(" 等").append(order.getItems().size()).append("件");
                    }
                }
                sb.append("\n");
            }

            return ContextPack.builder()
                    .name(getName())
                    .priority(getDefaultPriority())
                    .tokenBudget(getDefaultTokenBudget())
                    .content(sb.toString())
                    .compressed(false)
                    .metadata(Map.of("userId", userId, "orderCount", orders.getList().size()))
                    .build();
        } catch (Exception e) {
            log.debug("Failed to load orders for userId={}: {}", userId, e.getMessage());
            return null;
        }
    }
}
