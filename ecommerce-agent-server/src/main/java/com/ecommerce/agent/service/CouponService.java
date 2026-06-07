package com.ecommerce.agent.service;

import com.ecommerce.agent.entity.Coupon;

import java.math.BigDecimal;
import java.util.List;

/**
 * 优惠券服务接口
 */
public interface CouponService {

    /**
     * 获取可用优惠券
     */
    List<Coupon> getAvailableCoupons(Long userId, BigDecimal orderAmount);

    /**
     * 计算最优优惠券
     */
    Coupon calculateBestCoupon(Long userId, BigDecimal orderAmount);

    /**
     * 计算优惠金额
     */
    BigDecimal calculateDiscount(Long couponId, BigDecimal orderAmount);

    /**
     * 使用优惠券
     */
    boolean useCoupon(Long userId, Long couponId, String orderNo);

    /**
     * 退还优惠券
     */
    void returnCoupon(Long userId, Long couponId);

    /**
     * 领取优惠券
     */
    boolean receiveCoupon(Long userId, Long couponId);

    /**
     * 校验优惠券有效性
     */
    boolean validateCoupon(Long userId, Long couponId, BigDecimal orderAmount);
}
