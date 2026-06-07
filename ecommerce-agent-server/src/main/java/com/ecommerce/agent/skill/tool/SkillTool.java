package com.ecommerce.agent.skill.tool;

import com.ecommerce.agent.skill.dto.SkillRunRequest;
import com.ecommerce.agent.skill.dto.SkillRunResponse;
import com.ecommerce.agent.skill.service.SkillExecutorService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class SkillTool {

    private final SkillExecutorService executorService;

    @Tool("Generate SEO-optimized product titles based on product information")
    public String generateProductTitle(String productName, String category, String sellingPoints) {
        SkillRunRequest request = new SkillRunRequest();
        Map<String, Object> params = new HashMap<>();
        params.put("productName", productName);
        params.put("category", category);
        params.put("sellingPoints", sellingPoints);
        request.setInputParams(params);

        SkillRunResponse response = executorService.executeSkill("PRODUCT_TITLE", request);
        return formatResponse(response);
    }

    @Tool("Generate product detail description based on product information")
    public String generateProductDetail(String productName, String features, String targetAudience) {
        SkillRunRequest request = new SkillRunRequest();
        Map<String, Object> params = new HashMap<>();
        params.put("productName", productName);
        params.put("features", features);
        params.put("targetAudience", targetAudience);
        request.setInputParams(params);

        SkillRunResponse response = executorService.executeSkill("PRODUCT_DETAIL", request);
        return formatResponse(response);
    }

    @Tool("Generate customer service reply based on customer inquiry")
    public String generateCustomerServiceReply(String inquiry, String orderContext) {
        SkillRunRequest request = new SkillRunRequest();
        Map<String, Object> params = new HashMap<>();
        params.put("inquiry", inquiry);
        params.put("orderContext", orderContext);
        request.setInputParams(params);

        SkillRunResponse response = executorService.executeSkill("CUSTOMER_SERVICE_REPLY", request);
        return formatResponse(response);
    }

    @Tool("Provide after-sale review advice for a refund/return application")
    public String reviewAfterSaleApplication(String applicationType, String reason, String orderAmount) {
        SkillRunRequest request = new SkillRunRequest();
        Map<String, Object> params = new HashMap<>();
        params.put("applicationType", applicationType);
        params.put("reason", reason);
        params.put("orderAmount", orderAmount);
        request.setInputParams(params);

        SkillRunResponse response = executorService.executeSkill("AFTER_SALE_REVIEW", request);
        return formatResponse(response);
    }

    @Tool("Analyze order risk level based on order information")
    public String analyzeOrderRisk(String orderInfo, String customerHistory) {
        SkillRunRequest request = new SkillRunRequest();
        Map<String, Object> params = new HashMap<>();
        params.put("orderInfo", orderInfo);
        params.put("customerHistory", customerHistory);
        request.setInputParams(params);

        SkillRunResponse response = executorService.executeSkill("ORDER_RISK_ANALYSIS", request);
        return formatResponse(response);
    }

    @Tool("Generate reply to a negative review")
    public String replyToNegativeReview(String reviewContent, String productName) {
        SkillRunRequest request = new SkillRunRequest();
        Map<String, Object> params = new HashMap<>();
        params.put("reviewContent", reviewContent);
        params.put("productName", productName);
        request.setInputParams(params);

        SkillRunResponse response = executorService.executeSkill("NEGATIVE_REVIEW_REPLY", request);
        return formatResponse(response);
    }

    @Tool("Generate marketing copy for a product or promotion")
    public String generateMarketingCopy(String productName, String promotionType, String targetAudience) {
        SkillRunRequest request = new SkillRunRequest();
        Map<String, Object> params = new HashMap<>();
        params.put("productName", productName);
        params.put("promotionType", promotionType);
        params.put("targetAudience", targetAudience);
        request.setInputParams(params);

        SkillRunResponse response = executorService.executeSkill("MARKETING_COPY", request);
        return formatResponse(response);
    }

    @Tool("Summarize a chat session and extract key insights")
    public String summarizeChatSession(String chatHistory) {
        SkillRunRequest request = new SkillRunRequest();
        Map<String, Object> params = new HashMap<>();
        params.put("chatHistory", chatHistory);
        request.setInputParams(params);

        SkillRunResponse response = executorService.executeSkill("SESSION_SUMMARY", request);
        return formatResponse(response);
    }

    private String formatResponse(SkillRunResponse response) {
        if (response == null || !Boolean.TRUE.equals(response.getSuccess())) {
            String error = response != null ? response.getErrorMessage() : "Unknown error";
            return "[Error] " + error;
        }
        StringBuilder sb = new StringBuilder();
        if (response.getOutputResult() != null) {
            sb.append(response.getOutputResult());
        }
        if (response.getRiskDisclaimer() != null) {
            sb.append("\n\n[Disclaimer] ").append(response.getRiskDisclaimer());
        }
        return sb.toString();
    }
}
