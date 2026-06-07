package com.ecommerce.agent.ai.gateway.trace;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ecommerce.agent.ai.gateway.trace.api.AiTraceQueryApi;
import com.ecommerce.agent.entity.AiRequestTrace;
import com.ecommerce.agent.entity.AiTraceStep;
import com.ecommerce.agent.mapper.AiRequestTraceMapper;
import com.ecommerce.agent.mapper.AiTraceStepMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * AI 请求链路只读查询服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiTraceQueryService implements AiTraceQueryApi {

    private final AiRequestTraceMapper traceMapper;
    private final AiTraceStepMapper traceStepMapper;

    /**
     * 查询指定用户最近一条链路
     */
    public AiRequestTrace findLatestTrace(Long tenantId, Long userId, LocalDateTime after) {
        return traceMapper.selectOne(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .eq(AiRequestTrace::getTenantId, tenantId)
                        .eq(AiRequestTrace::getUserId, userId)
                        .ge(after != null, AiRequestTrace::getCreatedAt, after)
                        .orderByDesc(AiRequestTrace::getCreatedAt)
                        .last("LIMIT 1")
        );
    }

    /**
     * 根据 traceId 查询链路
     */
    public AiRequestTrace findTraceByTraceId(String traceId) {
        return traceMapper.selectOne(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .eq(AiRequestTrace::getTraceId, traceId)
        );
    }

    /**
     * 查询链路下所有步骤，按 stepIndex 升序
     */
    public List<AiTraceStep> listStepsByTraceId(String traceId) {
        return traceStepMapper.selectList(
                new LambdaQueryWrapper<AiTraceStep>()
                        .eq(AiTraceStep::getTraceId, traceId)
                        .orderByAsc(AiTraceStep::getStepIndex)
        );
    }

    /**
     * 查询链路下指定类型步骤，按 stepIndex 升序
     */
    public List<AiTraceStep> listStepsByType(String traceId, String stepType) {
        return traceStepMapper.selectList(
                new LambdaQueryWrapper<AiTraceStep>()
                        .eq(AiTraceStep::getTraceId, traceId)
                        .eq(AiTraceStep::getStepType, stepType)
                        .orderByAsc(AiTraceStep::getStepIndex)
        );
    }

    /**
     * 统计多个租户的链路总数
     */
    public Long countTracesByTenantIds(List<Long> tenantIds) {
        return traceMapper.selectCount(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .in(AiRequestTrace::getTenantId, tenantIds)
        );
    }

    /**
     * 汇总指定租户的 token 总量（Java 侧求和）
     */
    public int sumTokensByTenantId(Long tenantId) {
        List<AiRequestTrace> traces = traceMapper.selectList(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .select(AiRequestTrace::getTotalTokens)
                        .eq(AiRequestTrace::getTenantId, tenantId)
        );
        return traces.stream()
                .mapToInt(t -> t.getTotalTokens() != null ? t.getTotalTokens() : 0)
                .sum();
    }

    /**
     * 计算指定租户+店铺的平均延迟（毫秒）
     */
    public long getAvgLatency(Long tenantId, Long shopId) {
        QueryWrapper<AiRequestTrace> wrapper = new QueryWrapper<>();
        wrapper.eq("tenant_id", tenantId);
        if (shopId != null) {
            wrapper.eq("shop_id", shopId);
        }
        wrapper.select("ROUND(AVG(IFNULL(latency_ms, 0))) AS avg_latency");
        List<Object> result = traceMapper.selectObjs(wrapper);
        if (result.isEmpty() || result.get(0) == null) {
            return 0L;
        }
        return ((Number) result.get(0)).longValue();
    }

    /**
     * 查询失败次数最多的场景
     */
    public String findTopFailureScene(List<Long> tenantIds) {
        List<AiRequestTrace> failures = traceMapper.selectList(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .select(AiRequestTrace::getScene)
                        .in(AiRequestTrace::getTenantId, tenantIds)
                        .eq(AiRequestTrace::getSuccess, false)
        );
        return failures.stream()
                .filter(t -> t.getScene() != null)
                .collect(Collectors.groupingBy(AiRequestTrace::getScene, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    /**
     * 获取指定时间后活跃的租户 ID 集合
     */
    public Set<Long> getActiveMerchantIds(List<Long> tenantIds, LocalDateTime since) {
        List<AiRequestTrace> traces = traceMapper.selectList(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .select(AiRequestTrace::getTenantId)
                        .in(AiRequestTrace::getTenantId, tenantIds)
                        .ge(AiRequestTrace::getCreatedAt, since)
        );
        return traces.stream()
                .map(AiRequestTrace::getTenantId)
                .collect(Collectors.toSet());
    }

    /**
     * 获取指定租户最后活跃时间
     */
    public LocalDateTime getLastActiveTime(Long tenantId) {
        AiRequestTrace trace = traceMapper.selectOne(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .select(AiRequestTrace::getCreatedAt)
                        .eq(AiRequestTrace::getTenantId, tenantId)
                        .orderByDesc(AiRequestTrace::getCreatedAt)
                        .last("LIMIT 1")
        );
        return trace != null ? trace.getCreatedAt() : null;
    }

    /**
     * 统计指定租户的链路数
     */
    public Long countByTenantId(Long tenantId) {
        return traceMapper.selectCount(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .eq(AiRequestTrace::getTenantId, tenantId)
        );
    }

    /**
     * 查询指定租户的链路列表（含 token 和成本字段）
     */
    public List<AiRequestTrace> listTracesByTenantId(Long tenantId) {
        return traceMapper.selectList(
                new LambdaQueryWrapper<AiRequestTrace>()
                        .select(AiRequestTrace::getTotalTokens, AiRequestTrace::getTotalCost)
                        .eq(AiRequestTrace::getTenantId, tenantId)
        );
    }
}
