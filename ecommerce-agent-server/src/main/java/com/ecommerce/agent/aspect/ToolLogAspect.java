package com.ecommerce.agent.aspect;

import com.alibaba.fastjson2.JSON;
import com.ecommerce.agent.billing.service.UsageService;
import com.ecommerce.agent.entity.AgentToolLog;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.security.UserContextHolder;
import com.ecommerce.agent.service.AgentToolLogService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Agent Tool 调用日志切面
 * 统一记录所有 Tool 的调用日志
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class ToolLogAspect {

    private final AgentToolLogService agentToolLogService;
    private final UsageService usageService;

    /**
     * 切点：所有 Tool 类的方法
     */
    @Pointcut("execution(* com.ecommerce.agent.agent.tools.*.*(..))")
    public void toolMethods() {}

    /**
     * 环绕通知：记录工具调用日志
     */
    @Around("toolMethods()")
    public Object aroundToolExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String toolName = joinPoint.getTarget().getClass().getSimpleName() + "." + joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        // 构建输入参数 JSON
        String inputJson = JSON.toJSONString(args);

        // 记录开始时间
        long startTime = System.currentTimeMillis();

        // 从 UserContextHolder 获取 userId，允许为 null
        Long userId = getCurrentUserId();
        // sessionId 暂时从参数获取，允许为 null
        Long sessionId = getSessionIdFromArgs(args);

        // 必须初始化为 null，避免编译错误
        Object result = null;
        boolean success = true;
        String errorMessage = null;

        try {
            // 执行目标方法
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            success = false;
            errorMessage = e.getMessage();
            throw e;
        } finally {
            // 计算耗时
            long costMs = System.currentTimeMillis() - startTime;

            // 构建输出结果 JSON
            String outputJson = success ? JSON.toJSONString(result) : null;

            // 保存工具调用日志 - 失败不影响主流程
            saveToolLog(sessionId, userId, toolName, inputJson, outputJson, success, errorMessage, costMs);

            // 记录工具调用用量
            recordToolUsage(toolName, sessionId);

            log.debug("Tool {} executed in {}ms, success: {}", toolName, costMs, success);
        }
    }

    /**
     * 保存工具调用日志
     */
    private void saveToolLog(Long sessionId, Long userId, String toolName, String inputJson,
                             String outputJson, boolean success, String errorMessage, long costMs) {
        try {
            AgentToolLog toolLog = new AgentToolLog();
            toolLog.setSessionId(sessionId);
            toolLog.setUserId(userId);
            toolLog.setToolName(toolName);
            toolLog.setInputJson(inputJson);
            toolLog.setOutputJson(outputJson);
            toolLog.setSuccess(success);
            toolLog.setErrorMessage(errorMessage);
            toolLog.setCostMs(costMs);
            toolLog.setCreatedAt(LocalDateTime.now());

            agentToolLogService.save(toolLog);
        } catch (Exception e) {
            // 写日志失败不能影响主流程
            log.error("Failed to save tool log: {}", e.getMessage());
        }
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        try {
            UserContext context = UserContextHolder.get();
            return context != null ? context.getUserId() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 从参数中提取 sessionId
     * 暂时不推断，直接返回 null，避免错误地将业务参数当作 sessionId
     * 后续如需记录 sessionId，应通过明确的 AgentExecutionContext 传递
     */
    private Long getSessionIdFromArgs(Object[] args) {
        return null;
    }

    /**
     * 记录工具调用用量
     */
    private void recordToolUsage(String toolName, Long sessionId) {
        try {
            Long tenantId = TenantContextHolder.getTenantId();
            if (tenantId != null) {
                Long shopId = TenantContextHolder.getShopId();
                usageService.recordToolCall(tenantId, shopId,
                        sessionId != null ? String.valueOf(sessionId) : null, toolName);
            }
        } catch (Exception e) {
            // 用量记录失败不能影响主流程
            log.error("Failed to record tool usage: {}", e.getMessage());
        }
    }
}
