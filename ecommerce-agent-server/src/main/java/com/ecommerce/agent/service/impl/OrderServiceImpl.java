package com.ecommerce.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.common.RedisKeyConstants;
import com.ecommerce.agent.dto.response.ConfirmOrderResponse;
import com.ecommerce.agent.dto.response.SalesOrderResponse;
import com.ecommerce.agent.entity.*;
import com.ecommerce.agent.mapper.*;
import com.ecommerce.agent.service.InventoryService;
import com.ecommerce.agent.security.SensitiveMaskUtil;
import com.ecommerce.agent.enums.OrderStatus;
import com.ecommerce.agent.enums.PaymentStatus;
import com.ecommerce.agent.enums.LogisticsStatus;
import com.ecommerce.agent.statemachine.OrderStateMachine;
import com.ecommerce.agent.statemachine.PaymentStateMachine;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements com.ecommerce.agent.service.OrderService {

    private final SalesOrderMapper orderMapper;
    private final SalesOrderItemMapper orderItemMapper;
    private final OrderDraftMapper orderDraftMapper;
    private final OrderDraftItemMapper orderDraftItemMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final InventoryMapper inventoryMapper;
    private final UserAddressMapper userAddressMapper;
    private final PaymentMapper paymentMapper;
    private final InventoryService inventoryService;
    private final StringRedisTemplate redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConfirmOrderResponse confirmOrderDraft(Long draftId) {
        return confirmOrderDraft(null, draftId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConfirmOrderResponse confirmOrderDraft(Long userId, Long draftId) {
        String lockKey = RedisKeyConstants.format(RedisKeyConstants.ORDER_SUBMIT_LOCK, userId != null ? userId : 0, draftId);
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 30, TimeUnit.SECONDS);
        if (!Boolean.TRUE.equals(locked)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "订单正在处理中，请勿重复提交");
        }

        try {
            OrderDraft draft = orderDraftMapper.selectById(draftId);
            if (draft == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "订单草稿不存在");
            }
            // 租户隔离校验
            verifyTenantAccess(draft.getTenantId(), draft.getShopId());
            if (userId != null && !userId.equals(draft.getUserId())) {
                throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作此订单草稿");
            }
            if (!"PENDING_CONFIRM".equals(draft.getStatus())) {
                throw new BusinessException(ErrorCode.BUSINESS_ERROR, "订单草稿状态不允许确认");
            }
            if (draft.getExpireAt().isBefore(LocalDateTime.now())) {
                throw new BusinessException(ErrorCode.BUSINESS_ERROR, "订单草稿已过期，请重新创建");
            }

            List<OrderDraftItem> draftItems = orderDraftItemMapper.selectList(
                    new LambdaQueryWrapper<OrderDraftItem>().eq(OrderDraftItem::getDraftId, draftId));

            for (OrderDraftItem draftItem : draftItems) {
                Product product = productMapper.selectById(draftItem.getProductId());
                if (product == null || product.getStatus() != 1) {
                    throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                            String.format("商品【%s】已下架，无法创建订单", draftItem.getProductName()));
                }
                ProductSku sku = productSkuMapper.selectById(draftItem.getSkuId());
                if (sku == null || sku.getStatus() != 1) {
                    throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                            String.format("商品【%s】规格已失效，无法创建订单", draftItem.getProductName()));
                }
                Inventory inventory = inventoryMapper.selectOne(
                        new LambdaQueryWrapper<Inventory>().eq(Inventory::getSkuId, sku.getId()));
                if (inventory == null || inventory.getStockQuantity() - inventory.getLockedQuantity() < draftItem.getQuantity()) {
                    throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH,
                            String.format("商品【%s】库存不足，请重新选择", draftItem.getProductName()));
                }
                if (sku.getPrice().compareTo(draftItem.getUnitPrice()) != 0) {
                    throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                            String.format("商品【%s】价格已变动，请重新创建订单", draftItem.getProductName()));
                }
            }

            UserAddress address = userAddressMapper.selectById(draft.getAddressId());
            if (address == null) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "收货地址不存在");
            }

            Long tenantId = TenantContextHolder.getTenantId();
            Long shopId = TenantContextHolder.getShopId();

            SalesOrder order = new SalesOrder();
            order.setOrderNo("O" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
            order.setTenantId(tenantId);
            order.setShopId(shopId);
            order.setUserId(userId);
            order.setAddressId(address.getId());
            order.setReceiverName(address.getReceiverName());
            order.setReceiverPhone(address.getReceiverPhone());
            order.setProvince(address.getProvince());
            order.setCity(address.getCity());
            order.setDistrict(address.getDistrict());
            order.setDetailAddress(address.getDetailAddress());
            order.setOrderStatus(OrderStatus.PENDING_PAYMENT.getCode());
            order.setPaymentStatus(PaymentStatus.UNPAID.getCode());
            order.setLogisticsStatus(LogisticsStatus.NOT_SHIPPED.getCode());
            order.setSource("AGENT");
            order.setTotalAmount(draft.getTotalAmount());
            order.setDiscountAmount(draft.getDiscountAmount());
            order.setShippingFee(draft.getShippingFee());
            order.setPayableAmount(draft.getPayableAmount());
            order.setPaidAmount(BigDecimal.ZERO);
            order.setCouponId(draft.getCouponId());
            order.setCouponDiscount(draft.getCouponDiscount());
            order.setRemark(draft.getRemark());
            order.setCreatedAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());

            orderMapper.insert(order);

            for (OrderDraftItem draftItem : draftItems) {
                SalesOrderItem orderItem = new SalesOrderItem();
                orderItem.setTenantId(tenantId);
                orderItem.setShopId(shopId);
                orderItem.setOrderId(order.getId());
                orderItem.setOrderNo(order.getOrderNo());
                orderItem.setUserId(userId);
                orderItem.setProductId(draftItem.getProductId());
                orderItem.setSkuId(draftItem.getSkuId());
                orderItem.setProductName(draftItem.getProductName());
                orderItem.setSkuName(draftItem.getSkuName());
                orderItem.setProductImage(draftItem.getProductImage());
                orderItem.setQuantity(draftItem.getQuantity());
                orderItem.setUnitPrice(draftItem.getUnitPrice());
                orderItem.setTotalPrice(draftItem.getTotalPrice());
                orderItem.setAfterSaleStatus(0);
                orderItem.setCreatedAt(LocalDateTime.now());
                orderItem.setUpdatedAt(LocalDateTime.now());
                orderItemMapper.insert(orderItem);

                boolean lockedStock = inventoryService.lockStock(draftItem.getSkuId(), draftItem.getQuantity(), order.getOrderNo());
                if (!lockedStock) {
                    throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH,
                            String.format("商品【%s】库存锁定失败，请重试", draftItem.getProductName()));
                }
            }

            Payment payment = new Payment();
            payment.setTenantId(tenantId);
            payment.setShopId(shopId);
            payment.setPaymentNo("P" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
            payment.setOrderId(order.getId());
            payment.setUserId(userId);
            payment.setPaymentAmount(order.getPayableAmount());
            payment.setPaymentStatus(PaymentStatus.UNPAID.getCode());
            payment.setCreatedAt(LocalDateTime.now());
            payment.setUpdatedAt(LocalDateTime.now());
            payment.setExpireAt(LocalDateTime.now().plusMinutes(30));
            // 生成支付链接并保存
            String paymentUrl = "/api/payment/" + payment.getPaymentNo() + "/mock-pay";
            payment.setPaymentUrl(paymentUrl);
            paymentMapper.insert(payment);

            orderDraftMapper.update(null,
                    new LambdaUpdateWrapper<OrderDraft>()
                            .eq(OrderDraft::getId, draftId)
                            .set(OrderDraft::getStatus, "CONFIRMED")
                            .set(OrderDraft::getUpdatedAt, LocalDateTime.now()));

            log.info("Order confirmed: {}, from draft: {}, userId: {}", order.getOrderNo(), draft.getDraftNo(), userId);

            // Build ConfirmOrderResponse with order and payment info
            ConfirmOrderResponse response = new ConfirmOrderResponse();
            response.setOrderId(order.getId());
            response.setOrderNo(order.getOrderNo());
            response.setPaymentNo(payment.getPaymentNo());
            response.setPaymentUrl(paymentUrl);
            response.setPayableAmount(order.getPayableAmount());
            response.setOrderStatus(order.getOrderStatus());
            response.setPaymentStatus(order.getPaymentStatus());
            response.setStatusDesc(OrderStatus.getDescByCode(order.getOrderStatus()));

            return response;

        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    public SalesOrderResponse getOrderDetail(Long orderId) {
        return getOrderDetail(null, orderId);
    }

    @Override
    public SalesOrderResponse getOrderDetail(Long userId, Long orderId) {
        SalesOrder order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        // 租户隔离校验
        verifyTenantAccess(order.getTenantId(), order.getShopId());
        // 权限校验：只能查看自己的订单
        if (userId != null && !userId.equals(order.getUserId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权查看此订单");
        }
        return convertToResponse(order);
    }

    @Override
    public SalesOrderResponse getOrderByNo(String orderNo) {
        return getOrderByNo(null, orderNo);
    }

    @Override
    public SalesOrderResponse getOrderByNo(Long userId, String orderNo) {
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<SalesOrder>()
                .eq(SalesOrder::getOrderNo, orderNo);
        applyTenantFilter(wrapper);
        SalesOrder order = orderMapper.selectOne(wrapper);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        // 权限校验：只能查看自己的订单
        if (userId != null && !userId.equals(order.getUserId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权查看此订单");
        }
        return convertToResponse(order);
    }

    @Override
    public PageResult<SalesOrderResponse> getUserOrders(Long userId, String status, int page, int size) {
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<SalesOrder>();
        wrapper.eq(SalesOrder::getUserId, userId);
        wrapper.eq(SalesOrder::getDeleted, 0);
        wrapper.orderByDesc(SalesOrder::getCreatedAt);
        applyTenantFilter(wrapper);
        if (status != null && !status.isEmpty()) {
            try {
                wrapper.eq(SalesOrder::getOrderStatus, Integer.parseInt(status));
            } catch (NumberFormatException ignored) {}
        }
        Page<SalesOrder> orderPage = orderMapper.selectPage(new Page<>(page, size), wrapper);
        List<SalesOrderResponse> records = orderPage.getRecords().stream()
                .map(this::convertToResponse).collect(Collectors.toList());
        return PageResult.of(records, orderPage.getTotal(), orderPage.getPages(), orderPage.getCurrent());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long userId, Long orderId) {
        SalesOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        // 租户隔离校验
        verifyTenantAccess(order.getTenantId(), order.getShopId());
        if (userId != null && !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作此订单");
        }
        // 状态机校验：订单状态 PENDING_PAYMENT -> CANCELLED
        OrderStatus currentOrderStatus = OrderStatus.fromCode(order.getOrderStatus());
        OrderStateMachine.verifyTransition(currentOrderStatus, OrderStatus.CANCELLED);
        // 已支付订单需人工审核
        if (order.getOrderStatus() == OrderStatus.PAID_PENDING_SHIPMENT.getCode()
                || order.getPaymentStatus() == PaymentStatus.PAID.getCode()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "已支付订单需要人工审核后才能取消，请联系客服");
        }
        // 状态机校验：支付状态 UNPAID -> CANCELLED
        PaymentStatus currentPaymentStatus = PaymentStatus.fromCode(order.getPaymentStatus());
        PaymentStateMachine.verifyTransition(currentPaymentStatus, PaymentStatus.CANCELLED);
        List<SalesOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<SalesOrderItem>().eq(SalesOrderItem::getOrderId, orderId));
        for (SalesOrderItem item : items) {
            inventoryService.releaseStock(item.getSkuId(), item.getQuantity(), order.getOrderNo());
        }
        paymentMapper.update(null,
                new LambdaUpdateWrapper<Payment>()
                        .eq(Payment::getOrderId, orderId)
                        .set(Payment::getPaymentStatus, PaymentStatus.CANCELLED.getCode())
                        .set(Payment::getUpdatedAt, LocalDateTime.now()));
        orderMapper.update(null,
                new LambdaUpdateWrapper<SalesOrder>()
                        .eq(SalesOrder::getId, orderId)
                        .set(SalesOrder::getOrderStatus, OrderStatus.CANCELLED.getCode())
                        .set(SalesOrder::getCancelledAt, LocalDateTime.now())
                        .set(SalesOrder::getUpdatedAt, LocalDateTime.now()));
        log.info("Order cancelled: {}, userId: {}", order.getOrderNo(), userId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean onPaymentSuccess(String orderNo, String paymentNo) {
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<SalesOrder>()
                .eq(SalesOrder::getOrderNo, orderNo);
        applyTenantFilter(wrapper);
        SalesOrder order = orderMapper.selectOne(wrapper);
        if (order == null) {
            log.error("Order not found: {}", orderNo);
            return false;
        }
        orderMapper.update(null,
                new LambdaUpdateWrapper<SalesOrder>()
                        .eq(SalesOrder::getId, order.getId())
                        .set(SalesOrder::getOrderStatus, OrderStatus.PAID_PENDING_SHIPMENT.getCode())
                        .set(SalesOrder::getPaymentStatus, PaymentStatus.PAID.getCode())
                        .set(SalesOrder::getPaidAmount, order.getPayableAmount())
                        .set(SalesOrder::getPaidAt, LocalDateTime.now())
                        .set(SalesOrder::getUpdatedAt, LocalDateTime.now()));
        paymentMapper.update(null,
                new LambdaUpdateWrapper<Payment>()
                        .eq(Payment::getPaymentNo, paymentNo)
                        .set(Payment::getPaymentStatus, PaymentStatus.PAID.getCode())
                        .set(Payment::getPaidAt, LocalDateTime.now())
                        .set(Payment::getUpdatedAt, LocalDateTime.now()));
        List<SalesOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<SalesOrderItem>().eq(SalesOrderItem::getOrderId, order.getId()));
        for (SalesOrderItem item : items) {
            inventoryService.deductStock(item.getSkuId(), item.getQuantity());
        }
        log.info("Payment success: orderNo={}, paymentNo={}", orderNo, paymentNo);
        return true;
    }

    @Override
    public long getTodayOrderCount(Long tenantId, Long shopId) {
        return 0;
    }

    @Override
    public java.math.BigDecimal getTodaySalesAmount(Long tenantId, Long shopId) {
        return java.math.BigDecimal.ZERO;
    }

    @Override
    public boolean checkOrderOwner(Long orderId, Long userId) {
        SalesOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return false;
        }
        verifyTenantAccess(order.getTenantId(), order.getShopId());
        return order.getUserId().equals(userId);
    }

    /**
     * 应用租户过滤条件到查询wrapper
     */
    private void applyTenantFilter(LambdaQueryWrapper<SalesOrder> wrapper) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId != null) {
            wrapper.eq(SalesOrder::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(SalesOrder::getShopId, shopId);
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

    private SalesOrderResponse convertToResponse(SalesOrder order) {
        SalesOrderResponse response = new SalesOrderResponse();
        BeanUtils.copyProperties(order, response);
        response.setOrderId(order.getId());
        response.setOrderNo(order.getOrderNo());
        String address = String.format("%s %s %s %s，%s，%s",
                order.getProvince(), order.getCity(), order.getDistrict(),
                SensitiveMaskUtil.maskAddress(order.getDetailAddress()),
                SensitiveMaskUtil.maskName(order.getReceiverName()),
                SensitiveMaskUtil.maskPhone(order.getReceiverPhone()));
        response.setAddress(address);
        response.setStatusDesc(getOrderStatusDesc(order.getOrderStatus()));
        response.setPaymentStatusDesc(getPaymentStatusDesc(order.getPaymentStatus()));
        return response;
    }

    private String getOrderStatusDesc(Integer status) {
        return OrderStatus.getDescByCode(status);
    }

    private String getPaymentStatusDesc(Integer status) {
        return PaymentStatus.getDescByCode(status);
    }
}
