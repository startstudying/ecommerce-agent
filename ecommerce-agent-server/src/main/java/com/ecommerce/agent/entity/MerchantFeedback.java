package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商户反馈实体类
 * 映射 merchant_feedback 表
 */
@Data
@TableName("merchant_feedback")
public class MerchantFeedback {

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
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 反馈类型：ANSWER_QUALITY/MISSING_FEATURE/PRODUCT_IMPORT/KNOWLEDGE_BASE/PRICING/OTHER
     */
    @TableField("feedback_type")
    private String feedbackType;

    /**
     * 评分：1-5
     */
    @TableField("rating")
    private Integer rating;

    /**
     * 反馈内容
     */
    @TableField("content")
    private String content;

    /**
     * 联系方式（可选）
     */
    @TableField("contact_info")
    private String contactInfo;

    /**
     * 状态：PENDING/REVIEWED/CLOSED
     */
    @TableField("status")
    private String status;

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
