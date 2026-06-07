package com.ecommerce.agent.ai.gateway.feedback.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("ai_quality_feedback")
public class AiQualityFeedback {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String traceId;
    private Long tenantId;
    private Long shopId;
    private Long userId;
    private Integer rating;
    private String feedbackType;
    private String feedbackText;
    private LocalDateTime createdAt;
}
