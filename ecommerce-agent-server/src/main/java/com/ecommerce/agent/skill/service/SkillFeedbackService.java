package com.ecommerce.agent.skill.service;

import com.ecommerce.agent.skill.dto.SkillFeedbackRequest;
import com.ecommerce.agent.skill.entity.AiSkillFeedback;

import java.util.List;

public interface SkillFeedbackService {

    void submitFeedback(SkillFeedbackRequest request);

    List<AiSkillFeedback> getFeedbackBySkillCode(String skillCode);
}
