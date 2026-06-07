package com.ecommerce.agent.skill.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("ai_skill_feedback")
public class AiSkillFeedback {

    private Long id;
    private Long tenantId;
    private Long shopId;
    private Long logId;
    private String skillCode;
    private Integer rating;
    private String feedbackType;
    private String comment;
    private Long createdBy;
    private LocalDateTime createdAt;
}
