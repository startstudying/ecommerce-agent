package com.ecommerce.agent.ai.gateway;

import com.ecommerce.agent.ai.gateway.api.AiGatewayApi;
import com.ecommerce.agent.ai.gateway.guardrail.dto.GuardrailCheckResult;
import com.ecommerce.agent.ai.gateway.guardrail.service.GuardrailService;
import com.ecommerce.agent.ai.gateway.model.ModelGateway;
import com.ecommerce.agent.ai.gateway.model.ModelCallResult;
import com.ecommerce.agent.ai.gateway.prompt.service.PromptRenderService;
import com.ecommerce.agent.ai.gateway.router.ExecutionPath;
import com.ecommerce.agent.ai.gateway.router.FastPathHandler;
import com.ecommerce.agent.ai.gateway.router.IntentClassifier;
import com.ecommerce.agent.ai.gateway.router.RagPathHandler;
import com.ecommerce.agent.ai.gateway.router.ToolPathHandler;
import com.ecommerce.agent.contextpack.ContextPackBuilder;
import com.ecommerce.agent.contextpack.ContextPackRequest;
import com.ecommerce.agent.dto.response.AgentChatResponse;
import com.ecommerce.agent.entity.AiRequestTrace;
import com.ecommerce.agent.service.AgentChatService;
import com.ecommerce.agent.service.RiskControlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.Map;

/**
 * AI Gateway 统一入口
 * 所有 AI 请求先经过此服务，记录 Trace 后再调用原有业务逻辑。
 * 二期新增：PromptRenderService 集成 + MODEL_CALL Trace 步骤。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiGatewayService implements AiGatewayApi {

    private final AgentChatService agentChatService;
    private final AiRequestContextBuilder contextBuilder;
    private final AiTraceService traceService;
    private final AiTraceStepService stepService;
    private final RiskControlService riskControlService;
    private final ModelGateway modelGateway;
    private final PromptRenderService promptRenderService;
    private final GuardrailService guardrailService;
    private final IntentClassifier intentClassifier;
    private final FastPathHandler fastPathHandler;
    private final ToolPathHandler toolPathHandler;
    private final RagPathHandler ragPathHandler;
    private final ContextPackBuilder contextPackBuilder;

    /**
     * 同步聊天（带 Trace）
     */
    public AgentChatResponse chat(Long userId, String sessionId, String message) {
        // 1. 构建上下文
        AiRequestContext ctx = contextBuilder.build(sessionId, message, "CHAT", "WEB");

        // 2. 记录 REQUEST_RECEIVED
        stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_REQUEST_RECEIVED,
                "收到请求", Map.of("message", message, "sessionId", sessionId != null ? sessionId : ""), null, 0);

        // 3. 创建 Trace
        AiRequestTrace trace = traceService.createTrace(ctx);

        // 4. 记录 CONTEXT_BUILT
        stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_CONTEXT_BUILT,
                "上下文构建完成", null,
                Map.of("tenantId", ctx.getTenantId(), "shopId", ctx.getShopId(), "userId", ctx.getUserId()), 0);

        // 5. 尝试从 Prompt Center 获取 system prompt（降级到硬编码）
        String systemPrompt = resolveSystemPrompt(ctx);

        // 6. 输入护栏检查（Guardrail PRE）
        GuardrailCheckResult inputCheck = guardrailService.checkInput(message, ctx.getTenantId(), ctx.getTraceId());
        if (!inputCheck.isPassed()) {
            long latency = System.currentTimeMillis() - System.currentTimeMillis();
            stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_RISK_CHECK,
                    "输入安全检查拦截", Map.of("rule", inputCheck.getMatchedRule(), "action", inputCheck.getAction()),
                    Map.of("reason", inputCheck.getMessage() != null ? inputCheck.getMessage() : "内容安全检查未通过"), 0);
            traceService.updateTraceSuccess(ctx.getTraceId(), inputCheck.getMessage(), 0);
            AgentChatResponse blocked = new AgentChatResponse();
            blocked.setReply(inputCheck.getMessage() != null ? inputCheck.getMessage() : "抱歉，您的消息包含不安全内容，无法处理。");
            return blocked;
        }
        stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_RISK_CHECK,
                "输入安全检查通过", null, Map.of("action", inputCheck.getAction() != null ? inputCheck.getAction() : "PASS"), 0);

        // 6.5 意图分类 — 选择执行路径
        ExecutionPath executionPath = intentClassifier.classify(message, ctx.getTenantId());
        stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_CONTEXT_BUILT,
                "执行路径分类", Map.of("message", message), Map.of("executionPath", executionPath.name()), 0);

        // 6.6 快速路径 — 不经过模型
        if (executionPath != ExecutionPath.AGENT_PATH) {
            long startTime = System.currentTimeMillis();
            AgentChatResponse response;

            switch (executionPath) {
                case FAST_PATH:
                    response = fastPathHandler.handle(message, userId, ctx.getTenantId(), ctx.getTraceId());
                    break;
                case TOOL_PATH:
                    response = toolPathHandler.handle(message, userId, ctx.getTenantId(), ctx.getTraceId());
                    break;
                case RAG_PATH:
                    response = ragPathHandler.handle(message, ctx.getTenantId(), ctx.getShopId(), ctx.getTraceId());
                    break;
                default:
                    // 不应到达，防御性兜底
                    response = new AgentChatResponse();
                    response.setReply("抱歉，系统处理异常，请重试。");
                    break;
            }

            long latency = System.currentTimeMillis() - startTime;

            // 输出护栏检查
            if (response.getReply() != null) {
                GuardrailCheckResult outputCheck = guardrailService.checkOutput(response.getReply(), ctx.getTenantId(), ctx.getTraceId());
                if (!outputCheck.isPassed()) {
                    response.setReply("抱歉，响应内容包含敏感信息，已被安全系统过滤。");
                } else if (outputCheck.getReplacedText() != null) {
                    response.setReply(outputCheck.getReplacedText());
                }
            }

            // 更新 Trace
            traceService.updateTraceSuccess(ctx.getTraceId(), response.getReply(), latency);
            return response;
        }

        // 6.7 AGENT_PATH — 完整 Agent 路径
        long startTime = System.currentTimeMillis();
        try {
            // 7. 构建 Context Pack
            String contextPackContent = buildContextPack(ctx);
            String effectiveMessage = message;
            if (contextPackContent != null && !contextPackContent.isEmpty()) {
                // 将上下文包与系统提示词合并，作为增强消息传给 Agent
                String mergedContext = contextPackContent;
                if (systemPrompt != null && !systemPrompt.isEmpty()) {
                    mergedContext = systemPrompt + "\n\n" + contextPackContent;
                }
                effectiveMessage = mergedContext + "\n\n---\n\n用户消息：" + message;
                stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_CONTEXT_PACK,
                        "上下文包已注入", null,
                        Map.of("packLength", contextPackContent.length(),
                                "systemPromptLength", systemPrompt != null ? systemPrompt.length() : 0,
                                "effectiveMessageLength", effectiveMessage.length()), 0);
            } else if (systemPrompt != null && !systemPrompt.isEmpty()) {
                effectiveMessage = systemPrompt + "\n\n---\n\n用户消息：" + message;
            }

            // 8. 记录 AGENT_CALL
            stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_AGENT_CALL,
                    "调用 Agent", Map.of("message", message), null, 0);

            // 9. 调用原有 AgentChatService
            AgentChatResponse response = agentChatService.chat(userId, sessionId, effectiveMessage);
            long latency = System.currentTimeMillis() - startTime;

            // 9. 输出护栏检查（Guardrail POST）
            if (response.getReply() != null) {
                GuardrailCheckResult outputCheck = guardrailService.checkOutput(response.getReply(), ctx.getTenantId(), ctx.getTraceId());
                if (!outputCheck.isPassed()) {
                    response.setReply("抱歉，响应内容包含敏感信息，已被安全系统过滤。");
                } else if (outputCheck.getReplacedText() != null) {
                    response.setReply(outputCheck.getReplacedText());
                }
            }

            // 10. 记录 MODEL_CALL（记录模型调用信息，实际模型调用在 Agent 内部）
            recordModelCallStep(ctx, systemPrompt);

            // 11. 记录 FINAL_RESPONSE
            stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_FINAL_RESPONSE,
                    "最终响应", null, Map.of("reply", response.getReply() != null ? truncate(response.getReply(), 500) : ""), latency);

            // 12. 更新 Trace 成功
            traceService.updateTraceSuccess(ctx.getTraceId(), response.getReply(), latency);

            return response;
        } catch (Exception e) {
            long latency = System.currentTimeMillis() - startTime;
            log.error("AiGateway chat error: traceId={}", ctx.getTraceId(), e);

            // 记录 ERROR step
            stepService.recordErrorStep(ctx.getTraceId(), AiTraceConstants.STEP_ERROR,
                    "异常", null, e.getMessage(), latency);

            // 更新 Trace 失败
            traceService.updateTraceFailure(ctx.getTraceId(), e.getMessage(), latency);

            // 不影响主流程，抛出异常让 Controller 处理
            throw e;
        }
    }

    /**
     * 流式聊天（SSE，带 Trace）
     */
    public SseEmitter chatStream(Long userId, String sessionId, String message) {
        // 1. 构建上下文
        AiRequestContext ctx = contextBuilder.build(sessionId, message, "CHAT", "WEB");

        // 2. 记录 REQUEST_RECEIVED
        stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_REQUEST_RECEIVED,
                "收到流式请求", Map.of("message", message, "sessionId", sessionId != null ? sessionId : ""), null, 0);

        // 3. 创建 Trace
        AiRequestTrace trace = traceService.createTrace(ctx);

        // 4. 记录 CONTEXT_BUILT
        stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_CONTEXT_BUILT,
                "上下文构建完成", null,
                Map.of("tenantId", ctx.getTenantId(), "shopId", ctx.getShopId(), "userId", ctx.getUserId()), 0);

        // 5. 尝试从 Prompt Center 获取 system prompt
        String systemPrompt = resolveSystemPrompt(ctx);

        // 6. 输入护栏检查（Guardrail PRE）
        GuardrailCheckResult inputCheck = guardrailService.checkInput(message, ctx.getTenantId(), ctx.getTraceId());
        if (!inputCheck.isPassed()) {
            stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_RISK_CHECK,
                    "输入安全检查拦截（流式）", Map.of("rule", inputCheck.getMatchedRule(), "action", inputCheck.getAction()),
                    Map.of("reason", inputCheck.getMessage() != null ? inputCheck.getMessage() : "内容安全检查未通过"), 0);
            traceService.updateTraceSuccess(ctx.getTraceId(), inputCheck.getMessage(), 0);
            // 返回一个直接写入安全提示的 SseEmitter
            SseEmitter blockedEmitter = new SseEmitter();
            try {
                blockedEmitter.send(SseEmitter.event()
                        .data(inputCheck.getMessage() != null ? inputCheck.getMessage() : "抱歉，您的消息包含不安全内容，无法处理。"));
                blockedEmitter.complete();
            } catch (Exception ignored) {
                blockedEmitter.complete();
            }
            return blockedEmitter;
        }
        stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_RISK_CHECK,
                "输入安全检查通过（流式）", null, Map.of("action", inputCheck.getAction() != null ? inputCheck.getAction() : "PASS"), 0);

        // 6.5 意图分类 — 选择执行路径
        ExecutionPath executionPath = intentClassifier.classify(message, ctx.getTenantId());
        stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_CONTEXT_BUILT,
                "执行路径分类（流式）", Map.of("message", message), Map.of("executionPath", executionPath.name()), 0);

        // 6.6 快速路径 — 不经过模型，流式场景下同步返回
        if (executionPath != ExecutionPath.AGENT_PATH) {
            long startTime = System.currentTimeMillis();
            AgentChatResponse syncResponse;

            switch (executionPath) {
                case FAST_PATH:
                    syncResponse = fastPathHandler.handle(message, userId, ctx.getTenantId(), ctx.getTraceId());
                    break;
                case TOOL_PATH:
                    syncResponse = toolPathHandler.handle(message, userId, ctx.getTenantId(), ctx.getTraceId());
                    break;
                case RAG_PATH:
                    syncResponse = ragPathHandler.handle(message, ctx.getTenantId(), ctx.getShopId(), ctx.getTraceId());
                    break;
                default:
                    syncResponse = new AgentChatResponse();
                    syncResponse.setReply("抱歉，系统处理异常，请重试。");
                    break;
            }

            long latency = System.currentTimeMillis() - startTime;

            // 输出护栏检查
            if (syncResponse.getReply() != null) {
                GuardrailCheckResult outputCheck = guardrailService.checkOutput(syncResponse.getReply(), ctx.getTenantId(), ctx.getTraceId());
                if (!outputCheck.isPassed()) {
                    syncResponse.setReply("抱歉，响应内容包含敏感信息，已被安全系统过滤。");
                } else if (outputCheck.getReplacedText() != null) {
                    syncResponse.setReply(outputCheck.getReplacedText());
                }
            }

            // 包装为 SseEmitter 返回
            SseEmitter quickEmitter = new SseEmitter();
            try {
                quickEmitter.send(SseEmitter.event().data(syncResponse.getReply() != null ? syncResponse.getReply() : ""));
                quickEmitter.complete();
            } catch (Exception ignored) {
                quickEmitter.complete();
            }
            traceService.updateTraceSuccess(ctx.getTraceId(), syncResponse.getReply(), latency);
            return quickEmitter;
        }

        // 6.7 AGENT_PATH — 完整 Agent 流式路径
        long startTime = System.currentTimeMillis();
        try {
            // 7. 构建 Context Pack
            String contextPackContent = buildContextPack(ctx);
            String effectiveMessage = message;
            if (contextPackContent != null && !contextPackContent.isEmpty()) {
                String mergedContext = contextPackContent;
                if (systemPrompt != null && !systemPrompt.isEmpty()) {
                    mergedContext = systemPrompt + "\n\n" + contextPackContent;
                }
                effectiveMessage = mergedContext + "\n\n---\n\n用户消息：" + message;
                stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_CONTEXT_PACK,
                        "上下文包已注入（流式）", null,
                        Map.of("packLength", contextPackContent.length(),
                                "systemPromptLength", systemPrompt != null ? systemPrompt.length() : 0,
                                "effectiveMessageLength", effectiveMessage.length()), 0);
            } else if (systemPrompt != null && !systemPrompt.isEmpty()) {
                effectiveMessage = systemPrompt + "\n\n---\n\n用户消息：" + message;
            }

            // 8. 记录 AGENT_CALL
            stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_AGENT_CALL,
                    "调用 Agent（流式）", Map.of("message", message), null, 0);

            // 9. 调用原有 AgentChatService
            SseEmitter emitter = agentChatService.chatStream(userId, sessionId, effectiveMessage);

            // 9. 记录 MODEL_CALL
            recordModelCallStep(ctx, systemPrompt);

            // 注册完成回调来更新 Trace
            emitter.onCompletion(() -> {
                long latency = System.currentTimeMillis() - startTime;
                stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_FINAL_RESPONSE,
                        "流式响应完成", null, null, latency);
                traceService.updateTraceSuccess(ctx.getTraceId(), null, latency);
            });

            emitter.onError(e -> {
                long latency = System.currentTimeMillis() - startTime;
                stepService.recordErrorStep(ctx.getTraceId(), AiTraceConstants.STEP_ERROR,
                        "流式异常", null, e.getMessage(), latency);
                traceService.updateTraceFailure(ctx.getTraceId(), e.getMessage(), latency);
            });

            return emitter;
        } catch (Exception e) {
            long latency = System.currentTimeMillis() - startTime;
            log.error("AiGateway chatStream error: traceId={}", ctx.getTraceId(), e);

            stepService.recordErrorStep(ctx.getTraceId(), AiTraceConstants.STEP_ERROR,
                    "异常", null, e.getMessage(), latency);
            traceService.updateTraceFailure(ctx.getTraceId(), e.getMessage(), latency);

            throw e;
        }
    }

    /**
     * 从 Prompt Center 解析 system prompt。
     * 如果模板不存在或渲染失败，返回 null（下游使用硬编码 fallback）。
     */
    private String resolveSystemPrompt(AiRequestContext ctx) {
        try {
            String rendered = promptRenderService.render(ctx.getTenantId(), "system-default", Map.of());
            if (rendered != null && !rendered.isEmpty()) {
                log.debug("[{}] Resolved system prompt from Prompt Center", ctx.getTraceId());
                return rendered;
            }
        } catch (Exception e) {
            log.debug("[{}] Prompt Center unavailable, using hardcoded prompt: {}",
                    ctx.getTraceId(), e.getMessage());
        }
        return null;
    }

    /**
     * 记录 MODEL_CALL Trace 步骤。
     * 记录模型路由信息和 Prompt Center 解析结果。
     */
    private void recordModelCallStep(AiRequestContext ctx, String systemPrompt) {
        try {
            Map<String, Object> output = new HashMap<>();
            output.put("promptSource", systemPrompt != null ? "PROMPT_CENTER" : "HARDCODED");
            if (systemPrompt != null) {
                output.put("systemPromptPreview", truncate(systemPrompt, 200));
            }

            stepService.recordStep(ctx.getTraceId(), AiTraceConstants.STEP_MODEL_CALL,
                    "模型调用", null, output, 0);
        } catch (Exception e) {
            log.debug("[{}] Failed to record MODEL_CALL step: {}", ctx.getTraceId(), e.getMessage());
        }
    }

    /**
     * 构建 Context Pack。
     * 从所有 ContextPackProvider 收集上下文，按 Token 预算组装。
     * 失败时返回 null（降级：不注入额外上下文）。
     */
    private String buildContextPack(AiRequestContext ctx) {
        try {
            ContextPackRequest request = ContextPackRequest.builder()
                    .tenantId(ctx.getTenantId())
                    .shopId(ctx.getShopId())
                    .userId(ctx.getUserId())
                    .sessionId(ctx.getSessionId())
                    .userMessage(ctx.getUserMessage())
                    .build();
            String assembled = contextPackBuilder.assemble(request, 8000);
            if (assembled != null && !assembled.isEmpty()) {
                log.debug("[{}] Context pack built: {} chars", ctx.getTraceId(), assembled.length());
            }
            return assembled;
        } catch (Exception e) {
            log.warn("[{}] Failed to build context pack, proceeding without it: {}",
                    ctx.getTraceId(), e.getMessage());
            return null;
        }
    }

    /**
     * 截断字符串
     */
    private String truncate(String s, int maxLen) {
        if (s == null) return null;
        return s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }
}
