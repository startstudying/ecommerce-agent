package com.ecommerce.agent.a2a.controller;

import com.ecommerce.agent.a2a.entity.A2aTask;
import com.ecommerce.agent.a2a.model.*;
import com.ecommerce.agent.a2a.security.A2aAuthService;
import com.ecommerce.agent.a2a.security.A2aContext;
import com.ecommerce.agent.a2a.security.A2aContextHolder;
import com.ecommerce.agent.a2a.service.A2aTaskExecutor;
import com.ecommerce.agent.a2a.service.A2aTaskService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * A2A JSON-RPC 入口。
 * 支持方法：tasks/send, tasks/get, tasks/cancel, tasks/sendSubscribe（预留）。
 */
@Slf4j
@RestController
@RequestMapping("/a2a")
@RequiredArgsConstructor
public class A2aController {

    private final A2aAuthService authService;
    private final A2aTaskService taskService;
    private final A2aTaskExecutor taskExecutor;

    @PostMapping
    public A2aResponse handleRequest(@RequestBody A2aRequest request,
                                     HttpServletRequest httpRequest) {
        // 1. 鉴权
        String authHeader = httpRequest.getHeader("Authorization");
        String token = extractBearerToken(authHeader);
        A2aContext ctx = authService.authenticate(token);

        if (ctx == null) {
            return A2aResponse.error(request.getId(), A2aError.AUTH_FAILED, "Authentication failed: invalid or missing token");
        }

        // 设置 A2A 上下文
        A2aContextHolder.setContext(ctx);

        try {
            // 2. 路由方法
            String method = request.getMethod();
            if (method == null) {
                return A2aResponse.error(request.getId(), A2aError.INVALID_REQUEST, "Missing method");
            }

            return switch (method) {
                case "tasks/send" -> handleTasksSend(request, ctx);
                case "tasks/get" -> handleTasksGet(request, ctx);
                case "tasks/cancel" -> handleTasksCancel(request, ctx);
                case "tasks/sendSubscribe" ->
                        A2aResponse.error(request.getId(), A2aError.METHOD_NOT_FOUND, "tasks/sendSubscribe not yet supported in v1");
                default ->
                        A2aResponse.error(request.getId(), A2aError.METHOD_NOT_FOUND, "Unknown method: " + method);
            };

        } catch (Exception e) {
            log.error("A2A request error: {}", e.getMessage(), e);
            return A2aResponse.error(request.getId(), A2aError.INTERNAL_ERROR, "Internal error: " + e.getMessage());
        } finally {
            A2aContextHolder.clear();
        }
    }

    /**
     * tasks/send — 提交任务。
     */
    private A2aResponse handleTasksSend(A2aRequest request, A2aContext ctx) {
        Map<String, Object> params = request.getParams();
        if (params == null) {
            return A2aResponse.error(request.getId(), A2aError.INVALID_PARAMS, "Missing params");
        }

        String skillId = (String) params.get("skillId");
        if (skillId == null || skillId.isBlank()) {
            return A2aResponse.error(request.getId(), A2aError.INVALID_PARAMS, "Missing skillId");
        }

        // 白名单检查
        if (!authService.isSkillAllowed(skillId)) {
            return A2aResponse.error(request.getId(), A2aError.PERMISSION_DENIED, "Skill not allowed: " + skillId);
        }

        Object input = params.get("input");

        // 创建任务
        A2aTask task = taskService.createTask(
                ctx.getTenantId(), ctx.getShopId(), ctx.getUserId(),
                ctx.getClientName(), skillId, input
        );

        // 同步执行（v1 暂不做异步）
        Map<String, Object> result = taskExecutor.executeSync(task);

        // 构建响应
        Map<String, Object> taskResult = taskService.buildTaskResult(
                taskService.getByTaskId(task.getTaskId())
        );
        return A2aResponse.success(request.getId(), taskResult);
    }

    /**
     * tasks/get — 查询任务。
     */
    private A2aResponse handleTasksGet(A2aRequest request, A2aContext ctx) {
        Map<String, Object> params = request.getParams();
        if (params == null || !params.containsKey("taskId")) {
            return A2aResponse.error(request.getId(), A2aError.INVALID_PARAMS, "Missing taskId");
        }

        String taskId = (String) params.get("taskId");

        // 带租户隔离查询
        A2aTask task = taskService.getByTaskIdWithTenant(taskId, ctx.getTenantId());
        if (task == null) {
            return A2aResponse.error(request.getId(), A2aError.TASK_NOT_FOUND, "Task not found: " + taskId);
        }

        return A2aResponse.success(request.getId(), taskService.buildTaskResult(task));
    }

    /**
     * tasks/cancel — 取消任务。
     */
    private A2aResponse handleTasksCancel(A2aRequest request, A2aContext ctx) {
        Map<String, Object> params = request.getParams();
        if (params == null || !params.containsKey("taskId")) {
            return A2aResponse.error(request.getId(), A2aError.INVALID_PARAMS, "Missing taskId");
        }

        String taskId = (String) params.get("taskId");

        // 先验证任务属于当前租户
        A2aTask task = taskService.getByTaskIdWithTenant(taskId, ctx.getTenantId());
        if (task == null) {
            return A2aResponse.error(request.getId(), A2aError.TASK_NOT_FOUND, "Task not found: " + taskId);
        }

        boolean cancelled = taskService.cancelTask(taskId);
        if (!cancelled) {
            return A2aResponse.error(request.getId(), A2aError.INVALID_REQUEST, "Task cannot be cancelled (already completed/failed)");
        }

        Map<String, Object> result = taskService.buildTaskResult(
                taskService.getByTaskId(taskId)
        );
        return A2aResponse.success(request.getId(), result);
    }

    private String extractBearerToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        return null;
    }
}
