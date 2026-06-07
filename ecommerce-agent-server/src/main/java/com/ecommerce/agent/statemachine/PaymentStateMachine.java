package com.ecommerce.agent.statemachine;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.enums.PaymentStatus;
import java.util.Map;
import java.util.Set;

/**
 * 支付状态机 - 校验支付状态流转的合法性
 */
public class PaymentStateMachine {

    private static final Map<PaymentStatus, Set<PaymentStatus>> TRANSITIONS = Map.of(
        PaymentStatus.UNPAID, Set.of(PaymentStatus.PAID, PaymentStatus.PAYMENT_FAILED, PaymentStatus.PAYMENT_TIMEOUT, PaymentStatus.CANCELLED),
        PaymentStatus.PAID, Set.of(PaymentStatus.PARTIAL_REFUND, PaymentStatus.FULL_REFUND),
        PaymentStatus.PARTIAL_REFUND, Set.of(PaymentStatus.FULL_REFUND),
        PaymentStatus.PAYMENT_FAILED, Set.of(PaymentStatus.UNPAID),
        PaymentStatus.PAYMENT_TIMEOUT, Set.of(PaymentStatus.UNPAID),
        PaymentStatus.FULL_REFUND, Set.of(),
        PaymentStatus.CANCELLED, Set.of()
    );

    /**
     * 校验支付状态流转是否合法，非法则抛出 BusinessException
     */
    public static void verifyTransition(PaymentStatus from, PaymentStatus to) {
        Set<PaymentStatus> allowed = TRANSITIONS.get(from);
        if (allowed == null || !allowed.contains(to)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                String.format("非法支付状态流转: %s(%d) -> %s(%d)",
                    from.getDesc(), from.getCode(), to.getDesc(), to.getCode()));
        }
    }

    /**
     * 判断支付状态流转是否合法
     */
    public static boolean canTransition(PaymentStatus from, PaymentStatus to) {
        Set<PaymentStatus> allowed = TRANSITIONS.get(from);
        return allowed != null && allowed.contains(to);
    }
}
