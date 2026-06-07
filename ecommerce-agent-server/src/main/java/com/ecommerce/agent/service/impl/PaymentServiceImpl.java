package com.ecommerce.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.dto.response.PaymentResponse;
import com.ecommerce.agent.entity.Payment;
import com.ecommerce.agent.entity.SalesOrder;
import com.ecommerce.agent.enums.OrderStatus;
import com.ecommerce.agent.enums.PaymentStatus;
import com.ecommerce.agent.mapper.PaymentMapper;
import com.ecommerce.agent.mapper.SalesOrderMapper;
import com.ecommerce.agent.service.OrderService;
import com.ecommerce.agent.service.PaymentService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 支付服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentMapper paymentMapper;
    private final SalesOrderMapper orderMapper;
    private final OrderService orderService;
    private final StringRedisTemplate redisTemplate;

    @Override
    public PaymentResponse createPaymentLink(Long userId, Long orderId) {
        // 查询订单
        SalesOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        // 租户隔离校验
        verifyTenantAccess(order.getTenantId(), order.getShopId());
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作此订单");
        }
        if (OrderStatus.PENDING_PAYMENT.getCode() != order.getOrderStatus()
                || PaymentStatus.UNPAID.getCode() != order.getPaymentStatus()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "订单状态不允许支付");
        }

        // 查询支付记录
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<Payment>()
                .eq(Payment::getOrderId, orderId)
                .eq(Payment::getUserId, userId)
                .eq(Payment::getPaymentStatus, PaymentStatus.UNPAID.getCode());
        applyTenantFilter(wrapper);
        Payment payment = paymentMapper.selectOne(wrapper);

        if (payment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "支付记录不存在");
        }

        // 检查是否过期
        if (payment.getExpireAt().isBefore(LocalDateTime.now())) {
            // 支付已过期，需要重新创建
            paymentMapper.update(null,
                    new LambdaUpdateWrapper<Payment>()
                            .eq(Payment::getId, payment.getId())
                            .set(Payment::getPaymentStatus, PaymentStatus.PAYMENT_TIMEOUT.getCode())
                            .set(Payment::getUpdatedAt, LocalDateTime.now()));
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "支付链接已过期，请重新创建订单");
        }

        // 生成Mock支付链接
        String mockPayUrl = String.format("/api/payment/%s/mock-pay", payment.getPaymentNo());
        payment.setPaymentUrl(mockPayUrl);
        paymentMapper.updateById(payment);

        PaymentResponse response = new PaymentResponse();
        BeanUtils.copyProperties(payment, response);
        response.setPaymentId(payment.getId());
        response.setOrderNo(order.getOrderNo());
        response.setStatusDesc(PaymentStatus.UNPAID.getDesc());

        return response;
    }

    @Override
    public PaymentResponse getPaymentStatus(String paymentNo) {
        return getPaymentStatus(null, paymentNo);
    }

    @Override
    public PaymentResponse getPaymentStatus(Long userId, String paymentNo) {
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<Payment>()
                .eq(Payment::getPaymentNo, paymentNo);
        applyTenantFilter(wrapper);
        Payment payment = paymentMapper.selectOne(wrapper);
        if (payment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "支付记录不存在");
        }

        // 权限校验
        if (!payment.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权查询此支付记录");
        }

        SalesOrder order = orderMapper.selectById(payment.getOrderId());

        PaymentResponse response = new PaymentResponse();
        BeanUtils.copyProperties(payment, response);
        response.setPaymentId(payment.getId());
        if (order != null) {
            response.setOrderNo(order.getOrderNo());
        }
        response.setStatusDesc(PaymentStatus.getDescByCode(payment.getPaymentStatus()));

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handlePaymentCallback(String paymentNo, String thirdPartyNo, String status) {
        // P0: 幂等去重 — 防止支付网关重复回调导致重复扣库存
        String dedupKey = "payment:callback:" + paymentNo;
        Boolean firstCallback = redisTemplate.opsForValue().setIfAbsent(dedupKey, "1", 5, TimeUnit.MINUTES);
        if (Boolean.FALSE.equals(firstCallback)) {
            log.warn("Duplicate payment callback ignored: paymentNo={}", paymentNo);
            return true; // 已处理过，直接返回成功
        }

        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<Payment>()
                .eq(Payment::getPaymentNo, paymentNo);
        applyTenantFilter(wrapper);
        Payment payment = paymentMapper.selectOne(wrapper);
        if (payment == null) {
            log.error("Payment not found: {}", paymentNo);
            return false;
        }

        // TODO: 验签逻辑
        // 1. 验证第三方回调签名
        // 2. 验证金额是否匹配
        // 3. 验证订单号是否匹配

        if ("SUCCESS".equals(status)) {
            // 调用订单服务处理支付成功
            SalesOrder order = orderMapper.selectById(payment.getOrderId());
            if (order != null) {
                orderService.onPaymentSuccess(order.getOrderNo(), paymentNo);
            }
            return true;
        } else {
            // 支付失败
            paymentMapper.update(null,
                    new LambdaUpdateWrapper<Payment>()
                            .eq(Payment::getId, payment.getId())
                            .set(Payment::getPaymentStatus, PaymentStatus.PAYMENT_FAILED.getCode())
                            .set(Payment::getThirdPartyResponse, status)
                            .set(Payment::getUpdatedAt, LocalDateTime.now()));
            return false;
        }
    }

    @Override
    public void cancelPayment(String paymentNo) {
        cancelPayment(null, paymentNo);
    }

    @Override
    public void cancelPayment(Long userId, String paymentNo) {
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<Payment>()
                .eq(Payment::getPaymentNo, paymentNo);
        applyTenantFilter(wrapper);
        Payment payment = paymentMapper.selectOne(wrapper);
        if (payment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "支付记录不存在");
        }

        // 权限校验
        if (!payment.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作此支付记录");
        }

        if (PaymentStatus.UNPAID.getCode() == payment.getPaymentStatus()) {
            paymentMapper.update(null,
                    new LambdaUpdateWrapper<Payment>()
                            .eq(Payment::getId, payment.getId())
                            .set(Payment::getPaymentStatus, PaymentStatus.CANCELLED.getCode())
                            .set(Payment::getUpdatedAt, LocalDateTime.now()));
            log.info("Payment cancelled: {}", paymentNo);
        }
    }

    @Override
    public void handlePaymentTimeout(String paymentNo) {
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<Payment>()
                .eq(Payment::getPaymentNo, paymentNo);
        applyTenantFilter(wrapper);
        Payment payment = paymentMapper.selectOne(wrapper);
        if (payment != null && PaymentStatus.UNPAID.getCode() == payment.getPaymentStatus()) {
            if (payment.getExpireAt().isBefore(LocalDateTime.now())) {
                paymentMapper.update(null,
                        new LambdaUpdateWrapper<Payment>()
                                .eq(Payment::getId, payment.getId())
                                .set(Payment::getPaymentStatus, PaymentStatus.PAYMENT_TIMEOUT.getCode())
                                .set(Payment::getUpdatedAt, LocalDateTime.now()));
                log.info("Payment timeout: {}", paymentNo);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentResponse mockPaySuccess(String paymentNo) {
        return mockPaySuccess(null, paymentNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentResponse mockPaySuccess(Long userId, String paymentNo) {
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<Payment>()
                .eq(Payment::getPaymentNo, paymentNo);
        applyTenantFilter(wrapper);
        Payment payment = paymentMapper.selectOne(wrapper);
        if (payment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "支付记录不存在");
        }

        // 权限校验
        if (!payment.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作此支付记录");
        }

        if (PaymentStatus.UNPAID.getCode() != payment.getPaymentStatus()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "支付状态不允许操作");
        }
        if (payment.getExpireAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "支付链接已过期");
        }

        // 模拟支付成功
        SalesOrder order = orderMapper.selectById(payment.getOrderId());
        if (order != null) {
            orderService.onPaymentSuccess(order.getOrderNo(), paymentNo);
        }

        // 重新查询支付记录以获取更新后的状态
        Payment updatedPayment = paymentMapper.selectById(payment.getId());

        PaymentResponse response = new PaymentResponse();
        BeanUtils.copyProperties(updatedPayment, response);
        response.setPaymentId(updatedPayment.getId());
        response.setOrderNo(order != null ? order.getOrderNo() : "");
        response.setStatusDesc(PaymentStatus.PAID.getDesc());

        log.info("Mock pay success: paymentNo={}", paymentNo);
        return response;
    }

    /**
     * 应用租户过滤条件到查询wrapper
     */
    private void applyTenantFilter(LambdaQueryWrapper<Payment> wrapper) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId != null) {
            wrapper.eq(Payment::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(Payment::getShopId, shopId);
        }
    }

    /**
     * 验证租户访问权限
     */
    private void verifyTenantAccess(Long entityTenantId, Long entityShopId) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null) {
            return; // 过渡期间兼容
        }
        if (entityTenantId != null && !tenantId.equals(entityTenantId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该租户数据");
        }
        if (shopId != null && entityShopId != null && !shopId.equals(entityShopId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该店铺数据");
        }
    }
}
