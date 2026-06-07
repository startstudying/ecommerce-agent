package com.ecommerce.agent.service.impl;

import com.ecommerce.agent.entity.Coupon;
import com.ecommerce.agent.mapper.CouponMapper;
import com.ecommerce.agent.service.CouponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 优惠券服务实现（简化版）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponMapper couponMapper;

    @Override
    public List<Coupon> getAvailableCoupons(Long userId, BigDecimal orderAmount) {
        // TODO: 实现可用优惠券查询
        return List.of();
    }

    @Override
    public Coupon calculateBestCoupon(Long userId, BigDecimal orderAmount) {
        // TODO: 实现最优优惠券计算
        return null;
    }

    @Override
    public BigDecimal calculateDiscount(Long couponId, BigDecimal orderAmount) {
        if (couponId == null) {
            return BigDecimal.ZERO;
        }
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            return BigDecimal.ZERO;
        }
        if (orderAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal discount = coupon.getDiscountValue();
        if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            discount = coupon.getMaxDiscountAmount();
        }
        return discount;
    }

    @Override
    public boolean useCoupon(Long userId, Long couponId, String orderNo) {
        // TODO: 实现优惠券使用
        return true;
    }

    @Override
    public void returnCoupon(Long userId, Long couponId) {
        // TODO: 实现优惠券退还
    }

    @Override
    public boolean receiveCoupon(Long userId, Long couponId) {
        // TODO: 实现领取优惠券
        return true;
    }

    @Override
    public boolean validateCoupon(Long userId, Long couponId, BigDecimal orderAmount) {
        if (couponId == null) {
            return true;
        }
        Coupon coupon = couponMapper.selectById(couponId);
        return coupon != null
                && coupon.getStatus() == 1
                && orderAmount.compareTo(coupon.getMinOrderAmount()) >= 0;
    }
}
