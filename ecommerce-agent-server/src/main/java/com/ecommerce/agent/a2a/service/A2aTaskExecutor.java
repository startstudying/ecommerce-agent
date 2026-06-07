package com.ecommerce.agent.a2a.service;

import com.alibaba.fastjson2.JSON;
import com.ecommerce.agent.a2a.entity.A2aTask;
import com.ecommerce.agent.a2a.handlers.A2aSkillHandler;
import com.ecommerce.agent.a2a.model.A2aTaskStatus;
import com.ecommerce.agent.a2a.security.A2aContextHolder;
import com.ecommerce.agent.tenant.context.TenantContext;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A2A 任务执行器。
 * 根据 skillId 路由到对应的 SkillHandler 执行。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class A2aTaskExecutor {

    private final List<A2aSkillHandler> handlers;
    private final A2aTaskService taskService;

    /**
     * 异步执行任务。
     */
    public void executeAsync(A2aTask task) {
        // 设置租户上下文（从 A2aContext 复制）
        TenantContext tenantCtx = new TenantContext();
        tenantCtx.setTenantId(task.getTenantId());
        tenantCtx.setShopId(task.getShopId());
        TenantContextHolder.setContext(tenantCtx);

        try {
            executeTask(task);
        } finally {
            TenantContextHolder.clear();
        }
    }

    /**
     * 同步执行任务并返回结果。
     */
    public Map<String, Object> executeSync(A2aTask task) {
        // 设置租户上下文
        TenantContext tenantCtx = new TenantContext();
        tenantCtx.setTenantId(task.getTenantId());
        tenantCtx.setShopId(task.getShopId());
        TenantContextHolder.setContext(tenantCtx);

        try {
            return executeTask(task);
        } finally {
            TenantContextHolder.clear();
        }
    }

    private Map<String, Object> executeTask(A2aTask task) {
        String skillId = task.getSkillId();
        taskService.updateStatus(task.getTaskId(), A2aTaskStatus.WORKING);

        A2aSkillHandler handler = findHandler(skillId);
        if (handler == null) {
            String error = "No handler found for skill: " + skillId;
            log.error(error);
            taskService.updateFailed(task.getTaskId(), error);
            Map<String, Object> errResult = new HashMap<>();
            errResult.put("success", false);
            errResult.put("errorMessage", error);
            return errResult;
        }

        try {
            // 解析输入
            Object input = task.getInputJson() != null ? JSON.parse(task.getInputJson()) : new HashMap<>();

            // 执行 handler
            Map<String, Object> result = handler.handle(task.getTaskId(), input);

            // 保存结果
            taskService.updateResult(task.getTaskId(), result);

            // 保存 agent 消息
            String reply = result.containsKey("reply") ? String.valueOf(result.get("reply")) : JSON.toJSONString(result);
            taskService.saveMessage(task.getTaskId(), "agent", reply, null);

            // 保存 artifact
            taskService.saveArtifact(task.getTaskId(), "json", skillId + " result", null, result);

            log.info("A2A task completed: taskId={}, skillId={}", task.getTaskId(), skillId);
            return result;

        } catch (Exception e) {
            log.error("A2A task execution failed: taskId={}, skillId={}", task.getTaskId(), skillId, e);
            taskService.updateFailed(task.getTaskId(), e.getMessage());
            Map<String, Object> errResult = new HashMap<>();
            errResult.put("success", false);
            errResult.put("errorMessage", e.getMessage());
            return errResult;
        }
    }

    private A2aSkillHandler findHandler(String skillId) {
        for (A2aSkillHandler handler : handlers) {
            if (handler.skillId().equals(skillId)) {
                return handler;
            }
        }
        return null;
    }
}
