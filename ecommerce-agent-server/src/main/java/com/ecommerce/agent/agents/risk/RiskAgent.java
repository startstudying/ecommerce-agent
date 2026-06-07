package com.ecommerce.agent.agents.risk;

import com.ecommerce.agent.agents.BaseAgent;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.service.RiskControlService;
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
 * RiskAgent - 风控Agent
 * 职责：异常订单分析、Prompt Injection 检测、退款风险分析
 * 可调用：RiskControlService, SkillTool (ORDER_RISK_ANALYSIS)
 * 注意：只给风险建议，最终阻断由 RiskControlService 决定
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RiskAgent extends BaseAgent {

    private final RiskControlService riskControlService;
    private final SkillTool skillTool;

    @Override
    public String getAgentName() {
        return "RiskAgent";
    }

    @Override
    public String getAgentDescription() {
        return "风控Agent，负责异常检测、风险分析";
    }

    @Override
    public List<String> getAvailableTools() {
        return Collections.emptyList();
    }

    @Override
    public List<String> getAvailableSkills() {
        return Collections.singletonList("ORDER_RISK_ANALYSIS");
    }

    @Override
    public AgentResult execute(String userInput, Map<String, Object> context) {
        log.info("RiskAgent executing request: {}", userInput);

        AgentResult result = new AgentResult();
        result.setAgentName(getAgentName());
        result.setRequestId(generateRequestId());
        List<String> toolCalls = new ArrayList<>();

        try {
            String input = userInput.trim();

            // 1. Prompt Injection detection
            if (isPromptInjectionCheckIntent(input)) {
                return handlePromptInjectionCheck(input, toolCalls, result);
            }

            // 2. Order risk analysis
            if (isOrderRiskIntent(input)) {
                return handleOrderRiskAnalysis(input, context, toolCalls, result);
            }

            // 3. Refund risk analysis
            if (isRefundRiskIntent(input)) {
                return handleRefundRiskAnalysis(input, context, toolCalls, result);
            }

            // 4. General risk check - run prompt injection check and provide advisory
            return handleGeneralRiskCheck(input, context, toolCalls, result);

        } catch (Exception e) {
            log.error("RiskAgent execution failed: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setMessage("抱歉，风控分析时出现错误，请稍后再试。");
            result.setErrorMessage(e.getMessage());
            return result;
        }
    }

    private AgentResult handlePromptInjectionCheck(String input, List<String> toolCalls, AgentResult result) {
        // Extract the actual content to check (remove the "check" prefix)
        String contentToCheck = input
                .replaceAll("(检查|检测|分析|是否有|注入|prompt.?injection)", "")
                .trim();
        if (contentToCheck.isEmpty()) {
            contentToCheck = input;
        }

        toolCalls.add("RiskControlService.checkPromptInjection");
        boolean isInjection = riskControlService.checkPromptInjection(contentToCheck);

        StringBuilder reply = new StringBuilder();
        if (isInjection) {
            reply.append("[WARNING] 检测到潜在的 Prompt Injection 风险！\n\n");
            reply.append("分析结果：该输入包含可疑的指令注入模式。\n");
            reply.append("建议：拒绝执行该请求，并提醒用户不要尝试绕过系统规则。");
            result.setNeedConfirm(true);
            result.setConfirmActionType("RISK_BLOCK");
        } else {
            reply.append("[OK] 未检测到 Prompt Injection 风险。\n\n");
            reply.append("分析结果：该输入内容正常，未发现可疑的指令注入模式。");
        }

        result.setSuccess(true);
        result.setMessage(reply.toString());
        result.setReply(reply.toString());
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleOrderRiskAnalysis(String input, Map<String, Object> context,
                                                 List<String> toolCalls, AgentResult result) {
        Long userId = context != null ? (Long) context.get("userId") : null;

        // Use skill for AI-based order risk analysis
        toolCalls.add("SkillTool.analyzeOrderRisk");
        String customerHistory = userId != null ? "userId=" + userId : "未知用户";
        String analysis = skillTool.analyzeOrderRisk(input, customerHistory);

        // Also run service-level checks
        StringBuilder serviceChecks = new StringBuilder();
        if (userId != null) {
            toolCalls.add("RiskControlService.checkFrequentOrderDraft");
            boolean frequentDraft = riskControlService.checkFrequentOrderDraft(userId);
            if (frequentDraft) {
                serviceChecks.append("[ALERT] 检测到高频创建订单草稿行为\n");
            }

            toolCalls.add("RiskControlService.checkFrequentCancel");
            boolean frequentCancel = riskControlService.checkFrequentCancel(userId);
            if (frequentCancel) {
                serviceChecks.append("[ALERT] 检测到高频取消订单行为\n");
            }
        }

        StringBuilder reply = new StringBuilder();
        if (serviceChecks.length() > 0) {
            reply.append("【风控系统检测结果】\n").append(serviceChecks).append("\n");
        }
        reply.append("【AI风险分析】\n").append(analysis);

        result.setSuccess(true);
        result.setMessage(reply.toString());
        result.setReply(reply.toString());
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleRefundRiskAnalysis(String input, Map<String, Object> context,
                                                  List<String> toolCalls, AgentResult result) {
        Long userId = context != null ? (Long) context.get("userId") : null;

        StringBuilder reply = new StringBuilder();

        // Check frequent refund pattern
        if (userId != null) {
            toolCalls.add("RiskControlService.checkFrequentRefund");
            boolean frequentRefund = riskControlService.checkFrequentRefund(userId);
            if (frequentRefund) {
                reply.append("[ALERT] 检测到高频退款行为，建议人工审核\n\n");
                result.setNeedConfirm(true);
                result.setConfirmActionType("REFUND_REVIEW");
            } else {
                reply.append("[OK] 退款频率正常\n\n");
            }
        }

        // Use skill for AI-based analysis
        toolCalls.add("SkillTool.analyzeOrderRisk");
        String analysis = skillTool.analyzeOrderRisk("退款风险分析: " + input,
                userId != null ? "userId=" + userId : "未知用户");
        reply.append("【退款风险评估】\n").append(analysis);

        result.setSuccess(true);
        result.setMessage(reply.toString());
        result.setReply(reply.toString());
        result.setToolCallNames(toolCalls);
        return result;
    }

    private AgentResult handleGeneralRiskCheck(String input, Map<String, Object> context,
                                                List<String> toolCalls, AgentResult result) {
        StringBuilder reply = new StringBuilder();

        // 1. Prompt injection check
        toolCalls.add("RiskControlService.checkPromptInjection");
        boolean isInjection = riskControlService.checkPromptInjection(input);
        if (isInjection) {
            reply.append("[WARNING] 检测到潜在的 Prompt Injection 风险！\n\n");
            result.setNeedConfirm(true);
            result.setConfirmActionType("RISK_BLOCK");
        } else {
            reply.append("[OK] 未检测到 Prompt Injection 风险。\n\n");
        }

        // 2. User-level checks
        Long userId = context != null ? (Long) context.get("userId") : null;
        if (userId != null) {
            boolean frequentDraft = riskControlService.checkFrequentOrderDraft(userId);
            boolean frequentCancel = riskControlService.checkFrequentCancel(userId);
            boolean frequentRefund = riskControlService.checkFrequentRefund(userId);

            if (frequentDraft || frequentCancel || frequentRefund) {
                reply.append("【行为风险提示】\n");
                if (frequentDraft) reply.append("- 高频创建订单草稿\n");
                if (frequentCancel) reply.append("- 高频取消订单\n");
                if (frequentRefund) reply.append("- 高频退款\n");
                reply.append("\n建议关注该用户行为模式。");
            } else {
                reply.append("[OK] 用户行为正常，未检测到异常模式。");
            }
        }

        result.setSuccess(true);
        result.setMessage(reply.toString());
        result.setReply(reply.toString());
        result.setToolCallNames(toolCalls);
        return result;
    }

    // --- Intent detection helpers ---

    private boolean isPromptInjectionCheckIntent(String input) {
        return input.contains("注入") || input.contains("injection") || input.contains("注入检测")
                || input.contains("prompt attack");
    }

    private boolean isOrderRiskIntent(String input) {
        return (input.contains("订单") || input.contains("下单"))
                && (input.contains("风险") || input.contains("异常") || input.contains("分析"));
    }

    private boolean isRefundRiskIntent(String input) {
        return input.contains("退款") && (input.contains("风险") || input.contains("异常") || input.contains("分析"));
    }
}
