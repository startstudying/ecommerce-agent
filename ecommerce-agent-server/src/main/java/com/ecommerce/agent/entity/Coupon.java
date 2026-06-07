package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券表实体类
 * 存储平台优惠券信息
 */
@Data
@TableName("coupon")
public class Coupon {

    /**
     * 优惠券ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 优惠券编码
     */
    @TableField("coupon_code")
    private String couponCode;

    /**
     * 优惠券名称
     */
    @TableField("coupon_name")
    private String couponName;

    /**
     * 优惠券类型（1-平台券，2-店铺券，3-商品券）
     */
    @TableField("coupon_type")
    private Integer couponType;

    /**
     * 优惠类型（1-满减，2-折扣，3-直减）
     */
    @TableField("discount_type")
    private Integer discountType;

    /**
     * 优惠值（满减金额/折扣率/直减金额）
     */
    @TableField("discount_value")
    private BigDecimal discountValue;

    /**
     * 最低订单金额
     */
    @TableField("min_order_amount")
    private BigDecimal minOrderAmount;

    /**
     * 最高优惠金额（折扣券使用）
     */
    @TableField("max_discount_amount")
    private BigDecimal maxDiscountAmount;

    /**
     * 总发行数量
     */
    @TableField("total_quantity")
    private Integer totalQuantity;

    /**
     * 已使用数量
     */
    @TableField("used_quantity")
    private Integer usedQuantity;

    /**
     * 有效期开始时间
     */
    @TableField("valid_start_time")
    private LocalDateTime validStartTime;

    /**
     * 有效期结束时间
     */
    @TableField("valid_end_time")
    private LocalDateTime validEndTime;

    /**
     * 状态（0-未生效，1-生效中，2-已过期，3-已停用）
     */
    @TableField("status")
    private Integer status;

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

    /**
     * 删除标志（0-未删除，1-已删除）
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
