package com.ecommerce.agent.skill.handler;

import com.ecommerce.agent.skill.dto.SkillRunRequest;
import com.ecommerce.agent.skill.dto.SkillRunResponse;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.UUID;

@Slf4j
public abstract class AbstractSkillHandler implements SkillHandler {

    protected String generateRequestId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 调用 LLM 生成文本。如果 model 为 null，返回 fallback。
     */
    protected String generateWithLlm(ChatLanguageModel model, String systemPrompt,
                                      String userPrompt, String fallback) {
        if (model == null) {
            log.warn("ChatLanguageModel not available, using fallback for skill: {}", getSkillCode());
            return fallback;
        }
        try {
            long start = System.currentTimeMillis();
            Response<AiMessage> response = model.generate(
                    SystemMessage.from(systemPrompt),
                    UserMessage.from(userPrompt)
            );
            long elapsed = System.currentTimeMillis() - start;
            log.info("LLM call for skill {} completed in {}ms", getSkillCode(), elapsed);
            return response.content().text();
        } catch (Exception e) {
            log.error("LLM call failed for skill {}, using fallback: {}", getSkillCode(), e.getMessage());
            return fallback;
        }
    }

    protected SkillRunResponse buildSuccessResponse(String skillCode, String requestId,
                                                    String outputResult, Map<String, Object> resultData,
                                                    Integer inputTokens, Integer outputTokens, Long costMs) {
        return SkillRunResponse.success(skillCode, requestId, outputResult, resultData,
                inputTokens, outputTokens, costMs);
    }

    protected SkillRunResponse buildErrorResponse(String skillCode, String requestId, String errorMessage) {
        return SkillRunResponse.error(skillCode, requestId, errorMessage);
    }

    protected String getRiskDisclaimer() {
        if (getRiskLevel() == RiskLevel.HIGH) {
            return "This is a high-risk skill. Please review the output carefully before taking action.";
        } else if (getRiskLevel() == RiskLevel.MEDIUM) {
            return "This is a medium-risk skill. Please verify the output before using it.";
        }
        return null;
    }

    protected void validateRequiredParam(Map<String, Object> params, String key) {
        if (params == null || !params.containsKey(key) || params.get(key) == null) {
            throw new IllegalArgumentException("Missing required parameter: " + key);
        }
    }

    protected String getStringParam(Map<String, Object> params, String key) {
        if (params == null || !params.containsKey(key)) {
            return null;
        }
        Object value = params.get(key);
        return value != null ? value.toString() : null;
    }

    protected Integer getIntParam(Map<String, Object> params, String key) {
        if (params == null || !params.containsKey(key)) {
            return null;
        }
        Object value = params.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected Long getLongParam(Map<String, Object> params, String key) {
        if (params == null || !params.containsKey(key)) {
            return null;
        }
        Object value = params.get(key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
