package com.ecommerce.agent.statemachine;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.enums.AfterSaleStatus;
import java.util.Map;
import java.util.Set;

/**
 * 售后状态机 - 校验售后状态流转的合法性
 */
public class AfterSaleStateMachine {

    private static final Map<AfterSaleStatus, Set<AfterSaleStatus>> TRANSITIONS = Map.of(
        AfterSaleStatus.PENDING_REVIEW, Set.of(AfterSaleStatus.PENDING_RETURN, AfterSaleStatus.CLOSED),
        AfterSaleStatus.PENDING_RETURN, Set.of(AfterSaleStatus.PENDING_RECEIVE, AfterSaleStatus.CLOSED),
        AfterSaleStatus.PENDING_RECEIVE, Set.of(AfterSaleStatus.PENDING_REFUND, AfterSaleStatus.CLOSED),
        AfterSaleStatus.PENDING_REFUND, Set.of(AfterSaleStatus.REFUND_SUCCESS, AfterSaleStatus.CLOSED),
        AfterSaleStatus.REFUND_SUCCESS, Set.of(),
        AfterSaleStatus.CLOSED, Set.of()
    );

    /**
     * 校验售后状态流转是否合法，非法则抛出 BusinessException
     */
    public static void verifyTransition(AfterSaleStatus from, AfterSaleStatus to) {
        Set<AfterSaleStatus> allowed = TRANSITIONS.get(from);
        if (allowed == null || !allowed.contains(to)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                String.format("非法售后状态流转: %s(%d) -> %s(%d)",
                    from.getDesc(), from.getCode(), to.getDesc(), to.getCode()));
        }
    }

    /**
     * 判断售后状态流转是否合法
     */
    public static boolean canTransition(AfterSaleStatus from, AfterSaleStatus to) {
        Set<AfterSaleStatus> allowed = TRANSITIONS.get(from);
        return allowed != null && allowed.contains(to);
    }
}
