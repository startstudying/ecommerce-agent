package com.ecommerce.agent.skill.dto;

import lombok.Data;

@Data
public class SkillStatsDTO {

    private String skillCode;
    private String skillName;
    private Long totalRuns;
    private Long successRuns;
    private Long failedRuns;
    private Long avgCostMs;
    private Double avgRating;
    private Long todayRuns;
    private Long monthRuns;
}
