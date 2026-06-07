package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 销售线索实体类
 * 映射 lead_form 表
 */
@Data
@TableName("lead_form")
public class LeadForm {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 公司名称 */
    @TableField("company_name")
    private String companyName;

    /** 联系人 */
    @TableField("contact_name")
    private String contactName;

    /** 联系电话 */
    @TableField("contact_phone")
    private String contactPhone;

    /** 邮箱 */
    @TableField("contact_email")
    private String contactEmail;

    /** 行业 */
    @TableField("industry")
    private String industry;

    /** 月订单量 */
    @TableField("monthly_orders")
    private String monthlyOrders;

    /** 当前方案 */
    @TableField("current_solution")
    private String currentSolution;

    /** 来源(website/referral/ad) */
    @TableField("source")
    private String source;

    /** 状态：0-待处理 1-已联系 2-已转试用 3-已关闭 */
    @TableField("status")
    private Integer status;

    /** 分配给 */
    @TableField("assigned_to")
    private Long assignedTo;

    /** 备注 */
    @TableField("notes")
    private String notes;

    /** 转试用后关联的租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
