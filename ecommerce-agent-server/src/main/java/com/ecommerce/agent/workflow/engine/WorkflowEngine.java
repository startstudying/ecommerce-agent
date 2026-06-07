package com.ecommerce.agent.workflow.engine;

import com.alibaba.fastjson2.JSON;
import com.ecommerce.agent.agents.aftersale.AfterSaleAgent;
import com.ecommerce.agent.agents.customerservice.CustomerServiceAgent;
import com.ecommerce.agent.agents.knowledge.KnowledgeAgent;
import com.ecommerce.agent.agents.marketing.MarketingAgent;
import com.ecommerce.agent.agents.order.OrderAgent;
import com.ecommerce.agent.agents.risk.RiskAgent;
import com.ecommerce.agent.agents.router.RouterAgent;
import com.ecommerce.agent.agents.sales.SalesAgent;
import com.ecommerce.agent.common.dto.agent.AgentResult;
import com.ecommerce.agent.common.dto.agent.RouterResult;
import com.ecommerce.agent.workflow.dto.WorkflowResult;
import com.ecommerce.agent.workflow.entity.WorkflowRunLog;
import com.ecommerce.agent.workflow.entity.WorkflowStepLog;
import com.ecommerce.agent.workflow.service.WorkflowRunLogService;
import com.ecommerce.agent.workflow.service.WorkflowStepLogService;
import com.ecommerce.agent.service.RiskControlService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 多 Agent 编排引擎（核心）。
 *
 * <p>流程：接收输入 → 调用 RouterAgent 路由 → 根据 targetAgent 调用专业 Agent → 汇总结果。
 *
 * <p>限制：
 * <ul>
 *   <li>单次最多调用 1 个专业 Agent</li>
 *   <li>每个 Agent 最多 5 次工具调用</li>
 *   <li>总超时 60 秒</li>
 *   <li>防循环：同一 Agent 不重复调用</li>
 *   <li>失败降级：Agent 执行失败时返回友好错误</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WorkflowEngine {

    private static final long DEFAULT_TIMEOUT_MS = 60000L;
    private static final int DEFAULT_MAX_TOOL_CALLS = 5;

    private final RouterAgent routerAgent;
    @Qualifier("workflowSalesAgent")
    private final SalesAgent salesAgent;
    private final OrderAgent orderAgent;
    private final AfterSaleAgent afterSaleAgent;
    private final KnowledgeAgent knowledgeAgent;
    private final MarketingAgent marketingAgent;
    private final RiskAgent riskAgent;
    private final CustomerServiceAgent customerServiceAgent;
    private final WorkflowRunLogService workflowRunLogService;
    private final WorkflowStepLogService workflowStepLogService;
    private final RiskControlService riskControlService;

    public WorkflowResult execute(String userInput, Long userId, Long sessionId) {
        // 1. 初始化上下文
        WorkflowContext ctx = new WorkflowContext();
        ctx.setUserInput(userInput);
        ctx.setUserId(userId);
        ctx.setSessionId(sessionId);
        ctx.setTenantId(TenantContextHolder.getTenantId());
        ctx.setShopId(TenantContextHolder.getShopId());
        ctx.setMaxToolCalls(DEFAULT_MAX_TOOL_CALLS);
        ctx.setTimeoutMs(DEFAULT_TIMEOUT_MS);

        // 防循环：已调用过的 Agent 名称集合
        Set<String> calledAgents = new HashSet<>();

        log.info("[{}] Workflow started for user={}, session={}, input={}",
                ctx.getRequestId(), userId, sessionId, userInput);

        WorkflowResult result = new WorkflowResult();
        result.setRequestId(ctx.getRequestId());

        Long runLogId = null;

        try {
            // 2. 保存初始运行日志
            runLogId = saveInitialRunLog(ctx);

            // 3. 检查总超时
            if (ctx.isTimedOut()) {
                throw new RuntimeException("Workflow timeout exceeded: " + ctx.getElapsedMs() + "ms");
            }

            // ===== ROUTER 步骤 =====
            long routerStart = System.currentTimeMillis();
            recordStep(ctx, runLogId, 1, "RouterAgent", "ROUTER", userInput, null, null, null);

            RouterResult routerResult;
            try {
                routerResult = routerAgent.route(userInput);
                ctx.setRouterResult(routerResult);
            } catch (Exception e) {
                log.error("[{}] RouterAgent failed: {}", ctx.getRequestId(), e.getMessage());
                recordStep(ctx, runLogId, 1, "RouterAgent", "ROUTER", userInput, null, 0, e.getMessage());
                result.setSuccess(false);
                result.setErrorMessage("路由失败: " + e.getMessage());
                result.setReply("抱歉，系统路由出现异常，请稍后再试。");
                finishRunLog(ctx, runLogId, result);
                return result;
            }

            long routerCost = System.currentTimeMillis() - routerStart;
            recordStep(ctx, runLogId, 1, "RouterAgent", "ROUTER", userInput,
                    JSON.toJSONString(routerResult), 1, null);

            // 记录轻量步骤
            ctx.addStep(WorkflowStep.of(1, "RouterAgent", "ROUTER",
                    userInput, routerResult, true, null, routerCost));

            log.info("[{}] Routed to intent={}, agent={}, risk={}",
                    ctx.getRequestId(), routerResult.getIntent(),
                    routerResult.getTargetAgent(), routerResult.getRiskLevel());

            // 4. 检查风险等级
            String riskLevelStr = routerResult.getRiskLevel();
            boolean isHighRisk = "HIGH".equalsIgnoreCase(riskLevelStr);

            // 5. 确定目标 Agent（防循环：如果已调用则降级到 CustomerServiceAgent）
            String targetAgentName = routerResult.getTargetAgent();
            if (targetAgentName == null || "UNKNOWN".equalsIgnoreCase(routerResult.getIntent())) {
                targetAgentName = "CustomerServiceAgent";
                log.info("[{}] Unknown intent, routing to CustomerServiceAgent", ctx.getRequestId());
            }

            if (calledAgents.contains(targetAgentName)) {
                log.warn("[{}] Agent {} already called, avoiding loop. Falling back to CustomerServiceAgent",
                        ctx.getRequestId(), targetAgentName);
                targetAgentName = "CustomerServiceAgent";
            }

            // 6. 超时检查（Agent 执行前）
            if (ctx.isTimedOut()) {
                log.error("[{}] Timeout before agent dispatch: {}ms", ctx.getRequestId(), ctx.getElapsedMs());
                result.setSuccess(false);
                result.setErrorMessage("执行超时");
                result.setReply("抱歉，处理时间过长，请稍后再试。");
                finishRunLog(ctx, runLogId, result);
                return result;
            }

            // ===== AGENT 执行步骤 =====
            long agentStart = System.currentTimeMillis();
            calledAgents.add(targetAgentName);
            recordStep(ctx, runLogId, 2, targetAgentName, "AGENT_EXEC", userInput, null, null, null);

            AgentResult agentResult;
            try {
                agentResult = dispatchToAgent(targetAgentName, userInput, ctx);
                ctx.setAgentResult(agentResult);
            } catch (Exception e) {
                log.error("[{}] Agent {} failed: {}", ctx.getRequestId(), targetAgentName, e.getMessage());
                recordStep(ctx, runLogId, 2, targetAgentName, "AGENT_EXEC", userInput, null, 0, e.getMessage());

                // 失败降级：返回友好错误
                result.setSuccess(false);
                result.setErrorMessage("Agent执行失败: " + e.getMessage());
                result.setReply("抱歉，处理您的请求时遇到了问题，请稍后再试或联系人工客服。");
                result.setRouterResult(routerResult);
                result.setSteps(ctx.getSteps());
                result.setTotalCostMs(ctx.getElapsedMs());
                finishRunLog(ctx, runLogId, result);
                return result;
            }

            long agentCost = System.currentTimeMillis() - agentStart;
            recordStep(ctx, runLogId, 2, targetAgentName, "AGENT_EXEC", userInput,
                    JSON.toJSONString(agentResult), 1, null);

            // 记录轻量步骤
            ctx.addStep(WorkflowStep.of(2, targetAgentName, "AGENT_EXEC",
                    userInput, agentResult,
                    agentResult.getSuccess() != null ? agentResult.getSuccess() : true,
                    agentResult.getErrorMessage(), agentCost));

            // 7. 构建最终回复
            String finalReply = buildReply(agentResult, isHighRisk);
            ctx.setFinalReply(finalReply);

            // 8. 构建 WorkflowResult
            result.setSuccess(agentResult.getSuccess() != null ? agentResult.getSuccess() : true);
            result.setFinalResult(agentResult.getResult());
            result.setSteps(ctx.getSteps());
            result.setTotalCostMs(ctx.getElapsedMs());
            result.setRouterResult(routerResult);

            // 兼容字段
            result.setIntent(routerResult.getIntent());
            result.setTargetAgent(targetAgentName);
            result.setReply(finalReply);
            result.setToolCalls(agentResult.getToolCallNames());
            result.setRiskLevel(riskLevelStr);
            result.setNeedHuman(routerResult.getNeedHuman() != null ? routerResult.getNeedHuman() : false);
            result.setCostMs(ctx.getElapsedMs());

            log.info("[{}] Workflow completed in {}ms", ctx.getRequestId(), ctx.getElapsedMs());

        } catch (Exception e) {
            log.error("[{}] Workflow error: {}", ctx.getRequestId(), e.getMessage(), e);
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
            result.setReply("抱歉，我现在无法处理您的请求，请稍后再试。");
            result.setSteps(ctx.getSteps());
            result.setTotalCostMs(ctx.getElapsedMs());
        }

        // 9. 保存最终运行日志和步骤日志
        finishRunLog(ctx, runLogId, result);

        return result;
    }

    /**
     * 分发请求到指定 Agent。
     */
    private AgentResult dispatchToAgent(String targetAgentName, String userInput, WorkflowContext ctx) {
        Map<String, Object> context = new HashMap<>();
        context.put("requestId", ctx.getRequestId());
        context.put("userId", ctx.getUserId());
        context.put("sessionId", ctx.getSessionId());
        context.put("tenantId", ctx.getTenantId());
        context.put("shopId", ctx.getShopId());

        switch (targetAgentName) {
            case "SalesAgent":
                return salesAgent.execute(userInput, context);
            case "OrderAgent":
                return orderAgent.execute(userInput, context);
            case "AfterSaleAgent":
                return afterSaleAgent.execute(userInput, context);
            case "KnowledgeAgent":
                return knowledgeAgent.execute(userInput, context);
            case "MarketingAgent":
                return marketingAgent.execute(userInput, context);
            case "RiskAgent":
                return riskAgent.execute(userInput, context);
            case "CustomerServiceAgent":
                return customerServiceAgent.execute(userInput, context);
            default:
                log.warn("Unknown agent {}, falling back to CustomerServiceAgent", targetAgentName);
                return customerServiceAgent.execute(userInput, context);
        }
    }

    /**
     * 构建最终回复文本，高风险操作附加免责声明。
     */
    private String buildReply(AgentResult agentResult, boolean isHighRisk) {
        StringBuilder reply = new StringBuilder();

        if (agentResult.getReply() != null && !agentResult.getReply().isEmpty()) {
            reply.append(agentResult.getReply());
        } else if (agentResult.getMessage() != null && !agentResult.getMessage().isEmpty()) {
            reply.append(agentResult.getMessage());
        } else {
            reply.append("抱歉，我暂时无法为您提供准确的回复。");
        }

        if (isHighRisk) {
            reply.append("\n\n【系统提示】该操作涉及敏感流程，请您仔细确认信息准确性。如有疑问，请联系人工客服。");
        }

        return reply.toString();
    }

    /**
     * 保存初始运行日志。
     */
    private Long saveInitialRunLog(WorkflowContext ctx) {
        try {
            WorkflowRunLog runLog = new WorkflowRunLog();
            runLog.setTenantId(ctx.getTenantId());
            runLog.setShopId(ctx.getShopId());
            runLog.setUserId(ctx.getUserId());
            runLog.setSessionId(ctx.getSessionId());
            runLog.setWorkflowType("CHAT");
            runLog.setUserInput(ctx.getUserInput());
            runLog.setSuccess(0);
            runLog.setCreatedAt(LocalDateTime.now());
            return workflowRunLogService.saveRunLog(runLog);
        } catch (Exception e) {
            log.error("[{}] Failed to save initial run log: {}", ctx.getRequestId(), e.getMessage());
            return null;
        }
    }

    /**
     * 完成运行日志：更新结果并保存所有步骤日志。
     */
    private void finishRunLog(WorkflowContext ctx, Long runLogId, WorkflowResult result) {
        try {
            if (runLogId != null) {
                String finalResult = JSON.toJSONString(result);
                boolean success = result.getSuccess() != null ? result.getSuccess() : false;
                workflowRunLogService.updateRunLogResult(
                        runLogId, finalResult, success, result.getErrorMessage(), ctx.getElapsedMs());

                // 保存所有步骤日志并关联 workflowRunId
                for (WorkflowStepLog stepLog : ctx.getStepLogs()) {
                    stepLog.setWorkflowRunId(runLogId);
                    workflowStepLogService.saveStepLog(stepLog);
                }
            }
        } catch (Exception e) {
            log.error("[{}] Failed to finish run log: {}", ctx.getRequestId(), e.getMessage());
        }
    }

    /**
     * 记录一个步骤日志（持久化到数据库）。
     */
    private void recordStep(WorkflowContext ctx, Long runLogId, int stepIndex, String agentName,
                            String stepType, String input, String output, Integer success, String errorMessage) {
        WorkflowStepLog stepLog = new WorkflowStepLog();
        stepLog.setStepIndex(stepIndex);
        stepLog.setAgentName(agentName);
        stepLog.setStepType(stepType);
        stepLog.setInputJson(input);
        stepLog.setOutputJson(output);
        stepLog.setSuccess(success);
        stepLog.setErrorMessage(errorMessage);
        stepLog.setCostMs(ctx.getElapsedMs());
        stepLog.setCreatedAt(LocalDateTime.now());
        ctx.addStepLog(stepLog);
    }
}
