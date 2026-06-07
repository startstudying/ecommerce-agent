package com.ecommerce.agent.agents.marketing;

import com.ecommerce.agent.agents.BaseAgent;
import com.ecommerce.agent.skill.tool.SkillTool;
import com.ecommerce.agent.common.dto.agent.AgentResult;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * MarketingAgent - 营销Agent
 * 职责：商品标题、详情页、营销文案、差评分析
 * 可调用：SkillTool (PRODUCT_TITLE, PRODUCT_DETAIL, MARKETING_COPY, NEGATIVE_REVIEW_REPLY)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MarketingAgent extends BaseAgent {

    private final SkillTool skillTool;

    @Override
    public String getAgentName() {
        return "MarketingAgent";
    }

    @Override
    public String getAgentDescription() {
        return "营销Agent，负责文案、标题、详情生成";
    }

    @Override
    public List<String> getAvailableTools() {
        return Collections.emptyList();
    }

    @Override
    public List<String> getAvailableSkills() {
        return Arrays.asList("PRODUCT_TITLE", "PRODUCT_DETAIL", "MARKETING_COPY", "NEGATIVE_REVIEW_REPLY");
    }

    @Override
    public AgentResult execute(String userInput, Map<String, Object> context) {
        log.info("MarketingAgent executing request: {}", userInput);

        AgentResult result = new AgentResult();
        result.setAgentName(getAgentName());
        result.setRequestId(generateRequestId());
        List<String> toolCalls = new ArrayList<>();

        try {
            String input = userInput.trim();

            // 1. Generate product title
            if (isTitleIntent(input)) {
                return handleTitleGeneration(input, toolCalls, result);
            }

            // 2. Generate product detail page
            if (isDetailPageIntent(input)) {
                return handleDetailGeneration(input, toolCalls, result);
            }

            // 3. Reply to negative review
            if (isNegativeReviewIntent(input)) {
                return handleNegativeReviewReply(input, toolCalls, result);
            }

            // 4. Generate marketing copy (default)
            return handleMarketingCopy(input, toolCalls, result);

        } catch (Exception e) {
            log.error("MarketingAgent execution failed: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setMessage("抱歉，生成营销内容时出现错误，请稍后再试。");
            result.setErrorMessage(e.getMessage());
            return result;
        }
    }

    private AgentResult handleTitleGeneration(String input, List<String> toolCalls, AgentResult result) {
        String productName = extractProductName(input);
        String sellingPoints = extractSellingPoints(input);

        toolCalls.add("SkillTool.generateProductTitle");
        String generated = skillTool.generateProductTitle(productName, "通用", sellingPoints);

        result.setSuccess(true);
        result.setMessage(generated);
        result.setReply(generated);
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleDetailGeneration(String input, List<String> toolCalls, AgentResult result) {
        String productName = extractProductName(input);
        String features = extractFeatures(input);

        toolCalls.add("SkillTool.generateProductDetail");
        String generated = skillTool.generateProductDetail(productName, features, "通用消费者");

        result.setSuccess(true);
        result.setMessage(generated);
        result.setReply(generated);
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleNegativeReviewReply(String input, List<String> toolCalls, AgentResult result) {
        String reviewContent = extractReviewContent(input);
        String productName = extractProductName(input);

        toolCalls.add("SkillTool.replyToNegativeReview");
        String reply = skillTool.replyToNegativeReview(reviewContent, productName);

        result.setSuccess(true);
        result.setMessage(reply);
        result.setReply(reply);
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleMarketingCopy(String input, List<String> toolCalls, AgentResult result) {
        String productName = extractProductName(input);
        String promotionType = extractPromotionType(input);

        toolCalls.add("SkillTool.generateMarketingCopy");
        String generated = skillTool.generateMarketingCopy(productName, promotionType, "通用消费者");

        result.setSuccess(true);
        result.setMessage(generated);
        result.setReply(generated);
        result.setToolCallNames(toolCalls);
        return result;
    }

    // --- Intent detection helpers ---

    private boolean isTitleIntent(String input) {
        return (input.contains("标题") || input.contains("title"))
                && (input.contains("生成") || input.contains("写") || input.contains("优化") || input.contains("起"));
    }

    private boolean isDetailPageIntent(String input) {
        return (input.contains("详情页") || input.contains("商品描述") || input.contains("详情"))
                && (input.contains("生成") || input.contains("写") || input.contains("优化"));
    }

    private boolean isNegativeReviewIntent(String input) {
        return input.contains("差评") || input.contains("负面评价") || input.contains("差评回复")
                || (input.contains("评价") && input.contains("回复"));
    }

    // --- Extraction helpers ---

    private String extractProductName(String input) {
        // Try to extract product name after common keywords
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(?:商品|产品|为|给)[\"「]?(.+?)[\"」]?(?:生成|写|优化|的|差评)").matcher(input);
        if (m.find()) {
            return m.group(1).trim();
        }
        // Remove action keywords
        String cleaned = input.replaceAll("(生成|写|优化|标题|详情页|营销|文案|差评|回复|帮我|请|商品|产品)", "").trim();
        return cleaned.isEmpty() ? "商品" : cleaned;
    }

    private String extractSellingPoints(String input) {
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(?:卖点|特点|优势|亮点)[:\\s]*(.+?)(?:\\s*$|[。！])").matcher(input);
        if (m.find()) {
            return m.group(1).trim();
        }
        return input;
    }

    private String extractFeatures(String input) {
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(?:特点|功能|特征|卖点)[:\\s]*(.+?)(?:\\s*$|[。！])").matcher(input);
        if (m.find()) {
            return m.group(1).trim();
        }
        return input;
    }

    private String extractReviewContent(String input) {
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(?:评价|评论|差评内容|评语)[:\\s]*(.+?)(?:\\s*$|[。！])").matcher(input);
        if (m.find()) {
            return m.group(1).trim();
        }
        String cleaned = input.replaceAll("(差评|回复|帮我|请|商品|产品|评价|分析)", "").trim();
        return cleaned.isEmpty() ? "用户差评" : cleaned;
    }

    private String extractPromotionType(String input) {
        if (input.contains("促销")) return "促销活动";
        if (input.contains("新品")) return "新品上市";
        if (input.contains("节日") || input.contains("活动")) return "节日活动";
        if (input.contains("直播")) return "直播带货";
        return "通用营销";
    }
}
