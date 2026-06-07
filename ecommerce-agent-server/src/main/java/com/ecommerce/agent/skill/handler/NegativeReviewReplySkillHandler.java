package com.ecommerce.agent.skill.handler;

import com.ecommerce.agent.skill.dto.SkillRunRequest;
import com.ecommerce.agent.skill.dto.SkillRunResponse;
import dev.langchain4j.model.chat.ChatLanguageModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class NegativeReviewReplySkillHandler extends AbstractSkillHandler {

    @Autowired(required = false)
    private ChatLanguageModel chatLanguageModel;

    @Override
    public String getSkillCode() {
        return "NEGATIVE_REVIEW_REPLY";
    }

    @Override
    public String getSkillName() {
        return "Negative Review Reply";
    }

    @Override
    public SkillCategory getCategory() {
        return SkillCategory.SERVICE;
    }

    @Override
    public RiskLevel getRiskLevel() {
        return RiskLevel.MEDIUM;
    }

    @Override
    public String getSystemPrompt() {
        return "You are a reputation management expert for an e-commerce platform. " +
                "Craft professional, empathetic, and constructive replies to negative customer reviews. " +
                "Your replies should:\n" +
                "1. Acknowledge the customer's frustration and validate their feelings\n" +
                "2. Apologize sincerely without being defensive\n" +
                "3. Address specific issues mentioned in the review\n" +
                "4. Offer concrete solutions or next steps\n" +
                "5. Invite further communication to resolve the issue\n" +
                "6. Maintain a professional and caring tone throughout\n" +
                "Never blame the customer or make excuses. Focus on resolution and rebuilding trust.";
    }

    @Override
    public SkillRunResponse execute(SkillRunRequest request) {
        String reqId = generateRequestId();
        long startTime = System.currentTimeMillis();
        Map<String, Object> params = request.getInputParams();

        validateRequiredParam(params, "reviewContent");
        String reviewContent = getStringParam(params, "reviewContent");
        String rating = getStringParam(params, "rating");
        String productName = getStringParam(params, "productName");
        String orderNo = getStringParam(params, "orderNo");

        // Build user prompt for LLM
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Please craft a professional and empathetic reply to the following negative review:\n\n");
        userPrompt.append("Review Content: ").append(reviewContent).append("\n");
        if (rating != null) {
            userPrompt.append("Rating: ").append(rating).append("/5\n");
        }
        if (productName != null) {
            userPrompt.append("Product: ").append(productName).append("\n");
        }
        if (orderNo != null) {
            userPrompt.append("Order No: ").append(orderNo).append("\n");
        }
        userPrompt.append("\nRequirements:\n");
        userPrompt.append("- Be empathetic and understanding\n");
        userPrompt.append("- Address the specific concerns mentioned\n");
        userPrompt.append("- Offer a constructive solution\n");
        userPrompt.append("- Keep the tone professional but warm\n");
        userPrompt.append("- Invite further communication\n");

        // Fallback for when LLM is not available
        StringBuilder fallback = new StringBuilder();
        fallback.append("Dear Customer,\n\n");
        fallback.append("We sincerely apologize for the experience you described.\n\n");
        fallback.append("Your feedback regarding: \"").append(reviewContent).append("\" has been noted.\n\n");
        if (productName != null) {
            fallback.append("We take concerns about ").append(productName).append(" very seriously.\n\n");
        }
        if (rating != null) {
            fallback.append("We understand your rating of ").append(rating).append(" reflects disappointment.\n\n");
        }
        fallback.append("We would like to make this right. Please contact our support team so we can resolve this issue.\n\n");
        fallback.append("Thank you for giving us the opportunity to improve.\n\n");
        fallback.append("Best regards,\nCustomer Care Team");

        String result = generateWithLlm(chatLanguageModel, getSystemPrompt(), userPrompt.toString(), fallback.toString());

        long costMs = System.currentTimeMillis() - startTime;
        Map<String, Object> resultData = new HashMap<>();
        resultData.put("reply", result);
        resultData.put("reviewContent", reviewContent);

        SkillRunResponse response = buildSuccessResponse(getSkillCode(), reqId, result, resultData, 0, 0, costMs);
        response.setRiskDisclaimer(getRiskDisclaimer());
        return response;
    }
}
