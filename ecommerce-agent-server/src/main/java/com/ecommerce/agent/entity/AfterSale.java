package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 售后表实体类
 * 记录订单售后服务申请信息，包括退款、退货、换货、补发、投诉等类型
 */
@Data
@TableName("after_sale")
public class AfterSale {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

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
     * 售后单号
     */
    @TableField("after_sale_no")
    private String afterSaleNo;

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 订单商品项ID
     */
    @TableField("order_item_id")
    private Long orderItemId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 售后类型：REFUND_ONLY-仅退款，RETURN_REFUND-退货退款，EXCHANGE-换货，REISSUE-补发，COMPLAINT-投诉
     */
    @TableField("type")
    private String type;

    /**
     * 售后原因
     */
    @TableField("reason")
    private String reason;

    /**
     * 问题描述
     */
    @TableField("description")
    private String description;

    /**
     * 凭证图片，多个图片URL以逗号分隔
     */
    @TableField("evidence_images")
    private String evidenceImages;

    /**
     * 售后状态
     */
    @TableField("status")
    private Integer status;

    /**
     * 退款金额
     */
    @TableField("refund_amount")
    private BigDecimal refundAmount;

    /**
     * 是否需要人工审核：0-否，1-是
     */
    @TableField("need_manual_review")
    private Integer needManualReview;

    /**
     * 审核人ID
     */
    @TableField("reviewed_by")
    private Long reviewedBy;

    /**
     * 审核时间
     */
    @TableField("reviewed_at")
    private LocalDateTime reviewedAt;

    /**
     * 审核备注
     */
    @TableField("review_remark")
    private String reviewRemark;

    /**
     * 新SKU ID（换货时使用）
     */
    @TableField("new_sku_id")
    private Long newSkuId;

    /**
     * 物流公司名称
     */
    @TableField("logistics_company")
    private String logisticsCompany;

    /**
     * 物流单号
     */
    @TableField("tracking_no")
    private String trackingNo;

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
     * 软删除标记
     */
    @TableField("deleted")
    private Integer deleted;
}
