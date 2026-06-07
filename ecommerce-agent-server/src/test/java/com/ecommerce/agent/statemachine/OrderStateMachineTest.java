package com.ecommerce.agent.statemachine;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.enums.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class OrderStateMachineTest {

    @Test
    @DisplayName("PENDING_PAYMENT can transition to PAID_PENDING_SHIPMENT")
    void pendingPayment_to_paid() {
        assertThat(OrderStateMachine.canTransition(
            OrderStatus.PENDING_PAYMENT, OrderStatus.PAID_PENDING_SHIPMENT)).isTrue();
    }

    @Test
    @DisplayName("PENDING_PAYMENT can transition to CANCELLED")
    void pendingPayment_to_cancelled() {
        assertThat(OrderStateMachine.canTransition(
            OrderStatus.PENDING_PAYMENT, OrderStatus.CANCELLED)).isTrue();
    }

    @Test
    @DisplayName("COMPLETED cannot transition to any state")
    void completed_is_terminal() {
        for (OrderStatus target : OrderStatus.values()) {
            assertThat(OrderStateMachine.canTransition(
                OrderStatus.COMPLETED, target)).isFalse();
        }
    }

    @Test
    @DisplayName("CANCELLED cannot transition to any state")
    void cancelled_is_terminal() {
        for (OrderStatus target : OrderStatus.values()) {
            assertThat(OrderStateMachine.canTransition(
                OrderStatus.CANCELLED, target)).isFalse();
        }
    }

    @Test
    @DisplayName("Illegal transition throws BusinessException")
    void illegalTransition_throws() {
        assertThatThrownBy(() ->
            OrderStateMachine.verifyTransition(OrderStatus.COMPLETED, OrderStatus.PENDING_PAYMENT))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("非法");
    }

    @Test
    @DisplayName("SHIPPED can transition to COMPLETED")
    void shipped_to_completed() {
        assertThat(OrderStateMachine.canTransition(
            OrderStatus.SHIPPED, OrderStatus.COMPLETED)).isTrue();
    }

    @Test
    @DisplayName("PAID can transition to SHIPPED")
    void paid_to_shipped() {
        assertThat(OrderStateMachine.canTransition(
            OrderStatus.PAID_PENDING_SHIPMENT, OrderStatus.SHIPPED)).isTrue();
    }

    @Test
    @DisplayName("PAID can transition to CANCELLED")
    void paid_to_cancelled() {
        assertThat(OrderStateMachine.canTransition(
            OrderStatus.PAID_PENDING_SHIPMENT, OrderStatus.CANCELLED)).isTrue();
    }

    @Test
    @DisplayName("SHIPPED can transition to AFTER_SALE")
    void shipped_to_afterSale() {
        assertThat(OrderStateMachine.canTransition(
            OrderStatus.SHIPPED, OrderStatus.AFTER_SALE)).isTrue();
    }

    @Test
    @DisplayName("AFTER_SALE can transition to COMPLETED")
    void afterSale_to_completed() {
        assertThat(OrderStateMachine.canTransition(
            OrderStatus.AFTER_SALE, OrderStatus.COMPLETED)).isTrue();
    }

    @Test
    @DisplayName("AFTER_SALE can transition to CANCELLED")
    void afterSale_to_cancelled() {
        assertThat(OrderStateMachine.canTransition(
            OrderStatus.AFTER_SALE, OrderStatus.CANCELLED)).isTrue();
    }

    @Test
    @DisplayName("PENDING_PAYMENT cannot transition to COMPLETED")
    void pendingPayment_cannotComplete() {
        assertThat(OrderStateMachine.canTransition(
            OrderStatus.PENDING_PAYMENT, OrderStatus.COMPLETED)).isFalse();
    }

    @Test
    @DisplayName("SHIPPED cannot transition to PENDING_PAYMENT")
    void shipped_cannotGoToPendingPayment() {
        assertThat(OrderStateMachine.canTransition(
            OrderStatus.SHIPPED, OrderStatus.PENDING_PAYMENT)).isFalse();
    }

    @Test
    @DisplayName("verifyTransition does not throw for valid transition")
    void verifyTransition_valid_noException() {
        assertThatCode(() ->
            OrderStateMachine.verifyTransition(OrderStatus.PENDING_PAYMENT, OrderStatus.PAID_PENDING_SHIPMENT))
            .doesNotThrowAnyException();
    }
}
