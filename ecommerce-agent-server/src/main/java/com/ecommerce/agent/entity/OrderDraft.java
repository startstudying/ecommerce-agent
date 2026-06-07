package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单草稿表实体类
 * 存储用户通过Agent下单过程中的订单草稿信息
 */
@Data
@TableName("order_draft")
public class OrderDraft {

    /**
     * 订单草稿ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 草稿编号
     */
    @TableField("draft_no")
    private String draftNo;

    /**
     * 租户ID
     */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 收货地址ID
     */
    @TableField("address_id")
    private Long addressId;

    /**
     * 订单总金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 优惠金额
     */
    @TableField("discount_amount")
    private BigDecimal discountAmount;

    /**
     * 运费
     */
    @TableField("shipping_fee")
    private BigDecimal shippingFee;

    /**
     * 应付金额
     */
    @TableField("payable_amount")
    private BigDecimal payableAmount;

    /**
     * 优惠券ID
     */
    @TableField("coupon_id")
    private Long couponId;

    /**
     * 优惠券优惠金额
     */
    @TableField("coupon_discount")
    private BigDecimal couponDiscount;

    /**
     * 状态（PENDING_CONFIRM-待确认，CONFIRMED-已确认，EXPIRED-已过期，CANCELLED-已取消）
     */
    @TableField("status")
    private String status;

    /**
     * 过期时间
     */
    @TableField("expire_at")
    private LocalDateTime expireAt;

    /**
     * Agent会话ID
     */
    @TableField("agent_session_id")
    private String agentSessionId;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
