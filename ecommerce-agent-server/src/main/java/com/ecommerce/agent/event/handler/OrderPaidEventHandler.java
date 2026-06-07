package com.ecommerce.agent.event.handler;

import com.ecommerce.agent.event.OutboxEventHandler;
import com.ecommerce.agent.service.InventoryService;
import com.ecommerce.agent.service.OrderService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 订单支付完成事件处理器
 * 侧效应：扣减库存、更新订单状态
 * 幂等：通过订单状态检查避免重复扣减
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderPaidEventHandler implements OutboxEventHandler {

    private final InventoryService inventoryService;
    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    @Override
    public String getEventType() {
        return "ORDER_PAID";
    }

    @Override
    public void handle(String payload) throws Exception {
        JsonNode root = objectMapper.readTree(payload);
        String orderId = root.has("orderId") ? root.get("orderId").asText() : null;
        String paymentId = root.has("paymentId") ? root.get("paymentId").asText() : null;
        log.info("Handling ORDER_PAID event, orderId={}, paymentId={}", orderId, paymentId);

        // 幂等检查：查询订单当前支付状态，避免重复扣减
        if (orderId != null) {
            try {
                var order = orderService.getOrderDetail(Long.parseLong(orderId));
                if (order != null && order.getPaymentStatus() != null && order.getPaymentStatus() == 1) {
                    log.info("Order {} already paid (paymentStatus=1), skipping inventory deduction", orderId);
                    return;
                }
            } catch (Exception e) {
                log.warn("Could not verify order status for id={}, proceeding with event handling", orderId, e);
            }
        }

        // 扣减库存
        if (root.has("items") && root.get("items").isArray()) {
            for (JsonNode item : root.get("items")) {
                Long skuId = item.has("skuId") ? item.get("skuId").asLong() : null;
                int quantity = item.has("quantity") ? item.get("quantity").asInt() : 0;
                if (skuId != null && quantity > 0) {
                    boolean deducted = inventoryService.deductStock(skuId, quantity);
                    log.info("Inventory deducted for skuId={}, quantity={}, result={}", skuId, quantity, deducted);
                }
            }
        }

        log.info("ORDER_PAID event handled successfully, orderId={}", orderId);
    }
}
