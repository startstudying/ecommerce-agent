package com.ecommerce.agent.agents.sales;

import com.ecommerce.agent.agent.tools.ProductTool;
import com.ecommerce.agent.agents.BaseAgent;
import com.ecommerce.agent.rag.tool.RagKnowledgeTool;
import com.ecommerce.agent.skill.tool.SkillTool;
import com.ecommerce.agent.common.dto.agent.AgentResult;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * SalesAgent - 售前导购Agent
 * 职责：商品搜索、推荐、对比、详情解释
 * 可调用：ProductTool, RagKnowledgeTool, SkillTool (PRODUCT_TITLE, PRODUCT_DETAIL)
 * 不能做：确认订单、支付、退款
 */
@Slf4j
@Component("workflowSalesAgent")
@RequiredArgsConstructor
public class SalesAgent extends BaseAgent {

    private final ProductTool productTool;
    private final RagKnowledgeTool ragKnowledgeTool;
    private final SkillTool skillTool;

    @Override
    public String getAgentName() {
        return "SalesAgent";
    }

    @Override
    public String getAgentDescription() {
        return "售前导购Agent，负责商品搜索、推荐、对比";
    }

    @Override
    public List<String> getAvailableTools() {
        return Arrays.asList("ProductTool", "RagKnowledgeTool");
    }

    @Override
    public List<String> getAvailableSkills() {
        return Arrays.asList("PRODUCT_TITLE", "PRODUCT_DETAIL");
    }

    @Override
    public AgentResult execute(String userInput, Map<String, Object> context) {
        log.info("SalesAgent executing request: {}", userInput);

        long startTime = System.currentTimeMillis();
        AgentResult result = new AgentResult();
        result.setAgentName(getAgentName());
        result.setRequestId(generateRequestId());
        List<String> toolCalls = new ArrayList<>();

        try {
            String input = userInput.trim();

            // 1. Check for compare request
            if (isCompareIntent(input)) {
                return handleCompare(input, toolCalls, result);
            }

            // 2. Check for detail request (by product ID or name)
            if (isDetailIntent(input)) {
                return handleDetail(input, toolCalls, result);
            }

            // 3. Check for title/detail generation request (Skill)
            if (isTitleGenerateIntent(input)) {
                return handleTitleGeneration(input, toolCalls, result);
            }
            if (isDetailGenerateIntent(input)) {
                return handleDetailGeneration(input, toolCalls, result);
            }

            // 4. Default: product search/recommend
            return handleSearch(input, toolCalls, result);

        } catch (Exception e) {
            log.error("SalesAgent execution failed: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setMessage("抱歉，处理商品请求时出现错误，请稍后再试。");
            result.setErrorMessage(e.getMessage());
            return result;
        }
    }

    private AgentResult handleSearch(String input, List<String> toolCalls, AgentResult result) {
        String keyword = extractSearchKeyword(input);
        toolCalls.add("ProductTool.searchProducts");
        String searchResult = productTool.searchProducts(keyword, 1, 10);

        // Supplement with knowledge base if available
        String knowledge = "";
        try {
            toolCalls.add("RagKnowledgeTool.searchShopKnowledge");
            knowledge = ragKnowledgeTool.searchShopKnowledge(input);
        } catch (Exception e) {
            log.debug("Knowledge search failed, continuing without it: {}", e.getMessage());
        }

        StringBuilder reply = new StringBuilder();
        reply.append(searchResult);
        if (!knowledge.isEmpty() && !knowledge.contains("没有找到") && !knowledge.contains("不可用")) {
            reply.append("\n\n【相关知识】\n").append(knowledge);
        }

        result.setSuccess(true);
        result.setMessage(reply.toString());
        result.setReply(reply.toString());
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleDetail(String input, List<String> toolCalls, AgentResult result) {
        Long productId = extractProductId(input);
        if (productId == null) {
            // If no product ID found, try searching first
            return handleSearch(input, toolCalls, result);
        }

        toolCalls.add("ProductTool.getProductDetail");
        String detail = productTool.getProductDetail(productId);

        result.setSuccess(true);
        result.setMessage(detail);
        result.setReply(detail);
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleCompare(String input, List<String> toolCalls, AgentResult result) {
        List<Long> productIds = extractProductIds(input);
        if (productIds.size() < 2) {
            result.setSuccess(true);
            result.setMessage("商品对比需要至少2个商品，请提供要对比的商品ID，例如：\"对比商品 1 和 2\"");
            result.setReply(result.getMessage());
            result.setToolCallNames(toolCalls);
            return result;
        }

        toolCalls.add("ProductTool.compareProducts");
        String comparison = productTool.compareProducts(productIds);

        result.setSuccess(true);
        result.setMessage(comparison);
        result.setReply(comparison);
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleTitleGeneration(String input, List<String> toolCalls, AgentResult result) {
        toolCalls.add("SkillTool.generateProductTitle");
        // Extract product info from input for skill params
        String generated = skillTool.generateProductTitle(input, "通用", input);
        result.setSuccess(true);
        result.setMessage(generated);
        result.setReply(generated);
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleDetailGeneration(String input, List<String> toolCalls, AgentResult result) {
        toolCalls.add("SkillTool.generateProductDetail");
        String generated = skillTool.generateProductDetail(input, input, "通用用户");
        result.setSuccess(true);
        result.setMessage(generated);
        result.setReply(generated);
        result.setToolCallNames(toolCalls);
        return result;
    }

    // --- Intent detection helpers ---

    private boolean isCompareIntent(String input) {
        return input.contains("对比") || input.contains("比较") || input.contains("哪个好")
                || input.contains("区别") || input.contains("vs");
    }

    private boolean isDetailIntent(String input) {
        return input.contains("详情") || input.contains("详细") || input.contains("详细介绍")
                || input.contains("规格") || input.contains("参数");
    }

    private boolean isTitleGenerateIntent(String input) {
        return (input.contains("标题") || input.contains("title"))
                && (input.contains("生成") || input.contains("写") || input.contains("优化"));
    }

    private boolean isDetailGenerateIntent(String input) {
        return (input.contains("详情页") || input.contains("商品描述") || input.contains("detail"))
                && (input.contains("生成") || input.contains("写") || input.contains("优化"));
    }

    // --- Extraction helpers ---

    private String extractSearchKeyword(String input) {
        // Remove common filler words to get the core keyword
        String cleaned = input.replaceAll("(帮我|请|搜索|查找|找一下|有没有|推荐|搜一下|查询|查一下)", "").trim();
        return cleaned.isEmpty() ? input : cleaned;
    }

    private Long extractProductId(String input) {
        Matcher matcher = Pattern.compile("(?:商品|产品|ID|id)[:\\s]*(\\d+)").matcher(input);
        if (matcher.find()) {
            return Long.parseLong(matcher.group(1));
        }
        // Try plain number
        Matcher numMatcher = Pattern.compile("\\b(\\d+)\\b").matcher(input);
        if (numMatcher.find()) {
            return Long.parseLong(numMatcher.group(1));
        }
        return null;
    }

    private List<Long> extractProductIds(String input) {
        List<Long> ids = new ArrayList<>();
        Matcher matcher = Pattern.compile("\\b(\\d+)\\b").matcher(input);
        while (matcher.find()) {
            ids.add(Long.parseLong(matcher.group(1)));
        }
        return ids;
    }
}
