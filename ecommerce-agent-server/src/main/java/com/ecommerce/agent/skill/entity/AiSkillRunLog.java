package com.ecommerce.agent.skill.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("ai_skill_run_log")
public class AiSkillRunLog {

    private Long id;
    private Long tenantId;
    private Long shopId;
    private String skillCode;
    private String requestId;
    private String inputParams;
    private String outputResult;
    private Integer status;
    private String errorMessage;
    private Integer inputTokens;
    private Integer outputTokens;
    private Long costMs;
    private Long createdBy;
    private LocalDateTime createdAt;
}
