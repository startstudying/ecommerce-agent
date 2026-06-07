package com.ecommerce.agent.event.events;

import com.ecommerce.agent.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 订单支付完成事件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderPaidEvent extends DomainEvent {

    private String orderId;
    private String paymentId;
    private BigDecimal paidAmount;

    public OrderPaidEvent(String orderId, String paymentId, Long tenantId, Long shopId) {
        this.setEventType("ORDER_PAID");
        this.setAggregateType("Order");
        this.setAggregateId(orderId);
        this.setTenantId(tenantId);
        this.setShopId(shopId);
        this.orderId = orderId;
        this.paymentId = paymentId;
    }

    @Override
    public Object getPayload() {
        return this;
    }
}
