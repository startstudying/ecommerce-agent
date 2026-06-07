package com.ecommerce.agent.ai.gateway.eval.service;

import com.ecommerce.agent.ai.gateway.trace.AiTraceQueryService;
import com.ecommerce.agent.ai.gateway.trace.ToolCallLogQueryService;
import com.ecommerce.agent.entity.AgentToolLog;
import com.ecommerce.agent.entity.AiRequestTrace;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 工具评估服务
 * 从工具调用日志中提取实际使用的工具（actual tool）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ToolEvalService {

    private final ToolCallLogQueryService toolCallLogQueryService;
    private final AiTraceQueryService aiTraceQueryService;

    /**
     * 从工具调用日志中提取实际使用的主工具。
     *
     * <pre>
     * 提取策略：
     * 1. 通过 traceId 查找 ai_request_trace 获取 sessionId
     * 2. 用 sessionId 查询 agent_tool_log
     * 3. 取第一条工具调用的 toolName 作为"主工具"
     * 4. 未找到则返回 null
     * </pre>
     *
     * @param traceId Trace ID
     * @return 实际工具名称，未找到时返回 null
     */
    public String extractActualTool(String traceId) {
        if (traceId == null || traceId.isBlank()) {
            return null;
        }

        // 1. 通过 traceId 获取 sessionId
        Long sessionId = resolveSessionId(traceId);
        if (sessionId == null) {
            log.debug("No sessionId found for traceId={}", traceId);
            return null;
        }

        // 2. 查询第一条工具调用
        AgentToolLog logEntry = toolCallLogQueryService.findFirstToolBySessionId(sessionId);
        if (logEntry == null) {
            log.debug("No tool logs found for traceId={}, sessionId={}", traceId, sessionId);
            return null;
        }

        String toolName = logEntry.getToolName();
        log.debug("Extracted actual tool '{}' for traceId={}, sessionId={}", toolName, traceId, sessionId);
        return toolName;
    }

    /**
     * 通过 traceId 查找对应的 sessionId。
     * 尝试将 ai_request_trace.sessionId（String）转换为 Long。
     */
    private Long resolveSessionId(String traceId) {
        try {
            AiRequestTrace trace = aiTraceQueryService.findTraceByTraceId(traceId);
            if (trace == null || trace.getSessionId() == null || trace.getSessionId().isBlank()) {
                return null;
            }
            return Long.parseLong(trace.getSessionId().trim());
        } catch (NumberFormatException e) {
            log.debug("Cannot parse sessionId to Long for traceId={}", traceId);
            return null;
        } catch (Exception e) {
            log.warn("Failed to resolve sessionId for traceId={}", traceId, e);
            return null;
        }
    }
}
