package com.ecommerce.agent.skill.handler;

import com.ecommerce.agent.skill.dto.SkillRunRequest;
import com.ecommerce.agent.skill.dto.SkillRunResponse;

public interface SkillHandler {

    String getSkillCode();

    String getSkillName();

    SkillCategory getCategory();

    RiskLevel getRiskLevel();

    String getSystemPrompt();

    SkillRunResponse execute(SkillRunRequest request);

    enum SkillCategory {
        PRODUCT("Product"),
        SERVICE("Service"),
        ORDER("Order"),
        MARKETING("Marketing"),
        ANALYSIS("Analysis");

        private final String label;

        SkillCategory(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    enum RiskLevel {
        LOW, MEDIUM, HIGH
    }
}
