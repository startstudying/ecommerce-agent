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
public class ProductDetailSkillHandler extends AbstractSkillHandler {

    @Autowired(required = false)
    private ChatLanguageModel chatLanguageModel;

    @Override
    public String getSkillCode() {
        return "PRODUCT_DETAIL";
    }

    @Override
    public String getSkillName() {
        return "Product Detail Generation";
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
        return "You are an expert e-commerce copywriter specializing in product detail pages. " +
                "Write compelling, SEO-friendly product descriptions that convert browsers into buyers. " +
                "Structure your output with clear sections: Overview, Key Features, Specifications, and Why Choose This Product.";
    }

    @Override
    public SkillRunResponse execute(SkillRunRequest request) {
        String reqId = generateRequestId();
        long startTime = System.currentTimeMillis();
        Map<String, Object> params = request.getInputParams();

        validateRequiredParam(params, "productName");
        String productName = getStringParam(params, "productName");
        String specs = getStringParam(params, "specs");
        String features = getStringParam(params, "features");
        String targetAudience = getStringParam(params, "targetAudience");
        String tone = getStringParam(params, "tone");

        // Build user prompt for LLM
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Write a compelling product detail page for the following product:\n\n");
        userPrompt.append("Product Name: ").append(productName).append("\n");
        if (features != null) {
            userPrompt.append("Features: ").append(features).append("\n");
        }
        if (specs != null) {
            userPrompt.append("Specifications: ").append(specs).append("\n");
        }
        if (targetAudience != null) {
            userPrompt.append("Target Audience: ").append(targetAudience).append("\n");
        }
        if (tone != null) {
            userPrompt.append("Desired Tone: ").append(tone).append("\n");
        }
        userPrompt.append("\nRequirements:\n");
        userPrompt.append("- Write an engaging overview paragraph\n");
        userPrompt.append("- List key features with benefit-focused descriptions\n");
        userPrompt.append("- Include a specifications section\n");
        userPrompt.append("- End with a compelling reason to buy\n");
        userPrompt.append("- Use persuasive but honest language\n");

        // Fallback for when LLM is not available
        StringBuilder fallback = new StringBuilder();
        fallback.append("# ").append(productName).append("\n\n");
        fallback.append("## Overview\n");
        fallback.append("Discover the amazing ").append(productName).append(", designed to exceed your expectations.\n\n");
        if (features != null) {
            fallback.append("## Key Features\n").append(features).append("\n\n");
        }
        if (specs != null) {
            fallback.append("## Specifications\n").append(specs).append("\n\n");
        }
        fallback.append("## Why Choose This Product\n");
        fallback.append("- High quality and durable\n");
        fallback.append("- Great value for money\n");
        fallback.append("- Excellent customer reviews\n");

        String result = generateWithLlm(chatLanguageModel, getSystemPrompt(), userPrompt.toString(), fallback.toString());

        long costMs = System.currentTimeMillis() - startTime;
        Map<String, Object> resultData = new HashMap<>();
        resultData.put("description", result);
        resultData.put("productName", productName);

        return buildSuccessResponse(getSkillCode(), reqId, result, resultData, 0, 0, costMs);
    }
}
