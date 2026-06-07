package com.ecommerce.agent.agents.aftersale;

import com.ecommerce.agent.agent.tools.AfterSaleTool;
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
 * AfterSaleAgent - 售后Agent
 * 职责：售后咨询、售后申请、售后进度查询
 * 可调用：AfterSaleTool, RagKnowledgeTool, SkillTool (AFTER_SALE_REVIEW)
 * 注意：after-sale-review 只能给建议，不能直接退款
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AfterSaleAgent extends BaseAgent {

    private final AfterSaleTool afterSaleTool;
    private final RagKnowledgeTool ragKnowledgeTool;
    private final SkillTool skillTool;

    @Override
    public String getAgentName() {
        return "AfterSaleAgent";
    }

    @Override
    public String getAgentDescription() {
        return "售后Agent，负责退款、退货、售后咨询";
    }

    @Override
    public List<String> getAvailableTools() {
        return Arrays.asList("AfterSaleTool", "RagKnowledgeTool");
    }

    @Override
    public List<String> getAvailableSkills() {
        return Arrays.asList("AFTER_SALE_REVIEW");
    }

    @Override
    public AgentResult execute(String userInput, Map<String, Object> context) {
        log.info("AfterSaleAgent executing request: {}", userInput);

        AgentResult result = new AgentResult();
        result.setAgentName(getAgentName());
        result.setRequestId(generateRequestId());
        List<String> toolCalls = new ArrayList<>();

        try {
            String input = userInput.trim();

            // 1. Apply for return/refund (退货退款)
            if (isReturnRefundIntent(input)) {
                return handleReturnRefund(input, toolCalls, result);
            }

            // 2. Apply for exchange (换货)
            if (isExchangeIntent(input)) {
                return handleExchange(input, toolCalls, result);
            }

            // 3. Apply for simple refund (退款, 未发货)
            if (isRefundIntent(input)) {
                return handleRefund(input, toolCalls, result);
            }

            // 4. Query after-sale detail
            if (isQueryAfterSaleIntent(input)) {
                return handleQueryAfterSale(input, toolCalls, result);
            }

            // 5. List user's after-sales
            if (isListAfterSaleIntent(input)) {
                return handleListAfterSales(toolCalls, result);
            }

            // 6. After-sale consultation - use knowledge base + skill for advice
            return handleConsultation(input, toolCalls, result);

        } catch (Exception e) {
            log.error("AfterSaleAgent execution failed: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setMessage("抱歉，处理售后请求时出现错误，请稍后再试。");
            result.setErrorMessage(e.getMessage());
            return result;
        }
    }

    private AgentResult handleRefund(String input, List<String> toolCalls, AgentResult result) {
        Long orderItemId = extractId(input, "商品|订单商品|item|orderItem");
        String reason = extractReason(input);

        if (orderItemId == null) {
            result.setSuccess(true);
            result.setMessage("请提供要退款的订单商品ID和退款原因，例如：\"退款 商品123 质量问题\"");
            result.setReply(result.getMessage());
            result.setToolCallNames(toolCalls);
            return result;
        }

        toolCalls.add("AfterSaleTool.applyRefund");
        String refundResult = afterSaleTool.applyRefund(orderItemId, reason);

        result.setSuccess(true);
        result.setMessage(refundResult);
        result.setReply(refundResult);
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleReturnRefund(String input, List<String> toolCalls, AgentResult result) {
        Long orderItemId = extractId(input, "商品|订单商品|item|orderItem");
        String reason = extractReason(input);

        if (orderItemId == null) {
            result.setSuccess(true);
            result.setMessage("请提供要退货退款的订单商品ID和退货原因，例如：\"退货退款 商品123 质量问题\"");
            result.setReply(result.getMessage());
            result.setToolCallNames(toolCalls);
            return result;
        }

        toolCalls.add("AfterSaleTool.applyReturnRefund");
        String returnResult = afterSaleTool.applyReturnRefund(orderItemId, reason, reason);

        result.setSuccess(true);
        result.setMessage(returnResult);
        result.setReply(returnResult);
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleExchange(String input, List<String> toolCalls, AgentResult result) {
        Long orderItemId = extractId(input, "商品|订单商品|item|orderItem");
        String reason = extractReason(input);

        if (orderItemId == null) {
            result.setSuccess(true);
            result.setMessage("请提供要换货的订单商品ID和换货原因，例如：\"换货 商品123 尺码不合适\"");
            result.setReply(result.getMessage());
            result.setToolCallNames(toolCalls);
            return result;
        }

        toolCalls.add("AfterSaleTool.applyExchange");
        String exchangeResult = afterSaleTool.applyExchange(orderItemId, null, reason);

        result.setSuccess(true);
        result.setMessage(exchangeResult);
        result.setReply(exchangeResult);
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleQueryAfterSale(String input, List<String> toolCalls, AgentResult result) {
        Long afterSaleId = extractId(input, "售后|afterSale|单号");
        if (afterSaleId != null) {
            toolCalls.add("AfterSaleTool.getAfterSaleDetail");
            String detail = afterSaleTool.getAfterSaleDetail(afterSaleId);
            result.setSuccess(true);
            result.setMessage(detail);
            result.setReply(detail);
        } else {
            return handleListAfterSales(toolCalls, result);
        }
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleListAfterSales(List<String> toolCalls, AgentResult result) {
        toolCalls.add("AfterSaleTool.getUserAfterSales");
        String list = afterSaleTool.getUserAfterSales();
        result.setSuccess(true);
        result.setMessage(list);
        result.setReply(list);
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleConsultation(String input, List<String> toolCalls, AgentResult result) {
        StringBuilder reply = new StringBuilder();

        // 1. Check knowledge base for after-sale policies
        try {
            toolCalls.add("RagKnowledgeTool.searchShopKnowledge");
            String knowledge = ragKnowledgeTool.searchShopKnowledge("售后政策 " + input);
            if (!knowledge.isEmpty() && !knowledge.contains("没有找到") && !knowledge.contains("不可用")) {
                reply.append("【售后政策参考】\n").append(knowledge).append("\n\n");
            }
        } catch (Exception e) {
            log.debug("Knowledge search failed: {}", e.getMessage());
        }

        // 2. Use skill for after-sale review advice (advisory only, cannot directly refund)
        try {
            toolCalls.add("SkillTool.reviewAfterSaleApplication");
            String advice = skillTool.reviewAfterSaleApplication("售后咨询", input, "未知");
            if (!advice.startsWith("[Error]")) {
                reply.append("【售后建议】\n").append(advice);
            }
        } catch (Exception e) {
            log.debug("After-sale review skill failed: {}", e.getMessage());
        }

        if (reply.length() == 0) {
            reply.append("您好，关于您的售后问题，请问具体是以下哪种情况？\n")
                 .append("1. 退款（未发货订单）\n")
                 .append("2. 退货退款（已发货订单）\n")
                 .append("3. 换货\n")
                 .append("4. 查询售后进度\n\n")
                 .append("请告诉我具体需求和订单商品ID，我将为您处理。");
        }

        result.setSuccess(true);
        result.setMessage(reply.toString());
        result.setReply(reply.toString());
        result.setToolCallNames(toolCalls);
        return result;
    }

    // --- Intent detection helpers ---

    private boolean isRefundIntent(String input) {
        return (input.contains("退款") && !input.contains("退货")) || input.contains("退钱");
    }

    private boolean isReturnRefundIntent(String input) {
        return input.contains("退货退款") || (input.contains("退货") && input.contains("退款"));
    }

    private boolean isExchangeIntent(String input) {
        return input.contains("换货") || input.contains("换一个") || input.contains("更换");
    }

    private boolean isQueryAfterSaleIntent(String input) {
        return input.contains("售后进度") || input.contains("售后详情") || input.contains("售后状态")
                || (input.contains("查询") && input.contains("售后"));
    }

    private boolean isListAfterSaleIntent(String input) {
        return (input.contains("我的售后") || input.contains("售后列表") || input.contains("售后记录"))
                || (input.contains("查看") && input.contains("售后"));
    }

    // --- Extraction helpers ---

    private Long extractId(String input, String prefixes) {
        Pattern p = Pattern.compile("(?:" + prefixes + ")[:\\s#号IDid]*(\\d+)");
        Matcher m = p.matcher(input);
        if (m.find()) {
            return Long.parseLong(m.group(1));
        }
        Matcher numMatcher = Pattern.compile("\\b(\\d+)\\b").matcher(input);
        if (numMatcher.find()) {
            return Long.parseLong(numMatcher.group(1));
        }
        return null;
    }

    private String extractReason(String input) {
        // Try to extract reason after common keywords
        Pattern p = Pattern.compile("(?:原因|理由|因为)[:\\s]*(.+?)(?:\\s*$|[。！])");
        Matcher m = p.matcher(input);
        if (m.find()) {
            return m.group(1).trim();
        }
        // Remove action keywords and use the remainder as reason
        String cleaned = input.replaceAll("(退款|退货|换货|申请|帮我|请|售后|商品|\\d+)", "").trim();
        return cleaned.isEmpty() ? "用户申请售后" : cleaned;
    }
}
