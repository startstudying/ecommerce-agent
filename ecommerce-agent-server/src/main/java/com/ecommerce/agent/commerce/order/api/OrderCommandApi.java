package com.ecommerce.agent.commerce.order.api;

import com.ecommerce.agent.dto.response.ConfirmOrderResponse;

/**
 * Order command API - cross-module contract for order write operations.
 */
public interface OrderCommandApi {
    ConfirmOrderResponse confirmOrderDraft(Long draftId);
    boolean cancelOrder(Long userId, Long orderId);
    boolean onPaymentSuccess(String orderNo, String paymentNo);
}
