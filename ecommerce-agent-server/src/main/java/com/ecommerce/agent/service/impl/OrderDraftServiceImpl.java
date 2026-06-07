package com.ecommerce.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.dto.request.CreateOrderDraftRequest;
import com.ecommerce.agent.dto.response.OrderDraftItemResponse;
import com.ecommerce.agent.dto.response.OrderDraftResponse;
import com.ecommerce.agent.entity.*;
import com.ecommerce.agent.mapper.*;
import com.ecommerce.agent.security.SensitiveMaskUtil;
import com.ecommerce.agent.service.*;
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
 * 订单草稿服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderDraftServiceImpl implements OrderDraftService {

    private final OrderDraftMapper orderDraftMapper;
    private final OrderDraftItemMapper orderDraftItemMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final InventoryMapper inventoryMapper;
    private final UserAddressMapper userAddressMapper;
    private final CouponMapper couponMapper;
    private final CartItemMapper cartItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDraftResponse createOrderDraft(Long userId, CreateOrderDraftRequest request) {
        // 1. 验证地址
        UserAddress address = userAddressMapper.selectById(request.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "收货地址不存在");
        }

        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        // 2. 查询购物车商品
        LambdaQueryWrapper<CartItem> cartItemWrapper = new LambdaQueryWrapper<CartItem>()
                .in(CartItem::getId, request.getCartItemIds())
                .eq(CartItem::getChecked, 1);
        applyTenantFilterToCartItem(cartItemWrapper);
        List<CartItem> cartItems = cartItemMapper.selectList(cartItemWrapper);

        if (cartItems.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "购物车商品为空");
        }

        // 3. 验证商品和库存，计算价格
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            Product product = productMapper.selectById(cartItem.getProductId());
            if (product == null || product.getStatus() != 1) {
                throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND, "商品不存在或已下架");
            }

            ProductSku sku = productSkuMapper.selectById(cartItem.getSkuId());
            if (sku == null || sku.getStatus() != 1) {
                throw new BusinessException(ErrorCode.BUSINESS_ERROR, "SKU不存在或已禁用");
            }

            // 检查库存（只检查，不锁定）
            Inventory inventory = inventoryMapper.selectOne(
                    new LambdaQueryWrapper<Inventory>()
                            .eq(Inventory::getSkuId, sku.getId())
            );
            if (inventory == null || inventory.getStockQuantity() - inventory.getLockedQuantity() < cartItem.getQuantity()) {
                throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH,
                        String.format("商品【%s】库存不足，当前可售：%d",
                                product.getProductName(),
                                inventory != null ? inventory.getStockQuantity() - inventory.getLockedQuantity() : 0));
            }

            totalAmount = totalAmount.add(sku.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        // 4. 计算优惠
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (request.getCouponId() != null) {
            Coupon coupon = couponMapper.selectById(request.getCouponId());
            if (coupon != null && coupon.getStatus() == 1) {
                // 简单优惠计算：满减
                if (totalAmount.compareTo(coupon.getMinOrderAmount()) >= 0) {
                    couponDiscount = coupon.getDiscountValue();
                    if (coupon.getMaxDiscountAmount() != null && couponDiscount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                        couponDiscount = coupon.getMaxDiscountAmount();
                    }
                }
            }
        }

        // 5. 计算运费（简单规则：满99包邮）
        BigDecimal shippingFee = totalAmount.compareTo(new BigDecimal("99")) >= 0 ?
                BigDecimal.ZERO : new BigDecimal("10");

        // 6. 计算应付金额
        BigDecimal payableAmount = totalAmount.add(shippingFee).subtract(couponDiscount);
        if (payableAmount.compareTo(BigDecimal.ZERO) < 0) {
            payableAmount = BigDecimal.ZERO;
        }

        // 7. 创建订单草稿
        OrderDraft draft = new OrderDraft();
        draft.setTenantId(tenantId);
        draft.setShopId(shopId);
        draft.setDraftNo("D" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        draft.setUserId(userId);
        draft.setAddressId(request.getAddressId());
        draft.setTotalAmount(totalAmount);
        draft.setDiscountAmount(couponDiscount);
        draft.setShippingFee(shippingFee);
        draft.setPayableAmount(payableAmount);
        draft.setCouponId(request.getCouponId());
        draft.setCouponDiscount(couponDiscount);
        draft.setStatus("PENDING_CONFIRM");
        draft.setExpireAt(LocalDateTime.now().plusMinutes(15)); // 15分钟有效期
        draft.setRemark(request.getRemark());
        draft.setCreatedAt(LocalDateTime.now());
        draft.setUpdatedAt(LocalDateTime.now());

        orderDraftMapper.insert(draft);

        // 8. 创建订单草稿明细（保存快照）
        for (CartItem cartItem : cartItems) {
            Product product = productMapper.selectById(cartItem.getProductId());
            ProductSku sku = productSkuMapper.selectById(cartItem.getSkuId());

            OrderDraftItem draftItem = new OrderDraftItem();
            draftItem.setTenantId(tenantId);
            draftItem.setShopId(shopId);
            draftItem.setDraftId(draft.getId());
            draftItem.setProductId(product.getId());
            draftItem.setSkuId(sku.getId());
            draftItem.setProductName(product.getProductName()); // 快照
            draftItem.setSkuName(sku.getSkuName()); // 快照
            draftItem.setProductImage(product.getMainImage()); // 快照
            draftItem.setQuantity(cartItem.getQuantity());
            draftItem.setUnitPrice(sku.getPrice()); // 快照
            draftItem.setTotalPrice(sku.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            draftItem.setCreatedAt(LocalDateTime.now());

            orderDraftItemMapper.insert(draftItem);
        }

        log.info("Created order draft: {}, userId: {}", draft.getDraftNo(), userId);

        return convertToResponse(draft);
    }

    @Override
    public OrderDraftResponse getOrderDraft(Long userId, Long draftId) {
        OrderDraft draft = orderDraftMapper.selectById(draftId);
        if (draft == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单草稿不存在");
        }
        // 租户隔离校验
        verifyTenantAccess(draft.getTenantId(), draft.getShopId());
        // 权限校验：只能查看自己的草稿
        if (!draft.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权查看此订单草稿");
        }
        return convertToResponse(draft);
    }

    @Override
    public OrderDraftResponse getOrderDraftByNo(Long userId, String draftNo) {
        LambdaQueryWrapper<OrderDraft> wrapper = new LambdaQueryWrapper<OrderDraft>()
                .eq(OrderDraft::getDraftNo, draftNo);
        applyTenantFilter(wrapper);
        OrderDraft draft = orderDraftMapper.selectOne(wrapper);
        if (draft == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单草稿不存在");
        }
        // 权限校验：只能查看自己的草稿
        if (!draft.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权查看此订单草稿");
        }
        return convertToResponse(draft);
    }

    @Override
    public List<OrderDraftResponse> getUserOrderDrafts(Long userId) {
        LambdaQueryWrapper<OrderDraft> wrapper = new LambdaQueryWrapper<OrderDraft>()
                .eq(OrderDraft::getUserId, userId)
                .eq(OrderDraft::getStatus, "PENDING_CONFIRM")
                .gt(OrderDraft::getExpireAt, LocalDateTime.now())
                .orderByDesc(OrderDraft::getCreatedAt);
        applyTenantFilter(wrapper);
        List<OrderDraft> drafts = orderDraftMapper.selectList(wrapper);
        return drafts.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrderDraft(Long userId, Long draftId) {
        OrderDraft draft = orderDraftMapper.selectById(draftId);
        if (draft == null || !draft.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作此订单草稿");
        }
        // 租户隔离校验
        verifyTenantAccess(draft.getTenantId(), draft.getShopId());

        if (!"PENDING_CONFIRM".equals(draft.getStatus())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "订单草稿状态不允许取消");
        }

        int affected = orderDraftMapper.update(null,
                new LambdaUpdateWrapper<OrderDraft>()
                        .eq(OrderDraft::getId, draftId)
                        .eq(OrderDraft::getStatus, "PENDING_CONFIRM")
                        .set(OrderDraft::getStatus, "CANCELLED")
                        .set(OrderDraft::getUpdatedAt, LocalDateTime.now())
        );

        if (affected > 0) {
            log.info("Cancelled order draft: {}, userId: {}", draft.getDraftNo(), userId);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void expireOrderDrafts() {
        // 查询已过期的草稿
        LambdaQueryWrapper<OrderDraft> wrapper = new LambdaQueryWrapper<OrderDraft>()
                .eq(OrderDraft::getStatus, "PENDING_CONFIRM")
                .lt(OrderDraft::getExpireAt, LocalDateTime.now());
        applyTenantFilter(wrapper);
        List<OrderDraft> expiredDrafts = orderDraftMapper.selectList(wrapper);

        for (OrderDraft draft : expiredDrafts) {
            orderDraftMapper.update(null,
                    new LambdaUpdateWrapper<OrderDraft>()
                            .eq(OrderDraft::getId, draft.getId())
                            .set(OrderDraft::getStatus, "EXPIRED")
                            .set(OrderDraft::getUpdatedAt, LocalDateTime.now())
            );
            log.info("Expired order draft: {}", draft.getDraftNo());
        }
    }

    @Override
    public boolean checkDraftOwner(Long draftId, Long userId) {
        OrderDraft draft = orderDraftMapper.selectById(draftId);
        if (draft == null) {
            return false;
        }
        verifyTenantAccess(draft.getTenantId(), draft.getShopId());
        return draft.getUserId().equals(userId);
    }

    @Override
    public boolean validateDraft(Long draftId) {
        OrderDraft draft = orderDraftMapper.selectById(draftId);
        if (draft == null) {
            return false;
        }
        verifyTenantAccess(draft.getTenantId(), draft.getShopId());
        if (!"PENDING_CONFIRM".equals(draft.getStatus())) {
            return false;
        }
        if (draft.getExpireAt().isBefore(LocalDateTime.now())) {
            return false;
        }
        return true;
    }

    /**
     * 应用租户过滤条件到查询wrapper
     */
    private void applyTenantFilter(LambdaQueryWrapper<OrderDraft> wrapper) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId != null) {
            wrapper.eq(OrderDraft::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(OrderDraft::getShopId, shopId);
        }
    }

    private void applyTenantFilterToCartItem(LambdaQueryWrapper<CartItem> wrapper) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId != null) {
            wrapper.eq(CartItem::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(CartItem::getShopId, shopId);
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

    /**
     * 转换为响应对象
     */
    private OrderDraftResponse convertToResponse(OrderDraft draft) {
        OrderDraftResponse response = new OrderDraftResponse();
        BeanUtils.copyProperties(draft, response);
        response.setDraftId(draft.getId());

        // 查询明细
        List<OrderDraftItem> items = orderDraftItemMapper.selectList(
                new LambdaQueryWrapper<OrderDraftItem>()
                        .eq(OrderDraftItem::getDraftId, draft.getId())
        );

        List<OrderDraftItemResponse> itemResponses = items.stream()
                .map(item -> {
                    OrderDraftItemResponse itemResponse = new OrderDraftItemResponse();
                    BeanUtils.copyProperties(item, itemResponse);
                    return itemResponse;
                })
                .collect(Collectors.toList());
        response.setItems(itemResponses);

        // 查询地址并脱敏
        UserAddress address = userAddressMapper.selectById(draft.getAddressId());
        if (address != null) {
            String addressStr = String.format("%s %s %s %s，%s，%s",
                    address.getProvince(),
                    address.getCity(),
                    address.getDistrict(),
                    SensitiveMaskUtil.maskAddress(address.getDetailAddress()),
                    SensitiveMaskUtil.maskName(address.getReceiverName()),
                    SensitiveMaskUtil.maskPhone(address.getReceiverPhone()));
            response.setAddress(addressStr);
        }

        return response;
    }
}
