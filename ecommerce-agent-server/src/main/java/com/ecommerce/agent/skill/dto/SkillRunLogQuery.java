package com.ecommerce.agent.skill.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SkillRunLogQuery {

    private Long tenantId;
    private String skillCode;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer page;
    private Integer size;
}
