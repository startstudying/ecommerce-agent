package com.ecommerce.agent.service;

import com.ecommerce.agent.commerce.payment.api.PaymentApi;
import com.ecommerce.agent.dto.response.PaymentResponse;

/**
 * 支付服务接口
 */
public interface PaymentService extends PaymentApi {

    /**
     * 查询支付状态（用户维度）
     */
    PaymentResponse getPaymentStatus(Long userId, String paymentNo);

    /**
     * 取消支付（用户维度）
     */
    void cancelPayment(Long userId, String paymentNo);

    /**
     * 模拟支付成功（用户维度，开发测试用）
     */
    PaymentResponse mockPaySuccess(Long userId, String paymentNo);
}
