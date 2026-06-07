package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 客户成功记录实体类
 * 映射 customer_success_record 表
 */
@Data
@TableName("customer_success_record")
public class CustomerSuccessRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("tenant_id")
    private Long tenantId;

    /** 行业 */
    @TableField("industry")
    private String industry;

    /** 试用目标 */
    @TableField("trial_goal")
    private String trialGoal;

    /** 跟进记录 */
    @TableField("follow_up_note")
    private String followUpNote;

    /** 下次跟进时间 */
    @TableField("next_follow_up_at")
    private LocalDateTime nextFollowUpAt;

    /** 付费意向 1-5 */
    @TableField("intent_level")
    private Integer intentLevel;

    /** 流失风险 1-低 2-中 3-高 */
    @TableField("churn_risk")
    private Integer churnRisk;

    /** 高活跃标记 */
    @TableField("is_active")
    private Boolean isActive;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
