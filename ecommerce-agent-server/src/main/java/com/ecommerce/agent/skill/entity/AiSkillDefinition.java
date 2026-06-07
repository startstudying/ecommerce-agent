package com.ecommerce.agent.skill.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ai_skill_definition")
public class AiSkillDefinition {

    private Long id;
    private String skillCode;
    private String skillName;
    private String description;
    private String category;
    private String riskLevel;
    private String systemPrompt;
    private String inputSchema;
    private String outputSchema;
    private String allowedTools;
    private Integer maxTokens;
    private BigDecimal temperature;
    private Integer timeoutSeconds;
    private Integer isBuiltin;
    private Integer status;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
