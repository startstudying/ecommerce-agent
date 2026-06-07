package com.ecommerce.agent.skill.service;

import com.ecommerce.agent.skill.dto.SkillRunRequest;
import com.ecommerce.agent.skill.dto.SkillRunResponse;

public interface SkillExecutorService {

    SkillRunResponse executeSkill(String skillCode, SkillRunRequest request);
}
