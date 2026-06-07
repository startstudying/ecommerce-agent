package com.ecommerce.agent.skill.dto;

import lombok.Data;

@Data
public class SkillFeedbackRequest {

    private Long logId;
    private String skillCode;
    private Integer rating;
    private String feedbackType;
    private String comment;
}
