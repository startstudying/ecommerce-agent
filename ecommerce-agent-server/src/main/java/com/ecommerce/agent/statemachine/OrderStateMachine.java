package com.ecommerce.agent.statemachine;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.enums.OrderStatus;
import java.util.Map;
import java.util.Set;

/**
 * 订单状态机 - 校验订单状态流转的合法性
 */
public class OrderStateMachine {

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
        OrderStatus.PENDING_PAYMENT, Set.of(OrderStatus.PAID_PENDING_SHIPMENT, OrderStatus.CANCELLED),
        OrderStatus.PAID_PENDING_SHIPMENT, Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED, OrderStatus.AFTER_SALE),
        OrderStatus.SHIPPED, Set.of(OrderStatus.COMPLETED, OrderStatus.AFTER_SALE),
        OrderStatus.AFTER_SALE, Set.of(OrderStatus.COMPLETED, OrderStatus.CANCELLED),
        OrderStatus.COMPLETED, Set.of(),
        OrderStatus.CANCELLED, Set.of()
    );

    /**
     * 校验订单状态流转是否合法，非法则抛出 BusinessException
     */
    public static void verifyTransition(OrderStatus from, OrderStatus to) {
        Set<OrderStatus> allowed = TRANSITIONS.get(from);
        if (allowed == null || !allowed.contains(to)) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR,
                String.format("非法订单状态流转: %s(%d) -> %s(%d)",
                    from.getDesc(), from.getCode(), to.getDesc(), to.getCode()));
        }
    }

    /**
     * 判断订单状态流转是否合法
     */
    public static boolean canTransition(OrderStatus from, OrderStatus to) {
        Set<OrderStatus> allowed = TRANSITIONS.get(from);
        return allowed != null && allowed.contains(to);
    }
}
