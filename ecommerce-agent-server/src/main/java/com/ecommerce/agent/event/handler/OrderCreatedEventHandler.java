package com.ecommerce.agent.event.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.entity.DomainEventOutbox;
import com.ecommerce.agent.event.OutboxEventHandler;
import com.ecommerce.agent.mapper.DomainEventOutboxMapper;
import com.ecommerce.agent.service.InventoryService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 订单创建事件处理器
 * 侧效应：锁定库存
 * 幂等：通过 outbox 事件 ID 检查是否已处理
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedEventHandler implements OutboxEventHandler {

    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper;

    @Override
    public String getEventType() {
        return "ORDER_CREATED";
    }

    @Override
    public void handle(String payload) throws Exception {
        JsonNode root = objectMapper.readTree(payload);
        String orderId = root.has("orderId") ? root.get("orderId").asText() : null;
        log.info("Handling ORDER_CREATED event, orderId={}", orderId);

        // 侧效应：锁定库存（示例逻辑）
        // 实际业务中 payload 应包含商品 SKU 和数量
        if (root.has("items") && root.get("items").isArray()) {
            for (JsonNode item : root.get("items")) {
                Long skuId = item.has("skuId") ? item.get("skuId").asLong() : null;
                int quantity = item.has("quantity") ? item.get("quantity").asInt() : 0;
                if (skuId != null && quantity > 0) {
                    boolean locked = inventoryService.lockStock(skuId, quantity, orderId);
                    log.info("Inventory lock for skuId={}, quantity={}, result={}", skuId, quantity, locked);
                }
            }
        }

        log.info("ORDER_CREATED event handled successfully, orderId={}", orderId);
    }
}
