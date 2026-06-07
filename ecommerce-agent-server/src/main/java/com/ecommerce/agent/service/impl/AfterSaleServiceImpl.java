package com.ecommerce.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.dto.response.AfterSaleResponse;
import com.ecommerce.agent.entity.*;
import com.ecommerce.agent.enums.AfterSaleStatus;
import com.ecommerce.agent.enums.OrderStatus;
import com.ecommerce.agent.enums.PaymentStatus;
import com.ecommerce.agent.enums.LogisticsStatus;
import com.ecommerce.agent.mapper.*;
import com.ecommerce.agent.service.AfterSaleService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 售后服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AfterSaleServiceImpl implements AfterSaleService {

    private final AfterSaleMapper afterSaleMapper;
    private final AfterSaleRecordMapper afterSaleRecordMapper;
    private final SalesOrderMapper orderMapper;
    private final SalesOrderItemMapper orderItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AfterSaleResponse applyRefund(Long userId, Long orderItemId, String reason) {
        SalesOrderItem orderItem = orderItemMapper.selectById(orderItemId);
        if (orderItem == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单商品不存在");
        }

        SalesOrder order = orderMapper.selectById(orderItem.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作此订单");
        }
        // 租户隔离校验
        verifyTenantAccess(order.getTenantId(), order.getShopId());

        // 校验订单状态
        if (order.getPaymentStatus() != PaymentStatus.PAID.getCode()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "未支付订单不能申请退款");
        }
        if (order.getOrderStatus() == OrderStatus.CANCELLED.getCode()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "已取消订单不能申请售后");
        }

        // 检查是否已申请售后
        LambdaQueryWrapper<AfterSale> existWrapper = new LambdaQueryWrapper<AfterSale>()
                .eq(AfterSale::getOrderItemId, orderItemId)
                .in(AfterSale::getStatus, List.of(
                        AfterSaleStatus.PENDING_REVIEW.getCode(),
                        AfterSaleStatus.PENDING_RETURN.getCode(),
                        AfterSaleStatus.PENDING_RECEIVE.getCode()));
        applyTenantFilter(existWrapper);
        AfterSale existAfterSale = afterSaleMapper.selectOne(existWrapper);
        if (existAfterSale != null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "该商品已有进行中的售后申请");
        }

        // 计算退款金额（仅退该商品）
        BigDecimal refundAmount = orderItem.getTotalPrice();

        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        // 创建售后记录
        AfterSale afterSale = new AfterSale();
        afterSale.setTenantId(tenantId);
        afterSale.setShopId(shopId);
        afterSale.setAfterSaleNo("AS" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase());
        afterSale.setOrderId(order.getId());
        afterSale.setOrderItemId(orderItemId);
        afterSale.setUserId(userId);
        afterSale.setType("REFUND_ONLY"); // 仅退款
        afterSale.setReason(reason);
        afterSale.setStatus(AfterSaleStatus.PENDING_REVIEW.getCode()); // 0-待审核
        afterSale.setRefundAmount(refundAmount);
        afterSale.setNeedManualReview(refundAmount.compareTo(new BigDecimal("500")) > 0 ? 1 : 0); // 超过500需要人工审核
        afterSale.setCreatedAt(LocalDateTime.now());
        afterSale.setUpdatedAt(LocalDateTime.now());
        // afterSale.setDeleted(0);

        afterSaleMapper.insert(afterSale);

        // 添加售后记录
        addAfterSaleRecord(afterSale.getId(), userId, "用户提交退款申请", "用户");

        log.info("Refund applied: afterSaleNo={}, orderItemId={}, amount={}",
                afterSale.getAfterSaleNo(), orderItemId, refundAmount);

        return convertToResponse(afterSale);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AfterSaleResponse applyReturnRefund(Long userId, Long orderItemId, String reason, String description) {
        SalesOrderItem orderItem = orderItemMapper.selectById(orderItemId);
        if (orderItem == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单商品不存在");
        }

        SalesOrder order = orderMapper.selectById(orderItem.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作此订单");
        }
        // 租户隔离校验
        verifyTenantAccess(order.getTenantId(), order.getShopId());

        // 已发货的才能退货退款
        if (order.getLogisticsStatus() == LogisticsStatus.NOT_SHIPPED.getCode()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "未发货商品请申请退款");
        }

        BigDecimal refundAmount = orderItem.getTotalPrice();

        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        AfterSale afterSale = new AfterSale();
        afterSale.setTenantId(tenantId);
        afterSale.setShopId(shopId);
        afterSale.setAfterSaleNo("AS" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase());
        afterSale.setOrderId(order.getId());
        afterSale.setOrderItemId(orderItemId);
        afterSale.setUserId(userId);
        afterSale.setType("RETURN_REFUND"); // 退货退款
        afterSale.setReason(reason);
        afterSale.setDescription(description);
        afterSale.setStatus(AfterSaleStatus.PENDING_REVIEW.getCode());
        afterSale.setRefundAmount(refundAmount);
        afterSale.setNeedManualReview(refundAmount.compareTo(new BigDecimal("500")) > 0 ? 1 : 0);
        afterSale.setCreatedAt(LocalDateTime.now());
        afterSale.setUpdatedAt(LocalDateTime.now());
        // afterSale.setDeleted(0);

        afterSaleMapper.insert(afterSale);
        addAfterSaleRecord(afterSale.getId(), userId, "用户提交退货退款申请", "用户");

        log.info("Return refund applied: afterSaleNo={}, orderItemId={}", afterSale.getAfterSaleNo(), orderItemId);

        return convertToResponse(afterSale);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AfterSaleResponse applyExchange(Long userId, Long orderItemId, Long newSkuId, String reason) {
        SalesOrderItem orderItem = orderItemMapper.selectById(orderItemId);
        if (orderItem == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单商品不存在");
        }

        SalesOrder order = orderMapper.selectById(orderItem.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作此订单");
        }
        // 租户隔离校验
        verifyTenantAccess(order.getTenantId(), order.getShopId());

        if (order.getLogisticsStatus() == LogisticsStatus.NOT_SHIPPED.getCode()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "未发货商品不能换货");
        }

        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        AfterSale afterSale = new AfterSale();
        afterSale.setTenantId(tenantId);
        afterSale.setShopId(shopId);
        afterSale.setAfterSaleNo("AS" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase());
        afterSale.setOrderId(order.getId());
        afterSale.setOrderItemId(orderItemId);
        afterSale.setUserId(userId);
        afterSale.setType("EXCHANGE"); // 换货
        afterSale.setNewSkuId(newSkuId);
        afterSale.setReason(reason);
        afterSale.setStatus(AfterSaleStatus.PENDING_REVIEW.getCode());
        afterSale.setNeedManualReview(1); // 换货都需要人工审核
        afterSale.setCreatedAt(LocalDateTime.now());
        afterSale.setUpdatedAt(LocalDateTime.now());
        // afterSale.setDeleted(0);

        afterSaleMapper.insert(afterSale);
        addAfterSaleRecord(afterSale.getId(), userId, "用户提交换货申请", "用户");

        log.info("Exchange applied: afterSaleNo={}, orderItemId={}, newSkuId={}",
                afterSale.getAfterSaleNo(), orderItemId, newSkuId);

        return convertToResponse(afterSale);
    }

    @Override
    public AfterSaleResponse getAfterSaleDetail(Long afterSaleId) {
        AfterSale afterSale = afterSaleMapper.selectById(afterSaleId);
        if (afterSale == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "售后记录不存在");
        }
        // 租户隔离校验
        verifyTenantAccess(afterSale.getTenantId(), afterSale.getShopId());
        return convertToResponse(afterSale);
    }

    @Override
    public List<AfterSaleResponse> getUserAfterSales(Long userId) {
        LambdaQueryWrapper<AfterSale> wrapper = new LambdaQueryWrapper<AfterSale>()
                .eq(AfterSale::getUserId, userId)
                .orderByDesc(AfterSale::getCreatedAt);
        applyTenantFilter(wrapper);
        List<AfterSale> afterSales = afterSaleMapper.selectList(wrapper);
        return afterSales.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public boolean needManualReview(Long afterSaleId) {
        AfterSale afterSale = afterSaleMapper.selectById(afterSaleId);
        if (afterSale == null) {
            return false;
        }
        verifyTenantAccess(afterSale.getTenantId(), afterSale.getShopId());
        return afterSale.getNeedManualReview() != null && afterSale.getNeedManualReview() == 1;
    }

    /**
     * 应用租户过滤条件到查询wrapper
     */
    private void applyTenantFilter(LambdaQueryWrapper<AfterSale> wrapper) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId != null) {
            wrapper.eq(AfterSale::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(AfterSale::getShopId, shopId);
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

    private void addAfterSaleRecord(Long afterSaleId, Long operatorId, String content, String operatorRole) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        AfterSaleRecord record = new AfterSaleRecord();
        record.setTenantId(tenantId);
        record.setShopId(shopId);
        record.setAfterSaleId(afterSaleId);
        record.setOperateType("0"); // 0-用户操作
        record.setOperateUserId(operatorId);
        record.setOperateUserRole(operatorRole);
        record.setOperateContent(content);
        record.setCreatedAt(LocalDateTime.now());
        afterSaleRecordMapper.insert(record);
    }

    private AfterSaleResponse convertToResponse(AfterSale afterSale) {
        AfterSaleResponse response = new AfterSaleResponse();
        BeanUtils.copyProperties(afterSale, response);
        response.setAfterSaleId(afterSale.getId());
        response.setAfterSaleNo(afterSale.getAfterSaleNo());
        response.setTypeDesc(getTypeDesc(afterSale.getType()));
        response.setStatusDesc(getStatusDesc(afterSale.getStatus() != null ? afterSale.getStatus() : 0));
        return response;
    }

    private String getTypeDesc(String type) {
        return switch (type) {
            case "REFUND_ONLY" -> "仅退款";
            case "RETURN_REFUND" -> "退货退款";
            case "EXCHANGE" -> "换货";
            case "REISSUE" -> "补发";
            default -> "未知";
        };
    }

    private String getStatusDesc(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 10 -> "待审核";
            case 20 -> "待退货";
            case 30 -> "待收货";
            case 40 -> "待退款";
            case 50 -> "退款成功";
            case 60 -> "已关闭";
            default -> "未知";
        };
    }
}
