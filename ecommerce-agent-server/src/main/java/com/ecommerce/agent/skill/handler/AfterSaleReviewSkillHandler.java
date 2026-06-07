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
public class AfterSaleReviewSkillHandler extends AbstractSkillHandler {

    @Autowired(required = false)
    private ChatLanguageModel chatLanguageModel;

    @Override
    public String getSkillCode() {
        return "AFTER_SALE_REVIEW";
    }

    @Override
    public String getSkillName() {
        return "After Sale Review";
    }

    @Override
    public SkillCategory getCategory() {
        return SkillCategory.ORDER;
    }

    @Override
    public RiskLevel getRiskLevel() {
        return RiskLevel.HIGH;
    }

    @Override
    public String getSystemPrompt() {
        return "You are an after-sale service expert for an e-commerce platform. " +
                "Analyze after-sale requests (refunds, returns, exchanges) and provide structured review recommendations. " +
                "Consider the following factors:\n" +
                "1. The type of after-sale request and its validity\n" +
                "2. The customer's stated reason and any supporting evidence\n" +
                "3. Order amount and potential financial impact\n" +
                "4. Customer history and loyalty indicators\n" +
                "5. Fraud risk signals\n\n" +
                "Provide your analysis in this format:\n" +
                "- Risk Level: Low/Medium/High\n" +
                "- Recommendation: Approve/Reject/Manual Review Required\n" +
                "- Reasoning: [detailed explanation]\n" +
                "- Suggested Action: [specific next steps]";
    }

    @Override
    public SkillRunResponse execute(SkillRunRequest request) {
        String reqId = generateRequestId();
        long startTime = System.currentTimeMillis();
        Map<String, Object> params = request.getInputParams();

        validateRequiredParam(params, "afterSaleType");
        String afterSaleType = getStringParam(params, "afterSaleType");
        String reason = getStringParam(params, "reason");
        String orderAmount = getStringParam(params, "orderAmount");
        String userHistory = getStringParam(params, "userHistory");
        String orderNo = getStringParam(params, "orderNo");
        String productName = getStringParam(params, "productName");

        // Build user prompt for LLM
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Analyze the following after-sale request and provide a review recommendation:\n\n");
        userPrompt.append("After-Sale Type: ").append(afterSaleType).append("\n");
        if (reason != null) {
            userPrompt.append("Reason: ").append(reason).append("\n");
        }
        if (orderNo != null) {
            userPrompt.append("Order No: ").append(orderNo).append("\n");
        }
        if (productName != null) {
            userPrompt.append("Product: ").append(productName).append("\n");
        }
        if (orderAmount != null) {
            userPrompt.append("Order Amount: ").append(orderAmount).append("\n");
        }
        if (userHistory != null) {
            userPrompt.append("User History: ").append(userHistory).append("\n");
        }
        userPrompt.append("\nPlease analyze this request and provide:\n");
        userPrompt.append("1. Risk assessment (Low/Medium/High)\n");
        userPrompt.append("2. Recommendation (Approve/Reject/Manual Review)\n");
        userPrompt.append("3. Detailed reasoning\n");
        userPrompt.append("4. Suggested next steps\n");

        // Fallback for when LLM is not available
        StringBuilder fallback = new StringBuilder();
        fallback.append("After-Sale Review Analysis\n\n");
        fallback.append("Type: ").append(afterSaleType).append("\n");
        if (reason != null) {
            fallback.append("Reason: ").append(reason).append("\n");
        }
        if (orderAmount != null) {
            fallback.append("Order Amount: ").append(orderAmount).append("\n");
        }
        if (userHistory != null) {
            fallback.append("User History: ").append(userHistory).append("\n");
        }
        fallback.append("\nReview Result:\n");
        fallback.append("Risk Level: Medium\n");
        fallback.append("Recommendation: Manual Review Required\n");
        fallback.append("- Please verify the after-sale request against store policy\n");
        fallback.append("- Check order details and payment status\n");
        fallback.append("- Review user history for fraud indicators\n");
        fallback.append("- Approve or reject based on findings\n");

        String result = generateWithLlm(chatLanguageModel, getSystemPrompt(), userPrompt.toString(), fallback.toString());

        long costMs = System.currentTimeMillis() - startTime;
        Map<String, Object> resultData = new HashMap<>();
        resultData.put("review", result);
        resultData.put("afterSaleType", afterSaleType);

        SkillRunResponse response = buildSuccessResponse(getSkillCode(), reqId, result, resultData, 0, 0, costMs);
        response.setRiskDisclaimer(getRiskDisclaimer());
        return response;
    }
}
