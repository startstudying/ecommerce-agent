package com.ecommerce.agent.statemachine;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.enums.PaymentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class PaymentStateMachineTest {

    @Test
    @DisplayName("UNPAID can transition to PAID")
    void unpaid_to_paid() {
        assertThat(PaymentStateMachine.canTransition(
            PaymentStatus.UNPAID, PaymentStatus.PAID)).isTrue();
    }

    @Test
    @DisplayName("UNPAID can transition to PAYMENT_FAILED")
    void unpaid_to_paymentFailed() {
        assertThat(PaymentStateMachine.canTransition(
            PaymentStatus.UNPAID, PaymentStatus.PAYMENT_FAILED)).isTrue();
    }

    @Test
    @DisplayName("UNPAID can transition to PAYMENT_TIMEOUT")
    void unpaid_to_paymentTimeout() {
        assertThat(PaymentStateMachine.canTransition(
            PaymentStatus.UNPAID, PaymentStatus.PAYMENT_TIMEOUT)).isTrue();
    }

    @Test
    @DisplayName("UNPAID can transition to CANCELLED")
    void unpaid_to_cancelled() {
        assertThat(PaymentStateMachine.canTransition(
            PaymentStatus.UNPAID, PaymentStatus.CANCELLED)).isTrue();
    }

    @Test
    @DisplayName("PAID can transition to PARTIAL_REFUND")
    void paid_to_partialRefund() {
        assertThat(PaymentStateMachine.canTransition(
            PaymentStatus.PAID, PaymentStatus.PARTIAL_REFUND)).isTrue();
    }

    @Test
    @DisplayName("PAID can transition to FULL_REFUND")
    void paid_to_fullRefund() {
        assertThat(PaymentStateMachine.canTransition(
            PaymentStatus.PAID, PaymentStatus.FULL_REFUND)).isTrue();
    }

    @Test
    @DisplayName("PARTIAL_REFUND can transition to FULL_REFUND")
    void partialRefund_to_fullRefund() {
        assertThat(PaymentStateMachine.canTransition(
            PaymentStatus.PARTIAL_REFUND, PaymentStatus.FULL_REFUND)).isTrue();
    }

    @Test
    @DisplayName("PAYMENT_FAILED can retry to UNPAID")
    void paymentFailed_to_unpaid() {
        assertThat(PaymentStateMachine.canTransition(
            PaymentStatus.PAYMENT_FAILED, PaymentStatus.UNPAID)).isTrue();
    }

    @Test
    @DisplayName("PAYMENT_TIMEOUT can retry to UNPAID")
    void paymentTimeout_to_unpaid() {
        assertThat(PaymentStateMachine.canTransition(
            PaymentStatus.PAYMENT_TIMEOUT, PaymentStatus.UNPAID)).isTrue();
    }

    @Test
    @DisplayName("FULL_REFUND cannot transition to any state")
    void fullRefund_is_terminal() {
        for (PaymentStatus target : PaymentStatus.values()) {
            assertThat(PaymentStateMachine.canTransition(
                PaymentStatus.FULL_REFUND, target)).isFalse();
        }
    }

    @Test
    @DisplayName("CANCELLED cannot transition to any state")
    void cancelled_is_terminal() {
        for (PaymentStatus target : PaymentStatus.values()) {
            assertThat(PaymentStateMachine.canTransition(
                PaymentStatus.CANCELLED, target)).isFalse();
        }
    }

    @Test
    @DisplayName("Illegal transition throws BusinessException")
    void illegalTransition_throws() {
        assertThatThrownBy(() ->
            PaymentStateMachine.verifyTransition(PaymentStatus.FULL_REFUND, PaymentStatus.UNPAID))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("非法");
    }

    @Test
    @DisplayName("PAID cannot transition to UNPAID")
    void paid_cannotGoToUnpaid() {
        assertThat(PaymentStateMachine.canTransition(
            PaymentStatus.PAID, PaymentStatus.UNPAID)).isFalse();
    }

    @Test
    @DisplayName("UNPAID cannot transition to PARTIAL_REFUND")
    void unpaid_cannotGoToPartialRefund() {
        assertThat(PaymentStateMachine.canTransition(
            PaymentStatus.UNPAID, PaymentStatus.PARTIAL_REFUND)).isFalse();
    }

    @Test
    @DisplayName("verifyTransition does not throw for valid transition")
    void verifyTransition_valid_noException() {
        assertThatCode(() ->
            PaymentStateMachine.verifyTransition(PaymentStatus.UNPAID, PaymentStatus.PAID))
            .doesNotThrowAnyException();
    }
}
