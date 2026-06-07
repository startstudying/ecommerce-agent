package com.ecommerce.agent.skill.handler;

import com.ecommerce.agent.entity.AgentMessage;
import com.ecommerce.agent.service.AgentMemoryService;
import com.ecommerce.agent.skill.dto.SkillRunRequest;
import com.ecommerce.agent.skill.dto.SkillRunResponse;
import dev.langchain4j.model.chat.ChatLanguageModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class SessionSummarySkillHandler extends AbstractSkillHandler {

    @Autowired(required = false)
    private ChatLanguageModel chatLanguageModel;

    @Autowired(required = false)
    private AgentMemoryService agentMemoryService;

    @Override
    public String getSkillCode() {
        return "SESSION_SUMMARY";
    }

    @Override
    public String getSkillName() {
        return "Session Summary";
    }

    @Override
    public SkillCategory getCategory() {
        return SkillCategory.ANALYSIS;
    }

    @Override
    public RiskLevel getRiskLevel() {
        return RiskLevel.LOW;
    }

    @Override
    public String getSystemPrompt() {
        return "You are a conversation analyst for an e-commerce customer service platform. " +
                "Summarize chat sessions into concise, actionable insights. " +
                "Your summary should include:\n" +
                "1. A brief overview of the conversation topic\n" +
                "2. Key customer concerns or requests\n" +
                "3. Actions taken or promised\n" +
                "4. Unresolved issues or follow-up items\n" +
                "5. Customer sentiment (satisfied/neutral/dissatisfied)\n" +
                "Keep the summary concise but comprehensive.";
    }

    @Override
    @SuppressWarnings("unchecked")
    public SkillRunResponse execute(SkillRunRequest request) {
        String reqId = generateRequestId();
        long startTime = System.currentTimeMillis();
        Map<String, Object> params = request.getInputParams();

        Long sessionId = getLongParam(params, "sessionId");

        // Try to fetch messages from AgentMemoryService if sessionId provided
        StringBuilder conversationContext = new StringBuilder();
        if (agentMemoryService != null && sessionId != null) {
            try {
                List<AgentMessage> recentMessages = agentMemoryService.getRecentMessages(sessionId, 50);
                if (recentMessages != null && !recentMessages.isEmpty()) {
                    conversationContext.append("Conversation Messages:\n");
                    for (AgentMessage msg : recentMessages) {
                        conversationContext.append("[").append(msg.getRole()).append("] ");
                        conversationContext.append(msg.getContent()).append("\n");
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to fetch session messages for summary: {}", e.getMessage());
            }
        }

        // Also check if messages are provided directly in params
        Object messagesObj = params.get("messages");
        if (messagesObj instanceof List) {
            List<String> messages = (List<String>) messagesObj;
            if (conversationContext.length() == 0 && messages != null && !messages.isEmpty()) {
                conversationContext.append("Conversation Messages:\n");
                for (int i = 0; i < messages.size(); i++) {
                    conversationContext.append(i + 1).append(". ").append(messages.get(i)).append("\n");
                }
            }
        }

        // Build user prompt for LLM
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Please summarize the following customer service conversation:\n\n");
        if (conversationContext.length() > 0) {
            userPrompt.append(conversationContext).append("\n");
        } else {
            userPrompt.append("No conversation messages available.\n\n");
        }
        userPrompt.append("Please provide:\n");
        userPrompt.append("1. Brief overview of the conversation\n");
        userPrompt.append("2. Key customer concerns\n");
        userPrompt.append("3. Actions taken or promised\n");
        userPrompt.append("4. Unresolved issues or follow-up items\n");
        userPrompt.append("5. Overall customer sentiment\n");

        // Fallback for when LLM is not available
        StringBuilder fallback = new StringBuilder();
        fallback.append("Session Summary\n\n");
        if (conversationContext.length() > 0) {
            fallback.append(conversationContext).append("\n");
        }
        fallback.append("Key Points:\n");
        fallback.append("- Conversation recorded for review\n");
        fallback.append("- Please review the messages above for details\n");
        fallback.append("\nAction Items:\n");
        fallback.append("- Follow up on customer inquiries\n");
        fallback.append("- Review unresolved issues\n");
        fallback.append("- Update knowledge base if needed\n");

        String result = generateWithLlm(chatLanguageModel, getSystemPrompt(), userPrompt.toString(), fallback.toString());

        long costMs = System.currentTimeMillis() - startTime;
        Map<String, Object> resultData = new HashMap<>();
        resultData.put("summary", result);
        if (sessionId != null) {
            resultData.put("sessionId", sessionId);
        }

        return buildSuccessResponse(getSkillCode(), reqId, result, resultData, 0, 0, costMs);
    }
}
