package com.ecommerce.agent.ai.gateway.router;

import com.ecommerce.agent.ai.gateway.AiTraceConstants;
import com.ecommerce.agent.ai.gateway.AiTraceStepService;
import com.ecommerce.agent.ai.gateway.tool.ToolExecutionResult;
import com.ecommerce.agent.ai.gateway.tool.ToolExecutor;
import com.ecommerce.agent.dto.response.AgentChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;

/**
 * TOOL_PATH 处理器 — 单工具调用，直接通过 ToolExecutor 执行，不经过完整 Agent。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolPathHandler {

    private final ToolExecutor toolExecutor;
    private final AiTraceStepService stepService;

    /**
     * 处理单工具调用请求
     *
     * @param message  用户消息
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @param traceId  链路追踪ID
     * @return Agent 响应
     */
    public AgentChatResponse handle(String message, Long userId, Long tenantId, String traceId) {
        long startTime = System.currentTimeMillis();

        try {
            String lower = message.toLowerCase(Locale.ROOT);
            String toolCode;
            String input;

            if (containsAny(lower, "查商品", "搜索商品", "search", "product")) {
                toolCode = "product-query";
                input = "{\"keyword\":\"" + extractKeyword(message) + "\"}";
            } else if (containsAny(lower, "库存", "stock")) {
                toolCode = "product-query";
                input = "{\"keyword\":\"" + extractKeyword(message) + "\"}";
            } else if (containsAny(lower, "价格", "多少钱", "price")) {
                toolCode = "product-query";
                input = "{\"keyword\":\"" + extractKeyword(message) + "\"}";
            } else if (containsAny(lower, "购物车", "cart")) {
                toolCode = "cart-operate";
                input = "{}";
            } else {
                // 默认使用商品搜索
                toolCode = "product-query";
                input = "{\"keyword\":\"" + extractKeyword(message) + "\"}";
            }

            log.info("[{}] ToolPathHandler: toolCode={}, input={}", traceId, toolCode, input);

            ToolExecutionResult result = toolExecutor.execute(tenantId, toolCode, input, traceId);

            long latency = System.currentTimeMillis() - startTime;
            String reply;

            if (result.isSuccess() && result.getOutput() != null) {
                reply = result.getOutput();
            } else {
                reply = "抱歉，查询失败：" + (result.getErrorMessage() != null ? result.getErrorMessage() : "未知错误");
            }

            stepService.recordStep(traceId, AiTraceConstants.STEP_TOOL_CALL,
                    "TOOL_PATH", Map.of("toolCode", toolCode), Map.of("reply", truncate(reply, 200)), latency);

            AgentChatResponse response = new AgentChatResponse();
            response.setReply(reply);
            return response;

        } catch (Exception e) {
            long latency = System.currentTimeMillis() - startTime;
            log.error("[{}] ToolPathHandler error: {}", traceId, e.getMessage(), e);
            stepService.recordErrorStep(traceId, AiTraceConstants.STEP_ERROR,
                    "TOOL_PATH 异常", null, e.getMessage(), latency);

            AgentChatResponse fallback = new AgentChatResponse();
            fallback.setReply("查询失败，请稍后重试。");
            return fallback;
        }
    }

    /**
     * 从用户消息中提取搜索关键词
     */
    private String extractKeyword(String message) {
        // 移除常见动词/助词，保留核心名词
        String cleaned = message
                .replaceAll("(?i)(帮我|查一下|搜索|查找|查|搜索一下|看看|有没有|多少钱|价格)", "")
                .replaceAll("(?i)(的商品|商品|产品|一下|的|了|吗|呢|吧)", "")
                .trim();

        return cleaned.isEmpty() ? message : cleaned;
    }

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return null;
        return s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }
}
