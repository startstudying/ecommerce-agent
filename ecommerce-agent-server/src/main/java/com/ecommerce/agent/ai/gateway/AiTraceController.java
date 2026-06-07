package com.ecommerce.agent.ai.gateway;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.entity.AiRequestTrace;
import com.ecommerce.agent.entity.AiTraceStep;
import com.ecommerce.agent.mapper.AiRequestTraceMapper;
import com.ecommerce.agent.mapper.AiTraceStepMapper;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.security.UserContextHolder;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI Trace 查询接口
 */
@RestController
@RequestMapping("/api/admin/ai/traces")
@RequiredArgsConstructor
public class AiTraceController {

    private final AiRequestTraceMapper traceMapper;
    private final AiTraceStepMapper stepMapper;

    /**
     * 查询 Trace 列表
     */
    @GetMapping
    public Result<?> listTraces(
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Boolean success,
            @RequestParam(required = false) String scene,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {

        LambdaQueryWrapper<AiRequestTrace> wrapper = new LambdaQueryWrapper<>();

        // 平台管理员可看全部，商户只能看自己 tenant
        if (!TenantContextHolder.isPlatformAdmin()) {
            wrapper.eq(AiRequestTrace::getTenantId, TenantContextHolder.getTenantId());
        } else if (tenantId != null) {
            wrapper.eq(AiRequestTrace::getTenantId, tenantId);
        }

        if (userId != null) {
            wrapper.eq(AiRequestTrace::getUserId, userId);
        }
        if (success != null) {
            wrapper.eq(AiRequestTrace::getSuccess, success);
        }
        if (StringUtils.hasText(scene)) {
            wrapper.eq(AiRequestTrace::getScene, scene);
        }

        wrapper.orderByDesc(AiRequestTrace::getCreatedAt);

        Page<AiRequestTrace> pageResult = traceMapper.selectPage(new Page<>(page, size), wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("page", page);
        result.put("size", size);
        return Result.ok(result);
    }

    /**
     * 查询 Trace 详情
     */
    @GetMapping("/{traceId}")
    public Result<?> getTraceDetail(@PathVariable String traceId) {
        AiRequestTrace trace = traceMapper.selectOne(
            new LambdaQueryWrapper<AiRequestTrace>()
                .eq(AiRequestTrace::getTraceId, traceId)
        );
        if (trace == null) {
            return Result.error("Trace 不存在");
        }

        // 权限检查：非平台管理员只能看自己 tenant 的
        if (!TenantContextHolder.isPlatformAdmin()) {
            Long currentTenantId = TenantContextHolder.getTenantId();
            if (currentTenantId != null && !currentTenantId.equals(trace.getTenantId())) {
                return Result.error("无权查看此 Trace");
            }
        }

        List<AiTraceStep> steps = stepMapper.selectList(
            new LambdaQueryWrapper<AiTraceStep>()
                .eq(AiTraceStep::getTraceId, traceId)
                .orderByAsc(AiTraceStep::getStepIndex)
        );

        Map<String, Object> result = new HashMap<>();
        result.put("trace", trace);
        result.put("steps", steps);
        return Result.ok(result);
    }
}
