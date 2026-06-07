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
public class MarketingCopySkillHandler extends AbstractSkillHandler {

    @Autowired(required = false)
    private ChatLanguageModel chatLanguageModel;

    @Override
    public String getSkillCode() {
        return "MARKETING_COPY";
    }

    @Override
    public String getSkillName() {
        return "Marketing Copy Generation";
    }

    @Override
    public SkillCategory getCategory() {
        return SkillCategory.MARKETING;
    }

    @Override
    public RiskLevel getRiskLevel() {
        return RiskLevel.LOW;
    }

    @Override
    public String getSystemPrompt() {
        return "You are a creative marketing copywriter for an e-commerce platform. " +
                "Generate engaging, persuasive promotional content that drives conversions. " +
                "Your copy should:\n" +
                "1. Have attention-grabbing headlines\n" +
                "2. Create a sense of urgency or exclusivity\n" +
                "3. Highlight key benefits and value propositions\n" +
                "4. Include clear calls to action\n" +
                "5. Be tailored to the target audience\n" +
                "6. Use emotional triggers appropriately\n\n" +
                "Structure your output with: Headline, Sub-headline, Body, and Call to Action sections.";
    }

    @Override
    public SkillRunResponse execute(SkillRunRequest request) {
        String reqId = generateRequestId();
        long startTime = System.currentTimeMillis();
        Map<String, Object> params = request.getInputParams();

        validateRequiredParam(params, "activityType");
        String activityType = getStringParam(params, "activityType");
        String productName = getStringParam(params, "productName");
        String targetAudience = getStringParam(params, "targetAudience");
        String discount = getStringParam(params, "discount");
        String channel = getStringParam(params, "channel");

        // Build user prompt for LLM
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Generate marketing copy for the following promotional activity:\n\n");
        userPrompt.append("Activity Type: ").append(activityType).append("\n");
        if (productName != null) {
            userPrompt.append("Product: ").append(productName).append("\n");
        }
        if (targetAudience != null) {
            userPrompt.append("Target Audience: ").append(targetAudience).append("\n");
        }
        if (discount != null) {
            userPrompt.append("Discount/Promotion: ").append(discount).append("\n");
        }
        if (channel != null) {
            userPrompt.append("Channel: ").append(channel).append("\n");
        }
        userPrompt.append("\nPlease generate:\n");
        userPrompt.append("1. A catchy headline\n");
        userPrompt.append("2. A compelling sub-headline\n");
        userPrompt.append("3. Marketing body text (2-3 paragraphs)\n");
        userPrompt.append("4. A strong call to action\n");

        // Fallback for when LLM is not available
        StringBuilder fallback = new StringBuilder();
        fallback.append("Marketing Copy for ").append(activityType).append("\n\n");
        if (productName != null) {
            fallback.append("Product: ").append(productName).append("\n\n");
        }
        if (targetAudience != null) {
            fallback.append("Target Audience: ").append(targetAudience).append("\n\n");
        }
        fallback.append("Headline:\n");
        fallback.append("Don't Miss Out on Our Amazing ").append(activityType).append("!\n\n");
        fallback.append("Body:\n");
        fallback.append("Get ready for incredible savings and exclusive deals. ");
        if (productName != null) {
            fallback.append(productName).append(" is now available at a special price. ");
        }
        fallback.append("Shop now and enjoy the benefits!\n\n");
        fallback.append("Call to Action:\n");
        fallback.append("Shop Now - Limited Time Only!");

        String result = generateWithLlm(chatLanguageModel, getSystemPrompt(), userPrompt.toString(), fallback.toString());

        long costMs = System.currentTimeMillis() - startTime;
        Map<String, Object> resultData = new HashMap<>();
        resultData.put("copy", result);
        resultData.put("activityType", activityType);

        return buildSuccessResponse(getSkillCode(), reqId, result, resultData, 0, 0, costMs);
    }
}
