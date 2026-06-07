package com.ecommerce.agent.agent.tools;

import com.ecommerce.agent.dto.response.PaymentResponse;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.service.PaymentService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 支付工具 - 供Agent调用
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentTool {

    private final PaymentService paymentService;

    /**
     * 创建支付链接
     */
    @Tool("为订单创建支付链接，参数：orderId-订单ID")
    public String createPaymentLink(Long orderId) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录后再进行支付";
            }

            PaymentResponse payment = paymentService.createPaymentLink(userId, orderId);

            StringBuilder sb = new StringBuilder();
            sb.append("支付链接已生成！\n");
            sb.append("支付单号: ").append(payment.getPaymentNo()).append("\n");
            sb.append("支付金额: ¥").append(payment.getPaymentAmount()).append("\n");
            sb.append("支付链接: ").append(payment.getPaymentUrl()).append("\n");
            sb.append("过期时间: ").append(payment.getExpireAt()).append("\n");
            sb.append("\n请在15分钟内完成支付，过期后需要重新创建订单。");

            return sb.toString();
        } catch (Exception e) {
            log.error("Create payment link failed: orderId={}", orderId, e);
            return "创建支付链接失败: " + e.getMessage();
        }
    }

    /**
     * 查询支付状态
     */
    @Tool("查询支付状态，参数：paymentNo-支付单号")
    public String getPaymentStatus(String paymentNo) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }

            PaymentResponse payment = paymentService.getPaymentStatus(userId, paymentNo);

            return String.format("支付状态:\n" +
                    "支付单号: %s\n" +
                    "关联订单: %s\n" +
                    "支付金额: ¥%s\n" +
                    "状态: %s\n" +
                    "创建时间: %s",
                    payment.getPaymentNo(),
                    payment.getOrderNo(),
                    payment.getPaymentAmount(),
                    payment.getStatusDesc(),
                    payment.getCreatedAt());
        } catch (Exception e) {
            log.error("Get payment status failed: paymentNo={}", paymentNo, e);
            return "查询支付状态失败: " + e.getMessage();
        }
    }

    /**
     * 模拟支付成功（开发测试用）
     */
    @Tool("模拟支付成功（仅用于开发测试），参数：paymentNo-支付单号")
    public String mockPaySuccess(String paymentNo) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }

            PaymentResponse payment = paymentService.mockPaySuccess(userId, paymentNo);

            return String.format("模拟支付成功！\n" +
                    "支付单号: %s\n" +
                    "关联订单: %s\n" +
                    "支付金额: ¥%s\n" +
                    "状态: %s",
                    payment.getPaymentNo(),
                    payment.getOrderNo(),
                    payment.getPaymentAmount(),
                    payment.getStatusDesc());
        } catch (Exception e) {
            log.error("Mock pay success failed: paymentNo={}", paymentNo, e);
            return "模拟支付失败: " + e.getMessage();
        }
    }

    /**
     * 取消支付
     */
    @Tool("取消待支付的订单，参数：paymentNo-支付单号")
    public String cancelPayment(String paymentNo) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }

            paymentService.cancelPayment(userId, paymentNo);
            return "支付已取消成功";
        } catch (Exception e) {
            log.error("Cancel payment failed: paymentNo={}", paymentNo, e);
            return "取消支付失败: " + e.getMessage();
        }
    }
}
