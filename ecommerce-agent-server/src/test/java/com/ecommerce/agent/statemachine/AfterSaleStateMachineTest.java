package com.ecommerce.agent.statemachine;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.enums.AfterSaleStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class AfterSaleStateMachineTest {

    @Test
    @DisplayName("PENDING_REVIEW can transition to PENDING_RETURN")
    void pendingReview_to_pendingReturn() {
        assertThat(AfterSaleStateMachine.canTransition(
            AfterSaleStatus.PENDING_REVIEW, AfterSaleStatus.PENDING_RETURN)).isTrue();
    }

    @Test
    @DisplayName("PENDING_REVIEW can transition to CLOSED")
    void pendingReview_to_closed() {
        assertThat(AfterSaleStateMachine.canTransition(
            AfterSaleStatus.PENDING_REVIEW, AfterSaleStatus.CLOSED)).isTrue();
    }

    @Test
    @DisplayName("PENDING_RETURN can transition to PENDING_RECEIVE")
    void pendingReturn_to_pendingReceive() {
        assertThat(AfterSaleStateMachine.canTransition(
            AfterSaleStatus.PENDING_RETURN, AfterSaleStatus.PENDING_RECEIVE)).isTrue();
    }

    @Test
    @DisplayName("PENDING_RETURN can transition to CLOSED")
    void pendingReturn_to_closed() {
        assertThat(AfterSaleStateMachine.canTransition(
            AfterSaleStatus.PENDING_RETURN, AfterSaleStatus.CLOSED)).isTrue();
    }

    @Test
    @DisplayName("PENDING_RECEIVE can transition to PENDING_REFUND")
    void pendingReceive_to_pendingRefund() {
        assertThat(AfterSaleStateMachine.canTransition(
            AfterSaleStatus.PENDING_RECEIVE, AfterSaleStatus.PENDING_REFUND)).isTrue();
    }

    @Test
    @DisplayName("PENDING_RECEIVE can transition to CLOSED")
    void pendingReceive_to_closed() {
        assertThat(AfterSaleStateMachine.canTransition(
            AfterSaleStatus.PENDING_RECEIVE, AfterSaleStatus.CLOSED)).isTrue();
    }

    @Test
    @DisplayName("PENDING_REFUND can transition to REFUND_SUCCESS")
    void pendingRefund_to_refundSuccess() {
        assertThat(AfterSaleStateMachine.canTransition(
            AfterSaleStatus.PENDING_REFUND, AfterSaleStatus.REFUND_SUCCESS)).isTrue();
    }

    @Test
    @DisplayName("PENDING_REFUND can transition to CLOSED")
    void pendingRefund_to_closed() {
        assertThat(AfterSaleStateMachine.canTransition(
            AfterSaleStatus.PENDING_REFUND, AfterSaleStatus.CLOSED)).isTrue();
    }

    @Test
    @DisplayName("REFUND_SUCCESS cannot transition to any state")
    void refundSuccess_is_terminal() {
        for (AfterSaleStatus target : AfterSaleStatus.values()) {
            assertThat(AfterSaleStateMachine.canTransition(
                AfterSaleStatus.REFUND_SUCCESS, target)).isFalse();
        }
    }

    @Test
    @DisplayName("CLOSED cannot transition to any state")
    void closed_is_terminal() {
        for (AfterSaleStatus target : AfterSaleStatus.values()) {
            assertThat(AfterSaleStateMachine.canTransition(
                AfterSaleStatus.CLOSED, target)).isFalse();
        }
    }

    @Test
    @DisplayName("Illegal transition throws BusinessException")
    void illegalTransition_throws() {
        assertThatThrownBy(() ->
            AfterSaleStateMachine.verifyTransition(AfterSaleStatus.REFUND_SUCCESS, AfterSaleStatus.PENDING_REVIEW))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("非法");
    }

    @Test
    @DisplayName("PENDING_REVIEW cannot transition directly to REFUND_SUCCESS")
    void pendingReview_cannotSkipToRefundSuccess() {
        assertThat(AfterSaleStateMachine.canTransition(
            AfterSaleStatus.PENDING_REVIEW, AfterSaleStatus.REFUND_SUCCESS)).isFalse();
    }

    @Test
    @DisplayName("PENDING_RETURN cannot transition to PENDING_REFUND (must go through PENDING_RECEIVE)")
    void pendingReturn_cannotSkipToPendingRefund() {
        assertThat(AfterSaleStateMachine.canTransition(
            AfterSaleStatus.PENDING_RETURN, AfterSaleStatus.PENDING_REFUND)).isFalse();
    }

    @Test
    @DisplayName("verifyTransition does not throw for valid transition")
    void verifyTransition_valid_noException() {
        assertThatCode(() ->
            AfterSaleStateMachine.verifyTransition(AfterSaleStatus.PENDING_REVIEW, AfterSaleStatus.PENDING_RETURN))
            .doesNotThrowAnyException();
    }
}
