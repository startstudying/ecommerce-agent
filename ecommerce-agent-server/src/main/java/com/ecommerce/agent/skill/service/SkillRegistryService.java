package com.ecommerce.agent.skill.service;

import com.ecommerce.agent.skill.dto.SkillDefinitionResponse;
import com.ecommerce.agent.skill.handler.SkillHandler;

import java.util.List;

public interface SkillRegistryService {

    void registerHandler(SkillHandler handler);

    SkillHandler getHandler(String skillCode);

    List<SkillDefinitionResponse> listSkills(String category);

    List<SkillDefinitionResponse> listAllSkills();

    SkillDefinitionResponse getSkillDetail(String skillCode);
}
