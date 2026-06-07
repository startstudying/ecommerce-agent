package com.ecommerce.agent.skill.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ai_skill_version")
public class AiSkillVersion {

    private Long id;
    private Long skillId;
    private String version;
    private String promptTemplate;
    private String systemPrompt;
    private String modelName;
    private BigDecimal temperature;
    private Integer maxTokens;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
