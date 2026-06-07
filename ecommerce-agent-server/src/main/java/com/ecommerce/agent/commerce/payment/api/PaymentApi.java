package com.ecommerce.agent.commerce.payment.api;

import com.ecommerce.agent.dto.response.PaymentResponse;

/**
 * Payment API - cross-module contract for payment operations.
 */
public interface PaymentApi {
    PaymentResponse createPaymentLink(Long userId, Long orderId);
    PaymentResponse getPaymentStatus(String paymentNo);
    boolean handlePaymentCallback(String paymentNo, String thirdPartyNo, String status);
    void cancelPayment(String paymentNo);
    void handlePaymentTimeout(String paymentNo);
    PaymentResponse mockPaySuccess(String paymentNo);
}
