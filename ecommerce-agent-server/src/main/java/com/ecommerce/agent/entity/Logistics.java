package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流表实体
 */
@Data
@TableName("logistics")
public class Logistics {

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
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 物流公司名称
     */
    @TableField("company_name")
    private String companyName;

    /**
     * 物流公司编码
     */
    @TableField("company_code")
    private String companyCode;

    /**
     * 物流单号
     */
    @TableField("tracking_no")
    private String trackingNo;

    /**
     * 物流状态
     */
    @TableField("logistics_status")
    private Integer logisticsStatus;

    /**
     * 预计送达时间
     */
    @TableField("estimated_delivery_time")
    private LocalDateTime estimatedDeliveryTime;

    /**
     * 发货人姓名
     */
    @TableField("sender_name")
    private String senderName;

    /**
     * 发货人电话
     */
    @TableField("sender_phone")
    private String senderPhone;

    /**
     * 发货地址
     */
    @TableField("sender_address")
    private String senderAddress;

    /**
     * 收货人姓名
     */
    @TableField("receiver_name")
    private String receiverName;

    /**
     * 收货人电话
     */
    @TableField("receiver_phone")
    private String receiverPhone;

    /**
     * 收货地址
     */
    @TableField("receiver_address")
    private String receiverAddress;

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
