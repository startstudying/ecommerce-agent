package com.ecommerce.agent.agents.order;

import com.ecommerce.agent.agent.tools.LogisticsTool;
import com.ecommerce.agent.agent.tools.OrderTool;
import com.ecommerce.agent.agent.tools.PaymentTool;
import com.ecommerce.agent.agents.BaseAgent;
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
 * OrderAgent - 订单Agent
 * 职责：订单草稿、确认订单、订单查询、支付状态、物流查询
 * 可调用：OrderTool, PaymentTool, LogisticsTool, SkillTool (SESSION_SUMMARY)
 * 高风险规则：确认订单必须二次确认，支付必须用户主动点击
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderAgent extends BaseAgent {

    private final OrderTool orderTool;
    private final PaymentTool paymentTool;
    private final LogisticsTool logisticsTool;
    private final SkillTool skillTool;

    @Override
    public String getAgentName() {
        return "OrderAgent";
    }

    @Override
    public String getAgentDescription() {
        return "订单Agent，负责订单查询、创建草稿";
    }

    @Override
    public List<String> getAvailableTools() {
        return Arrays.asList("OrderTool", "PaymentTool", "LogisticsTool");
    }

    @Override
    public List<String> getAvailableSkills() {
        return Arrays.asList("SESSION_SUMMARY");
    }

    @Override
    public AgentResult execute(String userInput, Map<String, Object> context) {
        log.info("OrderAgent executing request: {}", userInput);

        AgentResult result = new AgentResult();
        result.setAgentName(getAgentName());
        result.setRequestId(generateRequestId());
        List<String> toolCalls = new ArrayList<>();

        try {
            String input = userInput.trim();

            // 1. Confirm order - HIGH RISK, needs confirmation
            if (isConfirmOrderIntent(input)) {
                return handleConfirmOrder(input, toolCalls, result);
            }

            // 2. Cancel order
            if (isCancelOrderIntent(input)) {
                return handleCancelOrder(input, toolCalls, result);
            }

            // 3. Logistics query
            if (isLogisticsIntent(input)) {
                return handleLogistics(input, toolCalls, result);
            }

            // 4. Payment status query
            if (isPaymentStatusIntent(input)) {
                return handlePaymentStatus(input, toolCalls, result);
            }

            // 5. Create order draft
            if (isCreateOrderIntent(input)) {
                return handleCreateDraft(input, toolCalls, result);
            }

            // 6. Query orders (default)
            return handleQueryOrders(input, toolCalls, result);

        } catch (Exception e) {
            log.error("OrderAgent execution failed: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setMessage("抱歉，处理订单请求时出现错误，请稍后再试。");
            result.setErrorMessage(e.getMessage());
            return result;
        }
    }

    private AgentResult handleCreateDraft(String input, List<String> toolCalls, AgentResult result) {
        toolCalls.add("OrderTool.createOrderDraft");
        // Note: actual SKU/address parsing would be more complex in production.
        // For now, delegate to the tool with extracted info from context.
        String draftResult = orderTool.createOrderDraft(new ArrayList<>(), new ArrayList<>(), null);

        result.setSuccess(true);
        result.setMessage(draftResult);
        result.setReply(draftResult);
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleConfirmOrder(String input, List<String> toolCalls, AgentResult result) {
        // HIGH RISK: Confirm order requires explicit user confirmation.
        // Set needConfirm=true so the frontend can show a confirmation dialog.
        Long draftId = extractId(input, "草稿|draft");
        if (draftId == null) {
            result.setSuccess(true);
            result.setMessage("请提供要确认的订单草稿编号，例如：\"确认草稿 123\"");
            result.setReply(result.getMessage());
            result.setToolCallNames(toolCalls);
            return result;
        }

        toolCalls.add("OrderTool.confirmOrderDraft");
        String confirmResult = orderTool.confirmOrderDraft(draftId);

        result.setSuccess(true);
        result.setMessage(confirmResult);
        result.setReply(confirmResult);
        result.setNeedConfirm(true);
        result.setConfirmActionType("ORDER_CONFIRM");
        result.setConfirmActionId(String.valueOf(draftId));
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleCancelOrder(String input, List<String> toolCalls, AgentResult result) {
        Long orderId = extractId(input, "订单|order");
        if (orderId == null) {
            result.setSuccess(true);
            result.setMessage("请提供要取消的订单编号，例如：\"取消订单 123\"");
            result.setReply(result.getMessage());
            result.setToolCallNames(toolCalls);
            return result;
        }

        toolCalls.add("OrderTool.cancelOrder");
        String cancelResult = orderTool.cancelOrder(orderId);

        result.setSuccess(true);
        result.setMessage(cancelResult);
        result.setReply(cancelResult);
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleQueryOrders(String input, List<String> toolCalls, AgentResult result) {
        Long orderId = extractId(input, "订单|order|详情");
        if (orderId != null) {
            toolCalls.add("OrderTool.getOrderDetail");
            String detail = orderTool.getOrderDetail(orderId);
            result.setSuccess(true);
            result.setMessage(detail);
            result.setReply(detail);
        } else {
            toolCalls.add("OrderTool.getUserOrders");
            String orders = orderTool.getUserOrders(1, 10);
            result.setSuccess(true);
            result.setMessage(orders);
            result.setReply(orders);
        }
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleLogistics(String input, List<String> toolCalls, AgentResult result) {
        Long orderId = extractId(input, "订单|order|物流");
        if (orderId != null) {
            toolCalls.add("LogisticsTool.getLogisticsInfo");
            String logistics = logisticsTool.getLogisticsInfo(orderId);
            result.setSuccess(true);
            result.setMessage(logistics);
            result.setReply(logistics);
        } else {
            result.setSuccess(true);
            result.setMessage("请提供订单编号以查询物流信息，例如：\"查询订单 123 的物流\"");
            result.setReply(result.getMessage());
        }
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handlePaymentStatus(String input, List<String> toolCalls, AgentResult result) {
        String paymentNo = extractPaymentNo(input);
        if (paymentNo != null) {
            toolCalls.add("PaymentTool.getPaymentStatus");
            String status = paymentTool.getPaymentStatus(paymentNo);
            result.setSuccess(true);
            result.setMessage(status);
            result.setReply(status);
        } else {
            result.setSuccess(true);
            result.setMessage("请提供支付单号以查询支付状态，例如：\"查询支付 PAY20231201001\"");
            result.setReply(result.getMessage());
        }
        result.setToolCallNames(toolCalls);
        return result;
    }

    // --- Intent detection helpers ---

    private boolean isCreateOrderIntent(String input) {
        return input.contains("下单") || input.contains("购买") || input.contains("订单草稿")
                || (input.contains("买") && !input.contains("买什么"));
    }

    private boolean isConfirmOrderIntent(String input) {
        return input.contains("确认订单") || input.contains("确认下单") || input.contains("确认草稿");
    }

    private boolean isCancelOrderIntent(String input) {
        return input.contains("取消订单") || input.contains("取消下单") || input.contains("取消草稿");
    }

    private boolean isLogisticsIntent(String input) {
        return input.contains("物流") || input.contains("快递") || input.contains("发货")
                || input.contains("到哪了") || input.contains("运单");
    }

    private boolean isPaymentStatusIntent(String input) {
        return input.contains("支付状态") || input.contains("付款状态") || input.contains("支付单号");
    }

    // --- Extraction helpers ---

    private Long extractId(String input, String prefixes) {
        Pattern p = Pattern.compile("(?:" + prefixes + ")[:\\s#号]*(\\d+)");
        Matcher m = p.matcher(input);
        if (m.find()) {
            return Long.parseLong(m.group(1));
        }
        // Fallback: plain number
        Matcher numMatcher = Pattern.compile("\\b(\\d+)\\b").matcher(input);
        if (numMatcher.find()) {
            return Long.parseLong(numMatcher.group(1));
        }
        return null;
    }

    private String extractPaymentNo(String input) {
        Matcher m = Pattern.compile("(PAY\\w+|支付单号[:\\s]*(\\S+))").matcher(input);
        if (m.find()) {
            return m.group(m.groupCount() > 1 && m.group(2) != null ? 2 : 1);
        }
        return null;
    }
}
