package com.ecommerce.agent.skill.dto;

import lombok.Data;
import java.util.Map;

@Data
public class SkillRunRequest {

    private String skillCode;
    private Map<String, Object> inputParams;
    private Boolean sync;
    private Integer timeoutSeconds;
    private Double temperature;
    private Integer maxTokens;
}
