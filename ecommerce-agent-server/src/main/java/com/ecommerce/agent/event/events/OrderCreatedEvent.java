package com.ecommerce.agent.event.events;

import com.ecommerce.agent.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 订单创建事件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderCreatedEvent extends DomainEvent {

    private String orderId;
    private String customerName;
    private BigDecimal totalAmount;
    private Integer itemCount;

    public OrderCreatedEvent(String orderId, Long tenantId, Long shopId) {
        this.setEventType("ORDER_CREATED");
        this.setAggregateType("Order");
        this.setAggregateId(orderId);
        this.setTenantId(tenantId);
        this.setShopId(shopId);
        this.orderId = orderId;
    }

    @Override
    public Object getPayload() {
        return this;
    }
}
