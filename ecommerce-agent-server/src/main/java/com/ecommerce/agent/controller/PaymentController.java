package com.ecommerce.agent.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.dto.response.PaymentResponse;
import com.ecommerce.agent.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 支付控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * 创建支付链接
     */
    @PostMapping("/create/{orderId}")
    public Result<PaymentResponse> createPaymentLink(@PathVariable Long orderId) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} create payment link for order {}", userId, orderId);
        PaymentResponse response = paymentService.createPaymentLink(userId, orderId);
        return Result.ok(response);
    }

    /**
     * 查询支付状态
     */
    @GetMapping("/status/{paymentNo}")
    public Result<PaymentResponse> getPaymentStatus(@PathVariable String paymentNo) {
        Long userId = StpUtil.getLoginIdAsLong();
        PaymentResponse response = paymentService.getPaymentStatus(userId, paymentNo);
        return Result.ok(response);
    }

    /**
     * 模拟支付成功（开发测试用）
     */
    @PostMapping("/{paymentNo}/mock-pay")
    public Result<PaymentResponse> mockPaySuccess(@PathVariable String paymentNo) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} mock pay for {}", userId, paymentNo);
        PaymentResponse response = paymentService.mockPaySuccess(userId, paymentNo);
        return Result.ok(response);
    }

    /**
     * 取消支付
     */
    @PostMapping("/{paymentNo}/cancel")
    public Result<Void> cancelPayment(@PathVariable String paymentNo) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} cancel payment {}", userId, paymentNo);
        paymentService.cancelPayment(userId, paymentNo);
        return Result.ok();
    }

    /**
     * 支付回调（第三方支付回调入口）
     */
    @PostMapping("/callback/{paymentNo}")
    public Result<Boolean> handlePaymentCallback(
            @PathVariable String paymentNo,
            @RequestParam String thirdPartyNo,
            @RequestParam String status) {
        log.info("Payment callback: {}, thirdPartyNo: {}, status: {}", paymentNo, thirdPartyNo, status);
        boolean result = paymentService.handlePaymentCallback(paymentNo, thirdPartyNo, status);
        return Result.ok(result);
    }
}
