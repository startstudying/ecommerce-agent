package com.ecommerce.agent.agents.customerservice;

import com.ecommerce.agent.agents.BaseAgent;
import com.ecommerce.agent.skill.tool.SkillTool;
import com.ecommerce.agent.common.dto.agent.AgentResult;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * CustomerServiceAgent - 客服Agent
 * 职责：人工客服接管建议、会话总结、工单创建建议
 * 可调用：SkillTool (SESSION_SUMMARY, CUSTOMER_SERVICE_REPLY)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerServiceAgent extends BaseAgent {

    private final SkillTool skillTool;

    @Override
    public String getAgentName() {
        return "CustomerServiceAgent";
    }

    @Override
    public String getAgentDescription() {
        return "客服Agent，负责人工服务转接、会话总结";
    }

    @Override
    public List<String> getAvailableTools() {
        return java.util.Collections.emptyList();
    }

    @Override
    public List<String> getAvailableSkills() {
        return Arrays.asList("SESSION_SUMMARY", "CUSTOMER_SERVICE_REPLY");
    }

    @Override
    public AgentResult execute(String userInput, Map<String, Object> context) {
        log.info("CustomerServiceAgent executing request: {}", userInput);

        AgentResult result = new AgentResult();
        result.setAgentName(getAgentName());
        result.setRequestId(generateRequestId());
        List<String> toolCalls = new ArrayList<>();

        try {
            String input = userInput.trim();

            // 1. Session summary request
            if (isSummaryIntent(input)) {
                return handleSessionSummary(input, toolCalls, result);
            }

            // 2. Ticket creation request
            if (isTicketIntent(input)) {
                return handleTicketSuggestion(input, toolCalls, result);
            }

            // 3. Human agent transfer request
            if (isHumanTransferIntent(input)) {
                return handleHumanTransfer(input, toolCalls, result);
            }

            // 4. Default: generate customer service reply
            return handleServiceReply(input, context, toolCalls, result);

        } catch (Exception e) {
            log.error("CustomerServiceAgent execution failed: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setMessage("抱歉，处理客服请求时出现错误，请稍后再试。");
            result.setErrorMessage(e.getMessage());
            return result;
        }
    }

    private AgentResult handleSessionSummary(String input, List<String> toolCalls, AgentResult result) {
        // Extract chat history from input or context
        String chatHistory = extractChatHistory(input);

        toolCalls.add("SkillTool.summarizeChatSession");
        String summary = skillTool.summarizeChatSession(chatHistory);

        StringBuilder reply = new StringBuilder();
        reply.append("【会话总结】\n").append(summary);

        result.setSuccess(true);
        result.setMessage(reply.toString());
        result.setReply(reply.toString());
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleTicketSuggestion(String input, List<String> toolCalls, AgentResult result) {
        // Generate a customer service reply that includes ticket creation advice
        toolCalls.add("SkillTool.generateCustomerServiceReply");
        String serviceReply = skillTool.generateCustomerServiceReply(input, "工单创建请求");

        StringBuilder reply = new StringBuilder();
        reply.append("【工单建议】\n\n");
        reply.append("根据您的问题，建议创建以下工单：\n\n");
        reply.append("工单类型：客户咨询\n");
        reply.append("问题描述：").append(input).append("\n");
        reply.append("优先级：普通\n\n");
        reply.append("【客服回复建议】\n").append(serviceReply);
        reply.append("\n\n如需创建工单，请确认以上信息，我将为您提交。");

        result.setSuccess(true);
        result.setMessage(reply.toString());
        result.setReply(reply.toString());
        result.setNeedConfirm(true);
        result.setConfirmActionType("CREATE_TICKET");
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleHumanTransfer(String input, List<String> toolCalls, AgentResult result) {
        StringBuilder reply = new StringBuilder();
        reply.append("好的，我理解您希望转接人工客服。\n\n");
        reply.append("正在为您查找可用的客服人员...\n\n");
        reply.append("温馨提示：\n");
        reply.append("- 工作时间（9:00-21:00）通常可立即接入\n");
        reply.append("- 非工作时间可能需要排队等待\n");
        reply.append("- 您也可以先描述问题，我将尝试为您解决\n\n");
        reply.append("请稍候，正在为您转接...");

        result.setSuccess(true);
        result.setMessage(reply.toString());
        result.setReply(reply.toString());
        result.setNeedConfirm(true);
        result.setConfirmActionType("HUMAN_TRANSFER");
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleServiceReply(String input, Map<String, Object> context,
                                            List<String> toolCalls, AgentResult result) {
        // Build order context from the conversation context if available
        String orderContext = "";
        if (context != null && context.get("sessionId") != null) {
            orderContext = "sessionId=" + context.get("sessionId");
        }

        toolCalls.add("SkillTool.generateCustomerServiceReply");
        String reply = skillTool.generateCustomerServiceReply(input, orderContext);

        result.setSuccess(true);
        result.setMessage(reply);
        result.setReply(reply);
        result.setToolCallNames(toolCalls);
        return result;
    }

    // --- Intent detection helpers ---

    private boolean isSummaryIntent(String input) {
        return input.contains("总结") || input.contains("摘要") || input.contains("回顾")
                || (input.contains("会话") && (input.contains("总结") || input.contains("记录")));
    }

    private boolean isTicketIntent(String input) {
        return input.contains("工单") || input.contains("创建工单") || input.contains("提交工单")
                || (input.contains("投诉") && (input.contains("单") || input.contains("创建")));
    }

    private boolean isHumanTransferIntent(String input) {
        return input.contains("人工") || input.contains("转人工") || input.contains("找人工")
                || input.contains("真人") || input.contains("客服人员");
    }

    // --- Extraction helpers ---

    private String extractChatHistory(String input) {
        // Try to extract chat history after keywords
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(?:对话|聊天|会话)记录[:\\s]*(.+?)(?:\\s*$)", java.util.regex.Pattern.DOTALL).matcher(input);
        if (m.find()) {
            return m.group(1).trim();
        }
        return input;
    }
}
