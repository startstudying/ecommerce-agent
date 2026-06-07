package com.ecommerce.agent.ai.gateway.tool;

import com.ecommerce.agent.entity.AgentToolLog;
import com.ecommerce.agent.service.AgentToolLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 工具调用日志服务 — ai.gateway.tool 包内的统一入口。
 * 委托给已有的 AgentToolLogService 持久化到 agent_tool_log 表。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ToolCallLogService {

    private final AgentToolLogService agentToolLogService;

    /**
     * 记录一次工具调用。
     *
     * @param tenantId    租户 ID
     * @param shopId      店铺 ID
     * @param userId      用户 ID
     * @param traceId     链路追踪 ID（存入 session_id 字段，复用已有列）
     * @param toolCode    工具编码
     * @param input       输入参数（JSON 字符串）
     * @param output      输出结果
     * @param success     是否成功
     * @param errorMessage 错误信息
     * @param latencyMs   耗时毫秒
     */
    public void logCall(Long tenantId, Long shopId, Long userId, String traceId,
                        String toolCode, String input, String output,
                        boolean success, String errorMessage, long latencyMs) {
        try {
            AgentToolLog logEntry = new AgentToolLog();
            logEntry.setTenantId(tenantId);
            logEntry.setShopId(shopId);
            logEntry.setUserId(userId);
            // 复用 session_id 字段存储 traceId，便于按链路查询
            if (traceId != null) {
                try {
                    logEntry.setSessionId(Long.parseLong(traceId));
                } catch (NumberFormatException ignored) {
                    // traceId 可能是非数字格式，忽略
                }
            }
            logEntry.setToolName(toolCode);
            logEntry.setInputJson(truncate(input, 2000));
            logEntry.setOutputJson(truncate(output, 4000));
            logEntry.setSuccess(success);
            logEntry.setErrorMessage(truncate(errorMessage, 1000));
            logEntry.setCostMs(latencyMs);
            logEntry.setCreatedAt(LocalDateTime.now());

            agentToolLogService.save(logEntry);
        } catch (Exception e) {
            log.warn("Failed to log tool call: tool={}, error={}", toolCode, e.getMessage());
        }
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return null;
        return s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }
}
