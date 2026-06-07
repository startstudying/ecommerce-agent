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
public class ProductTitleSkillHandler extends AbstractSkillHandler {

    @Autowired(required = false)
    private ChatLanguageModel chatLanguageModel;

    @Override
    public String getSkillCode() {
        return "PRODUCT_TITLE";
    }

    @Override
    public String getSkillName() {
        return "Product Title Generation";
    }

    @Override
    public SkillCategory getCategory() {
        return SkillCategory.PRODUCT;
    }

    @Override
    public RiskLevel getRiskLevel() {
        return RiskLevel.LOW;
    }

    @Override
    public String getSystemPrompt() {
        return "You are an expert e-commerce product title writer. " +
                "Generate 5 catchy, SEO-optimized product titles. " +
                "Each title should be unique in style and angle. " +
                "Return the titles as a numbered list.";
    }

    @Override
    public SkillRunResponse execute(SkillRunRequest request) {
        String reqId = generateRequestId();
        long startTime = System.currentTimeMillis();
        Map<String, Object> params = request.getInputParams();

        validateRequiredParam(params, "productName");
        String productName = getStringParam(params, "productName");
        String category = getStringParam(params, "category");
        String sellingPoints = getStringParam(params, "sellingPoints");
        String keywords = getStringParam(params, "keywords");

        // Build user prompt for LLM
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Generate 5 product titles for the following product:\n\n");
        userPrompt.append("Product Name: ").append(productName).append("\n");
        if (category != null) {
            userPrompt.append("Category: ").append(category).append("\n");
        }
        if (sellingPoints != null) {
            userPrompt.append("Selling Points: ").append(sellingPoints).append("\n");
        }
        if (keywords != null) {
            userPrompt.append("SEO Keywords: ").append(keywords).append("\n");
        }
        userPrompt.append("\nRequirements:\n");
        userPrompt.append("- Titles should be SEO-friendly and within 60-80 characters\n");
        userPrompt.append("- Include key selling points naturally\n");
        userPrompt.append("- Use power words to attract clicks\n");
        userPrompt.append("- Each title should use a different angle or style\n");

        // Fallback for when LLM is not available
        StringBuilder fallback = new StringBuilder();
        fallback.append("1. ").append(productName);
        if (sellingPoints != null) {
            fallback.append(" - ").append(sellingPoints);
        }
        fallback.append("\n2. Premium ").append(productName);
        if (category != null) {
            fallback.append(" | ").append(category);
        }
        fallback.append("\n3. Best ").append(productName);
        if (keywords != null) {
            fallback.append(" - ").append(keywords);
        }
        fallback.append("\n4. Original ").append(productName).append(" - Top Quality Choice");
        fallback.append("\n5. Hot Sale ").append(productName).append(" - Limited Time Offer");

        String result = generateWithLlm(chatLanguageModel, getSystemPrompt(), userPrompt.toString(), fallback.toString());

        long costMs = System.currentTimeMillis() - startTime;
        Map<String, Object> resultData = new HashMap<>();
        resultData.put("titles", result);
        resultData.put("productName", productName);

        return buildSuccessResponse(getSkillCode(), reqId, result, resultData, 0, 0, costMs);
    }
}
