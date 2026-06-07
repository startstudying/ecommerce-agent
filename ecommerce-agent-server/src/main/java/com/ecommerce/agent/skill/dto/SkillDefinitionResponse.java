package com.ecommerce.agent.skill.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SkillDefinitionResponse {

    private Long id;
    private String skillCode;
    private String skillName;
    private String description;
    private String category;
    private String categoryLabel;
    private String riskLevel;
    private String riskLevelLabel;
    private String inputSchema;
    private String outputSchema;
    private Integer maxTokens;
    private BigDecimal temperature;
    private Integer timeoutSeconds;
    private Integer status;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}
