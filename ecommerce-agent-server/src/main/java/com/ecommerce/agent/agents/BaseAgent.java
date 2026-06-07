package com.ecommerce.agent.agents;

import com.ecommerce.agent.common.dto.agent.AgentResult;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class BaseAgent {

    public abstract String getAgentName();

    public abstract String getAgentDescription();

    public abstract List<String> getAvailableTools();

    public abstract List<String> getAvailableSkills();

    public abstract AgentResult execute(String userInput, Map<String, Object> context);

    protected String generateRequestId() {
        return UUID.randomUUID().toString();
    }
}
