package com.ecommerce.agent.skill.handler;

import com.ecommerce.agent.merchant.knowledge.api.KnowledgeSearchApi;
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
public class CustomerServiceReplySkillHandler extends AbstractSkillHandler {

    @Autowired(required = false)
    private ChatLanguageModel chatLanguageModel;

    @Autowired(required = false)
    private KnowledgeSearchApi knowledgeSearchApi;

    @Override
    public String getSkillCode() {
        return "CUSTOMER_SERVICE_REPLY";
    }

    @Override
    public String getSkillName() {
        return "Customer Service Reply";
    }

    @Override
    public SkillCategory getCategory() {
        return SkillCategory.SERVICE;
    }

    @Override
    public RiskLevel getRiskLevel() {
        return RiskLevel.LOW;
    }

    @Override
    public String getSystemPrompt() {
        return "You are a professional customer service representative for an e-commerce platform. " +
                "Provide helpful, polite, and accurate responses to customer inquiries. " +
                "Use the provided knowledge base context to answer questions. " +
                "If the knowledge base does not contain relevant information, provide a general helpful response " +
                "and suggest the customer contact support for more specific assistance. " +
                "Always maintain a friendly and professional tone.";
    }

    @Override
    public SkillRunResponse execute(SkillRunRequest request) {
        String reqId = generateRequestId();
        long startTime = System.currentTimeMillis();
        Map<String, Object> params = request.getInputParams();

        validateRequiredParam(params, "userQuestion");
        String userQuestion = getStringParam(params, "userQuestion");
        String knowledgeBase = getStringParam(params, "knowledgeBase");
        Long tenantId = getLongParam(params, "tenantId");
        Long shopId = getLongParam(params, "shopId");

        // Retrieve RAG context if available
        StringBuilder ragContext = new StringBuilder();
        if (knowledgeSearchApi != null && tenantId != null) {
            try {
                List<KnowledgeSearchApi.SearchHit> searchResults = knowledgeSearchApi.search(
                        tenantId, shopId, null, userQuestion, 3);
                if (searchResults != null && !searchResults.isEmpty()) {
                    ragContext.append("Knowledge Base Context:\n");
                    for (KnowledgeSearchApi.SearchHit sr : searchResults) {
                        ragContext.append("- [").append(sr.sectionTitle() != null ? sr.sectionTitle() : "").append("] ");
                        ragContext.append(sr.content()).append("\n");
                    }
                }
            } catch (Exception e) {
                log.warn("RAG search failed for customer service reply: {}", e.getMessage());
            }
        }

        // Build user prompt for LLM
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Customer Question: ").append(userQuestion).append("\n\n");
        if (ragContext.length() > 0) {
            userPrompt.append(ragContext).append("\n");
        }
        if (knowledgeBase != null) {
            userPrompt.append("Additional Knowledge Base Information:\n").append(knowledgeBase).append("\n\n");
        }
        userPrompt.append("Please provide a helpful and professional reply to the customer's question.");

        // Fallback for when LLM is not available
        StringBuilder fallback = new StringBuilder();
        fallback.append("Dear Customer,\n\n");
        fallback.append("Thank you for reaching out to us.\n\n");
        fallback.append("Regarding your question: ").append(userQuestion).append("\n\n");
        if (ragContext.length() > 0) {
            fallback.append("Based on our knowledge base:\n").append(ragContext).append("\n");
        }
        if (knowledgeBase != null) {
            fallback.append("Based on our knowledge base, here is the information:\n");
            fallback.append(knowledgeBase).append("\n\n");
        }
        fallback.append("If you have any further questions, please do not hesitate to contact us.\n\n");
        fallback.append("Best regards,\nCustomer Service Team");

        String result = generateWithLlm(chatLanguageModel, getSystemPrompt(), userPrompt.toString(), fallback.toString());

        long costMs = System.currentTimeMillis() - startTime;
        Map<String, Object> resultData = new HashMap<>();
        resultData.put("reply", result);
        resultData.put("userQuestion", userQuestion);

        return buildSuccessResponse(getSkillCode(), reqId, result, resultData, 0, 0, costMs);
    }
}
