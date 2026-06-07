package com.ecommerce.agent.skill.handler;

import com.ecommerce.agent.dto.response.SalesOrderResponse;
import com.ecommerce.agent.service.OrderService;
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
public class OrderRiskAnalysisSkillHandler extends AbstractSkillHandler {

    @Autowired(required = false)
    private ChatLanguageModel chatLanguageModel;

    @Autowired(required = false)
    private OrderService orderService;

    @Override
    public String getSkillCode() {
        return "ORDER_RISK_ANALYSIS";
    }

    @Override
    public String getSkillName() {
        return "Order Risk Analysis";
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
        return "You are a risk analysis expert for an e-commerce platform. " +
                "Evaluate order risk based on multiple factors including:\n" +
                "1. Order amount relative to typical order values\n" +
                "2. Payment method and potential fraud signals\n" +
                "3. User behavior patterns (new account, unusual timing, etc.)\n" +
                "4. Shipping address consistency\n" +
                "5. Order frequency and history\n\n" +
                "Provide your analysis in this format:\n" +
                "- Risk Level: Low/Medium/High/Critical\n" +
                "- Risk Score: 1-10\n" +
                "- Key Risk Factors: [list specific concerns]\n" +
                "- Recommendation: Approve/Flag for Review/Block\n" +
                "- Suggested Actions: [specific steps to mitigate risk]";
    }

    @Override
    public SkillRunResponse execute(SkillRunRequest request) {
        String reqId = generateRequestId();
        long startTime = System.currentTimeMillis();
        Map<String, Object> params = request.getInputParams();

        validateRequiredParam(params, "orderNo");
        String orderNo = getStringParam(params, "orderNo");
        String amount = getStringParam(params, "amount");
        String userBehavior = getStringParam(params, "userBehavior");
        String paymentMethod = getStringParam(params, "paymentMethod");

        // Try to fetch order data from OrderService
        StringBuilder orderContext = new StringBuilder();
        if (orderService != null) {
            try {
                SalesOrderResponse orderDetail = orderService.getOrderByNo(orderNo);
                if (orderDetail != null) {
                    orderContext.append("Order Details from System:\n");
                    orderContext.append("- Order No: ").append(orderDetail.getOrderNo()).append("\n");
                    if (orderDetail.getTotalAmount() != null) {
                        orderContext.append("- Total Amount: ").append(orderDetail.getTotalAmount()).append("\n");
                    }
                    if (orderDetail.getStatusDesc() != null) {
                        orderContext.append("- Status: ").append(orderDetail.getStatusDesc()).append("\n");
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to fetch order details for risk analysis: {}", e.getMessage());
            }
        }

        // Build user prompt for LLM
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Analyze the risk for the following order:\n\n");
        userPrompt.append("Order No: ").append(orderNo).append("\n");
        if (amount != null) {
            userPrompt.append("Order Amount: ").append(amount).append("\n");
        }
        if (paymentMethod != null) {
            userPrompt.append("Payment Method: ").append(paymentMethod).append("\n");
        }
        if (userBehavior != null) {
            userPrompt.append("User Behavior: ").append(userBehavior).append("\n");
        }
        if (orderContext.length() > 0) {
            userPrompt.append("\n").append(orderContext).append("\n");
        }
        userPrompt.append("\nPlease provide a comprehensive risk analysis including:\n");
        userPrompt.append("1. Overall risk level (Low/Medium/High/Critical)\n");
        userPrompt.append("2. Risk score (1-10)\n");
        userPrompt.append("3. Key risk factors identified\n");
        userPrompt.append("4. Recommendation (Approve/Flag for Review/Block)\n");
        userPrompt.append("5. Suggested actions to mitigate risk\n");

        // Fallback for when LLM is not available
        StringBuilder fallback = new StringBuilder();
        fallback.append("Order Risk Analysis\n\n");
        fallback.append("Order No: ").append(orderNo).append("\n");
        if (amount != null) {
            fallback.append("Amount: ").append(amount).append("\n");
        }
        if (paymentMethod != null) {
            fallback.append("Payment Method: ").append(paymentMethod).append("\n");
        }
        if (userBehavior != null) {
            fallback.append("User Behavior: ").append(userBehavior).append("\n");
        }
        fallback.append("\nRisk Assessment:\n");
        fallback.append("Risk Level: Medium\n");
        fallback.append("Risk Score: 5/10\n");
        fallback.append("- Review payment method for anomalies\n");
        fallback.append("- Check user behavior patterns\n");
        fallback.append("- Verify shipping address consistency\n");
        fallback.append("- Consider order amount vs user history\n");
        fallback.append("\nRecommendation: Flag for Review\n");

        String result = generateWithLlm(chatLanguageModel, getSystemPrompt(), userPrompt.toString(), fallback.toString());

        long costMs = System.currentTimeMillis() - startTime;
        Map<String, Object> resultData = new HashMap<>();
        resultData.put("riskAnalysis", result);
        resultData.put("orderNo", orderNo);

        SkillRunResponse response = buildSuccessResponse(getSkillCode(), reqId, result, resultData, 0, 0, costMs);
        response.setRiskDisclaimer(getRiskDisclaimer());
        return response;
    }
}
