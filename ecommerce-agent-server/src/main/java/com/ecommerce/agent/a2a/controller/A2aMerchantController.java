package com.ecommerce.agent.a2a.controller;

import com.ecommerce.agent.a2a.entity.A2aTask;
import com.ecommerce.agent.a2a.service.A2aTaskService;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * A2A 商户后台 REST 接口。
 * 供前端管理页面查询 A2A 任务日志。
 */
@RestController
@RequestMapping("/api/a2a")
@RequiredArgsConstructor
public class A2aMerchantController {

    private final A2aTaskService taskService;

    /**
     * 查询 A2A 任务列表。
     */
    @GetMapping("/tasks")
    public Result<List<A2aTask>> listTasks(
            @RequestParam(required = false) String skillId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            return Result.error("租户上下文未设置");
        }
        List<A2aTask> tasks = taskService.listTasks(tenantId, skillId, status, page, size);
        return Result.ok(tasks);
    }

    /**
     * 查询 A2A 任务详情。
     */
    @GetMapping("/tasks/{taskId}")
    public Result<Map<String, Object>> getTask(@PathVariable String taskId) {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            return Result.error("租户上下文未设置");
        }
        A2aTask task = taskService.getByTaskIdWithTenant(taskId, tenantId);
        if (task == null) {
            return Result.error("任务不存在");
        }
        return Result.ok(taskService.buildTaskResult(task));
    }
}
