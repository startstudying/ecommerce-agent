package com.ecommerce.agent.ai.gateway.tool.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.ecommerce.agent.ai.gateway.tool.ToolExecutor;
import com.ecommerce.agent.ai.gateway.tool.ToolExecutionResult;
import com.ecommerce.agent.ai.gateway.tool.ToolRegistry;
import com.ecommerce.agent.ai.gateway.tool.entity.ToolDefinition;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 工具管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/tools")
@RequiredArgsConstructor
public class ToolController {

    private final ToolRegistry toolRegistry;
    private final ToolExecutor toolExecutor;

    /**
     * 获取工具列表
     */
    @GetMapping
    public Result<List<ToolDefinition>> list() {
        Long tenantId = TenantContextHolder.getTenantId();
        return Result.ok(toolRegistry.listActiveTools(tenantId));
    }

    /**
     * 获取工具详情
     */
    @GetMapping("/{toolCode}")
    public Result<ToolDefinition> detail(@PathVariable String toolCode) {
        Long tenantId = TenantContextHolder.getTenantId();
        ToolDefinition tool = toolRegistry.getByCode(tenantId, toolCode);
        if (tool == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "工具不存在: " + toolCode);
        }
        return Result.ok(tool);
    }

    /**
     * 保存/注册工具
     */
    @PostMapping
    @SaCheckRole("merchant")
    public Result<Void> save(@RequestBody @Valid ToolDefinition tool) {
        Long tenantId = TenantContextHolder.getTenantId();
        tool.setTenantId(tenantId);
        toolRegistry.register(tool);
        return Result.ok(null);
    }

    /**
     * 执行工具
     */
    @PostMapping("/{toolCode}/execute")
    public Result<ToolExecutionResult> execute(@PathVariable String toolCode,
                                                @RequestBody Map<String, String> request) {
        Long tenantId = TenantContextHolder.getTenantId();
        String input = request.get("input");
        if (input == null || input.isBlank()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "input 不能为空");
        }
        // traceId 仅在服务端生成，防止客户端伪造链路 ID
        String traceId = UUID.randomUUID().toString().replace("-", "");
        ToolExecutionResult result = toolExecutor.execute(tenantId, toolCode, input, traceId);
        return Result.ok(result);
    }

    /**
     * 禁用工具
     */
    @PostMapping("/{toolCode}/disable")
    @SaCheckRole("merchant")
    public Result<Void> disable(@PathVariable String toolCode) {
        Long tenantId = TenantContextHolder.getTenantId();
        toolRegistry.disable(tenantId, toolCode);
        return Result.ok(null);
    }
}
