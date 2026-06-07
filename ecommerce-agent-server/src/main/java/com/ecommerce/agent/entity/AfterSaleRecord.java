package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 售后记录表实体类
 * 记录售后单的操作历史，包括审核、处理、沟通等各环节的操作记录
 */
@Data
@TableName("after_sale_record")
public class AfterSaleRecord {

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
     * 售后单ID
     */
    @TableField("after_sale_id")
    private Long afterSaleId;

    /**
     * 操作类型，如：APPLY-申请，AUDIT-审核，SHIP-发货，RECEIVE-收货，REFUND-退款，CLOSE-关闭等
     */
    @TableField("operate_type")
    private String operateType;

    /**
     * 操作人ID
     */
    @TableField("operate_user_id")
    private Long operateUserId;

    /**
     * 操作人名称
     */
    @TableField("operate_user_name")
    private String operateUserName;

    /**
     * 操作人角色：USER-用户，MERCHANT-商家，PLATFORM-平台，SYSTEM-系统
     */
    @TableField("operate_user_role")
    private String operateUserRole;

    /**
     * 操作内容
     */
    @TableField("operate_content")
    private String operateContent;

    /**
     * 备注说明
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
