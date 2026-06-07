package com.ecommerce.agent.ai.gateway;

import com.ecommerce.agent.entity.AiRequestTrace;
import com.ecommerce.agent.mapper.AiRequestTraceMapper;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * AI Trace 服务
 * 负责创建和更新 ai_request_trace
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiTraceService {

    private final AiRequestTraceMapper traceMapper;

    /**
     * 创建 Trace 记录
     */
    public AiRequestTrace createTrace(AiRequestContext ctx) {
        try {
            AiRequestTrace trace = new AiRequestTrace();
            trace.setTraceId(ctx.getTraceId());
            trace.setTenantId(ctx.getTenantId());
            trace.setShopId(ctx.getShopId());
            trace.setUserId(ctx.getUserId());
            trace.setSessionId(ctx.getSessionId());
            trace.setScene(ctx.getScene());
            trace.setChannel(ctx.getChannel());
            trace.setUserInput(ctx.getUserMessage());
            trace.setSuccess(true);
            trace.setTotalTokens(0);
            trace.setTotalCost(BigDecimal.ZERO);
            trace.setLatencyMs(0L);
            trace.setCreatedAt(LocalDateTime.now());
            traceMapper.insert(trace);
            return trace;
        } catch (Exception e) {
            log.error("创建 Trace 失败", e);
            return null;
        }
    }

    /**
     * 更新 Trace 成功结果
     */
    public void updateTraceSuccess(String traceId, String finalOutput, long latencyMs) {
        try {
            AiRequestTrace trace = traceMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AiRequestTrace>()
                    .eq(AiRequestTrace::getTraceId, traceId)
            );
            if (trace != null) {
                trace.setFinalOutput(finalOutput);
                trace.setLatencyMs(latencyMs);
                trace.setSuccess(true);
                traceMapper.updateById(trace);
            }
        } catch (Exception e) {
            log.error("更新 Trace 失败", e);
        }
    }

    /**
     * 更新 Trace 失败结果
     */
    public void updateTraceFailure(String traceId, String errorMessage, long latencyMs) {
        try {
            AiRequestTrace trace = traceMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AiRequestTrace>()
                    .eq(AiRequestTrace::getTraceId, traceId)
            );
            if (trace != null) {
                trace.setSuccess(false);
                trace.setErrorMessage(errorMessage);
                trace.setLatencyMs(latencyMs);
                traceMapper.updateById(trace);
            }
        } catch (Exception e) {
            log.error("更新 Trace 失败", e);
        }
    }

    /**
     * 更新风险等级
     */
    public void updateRiskLevel(String traceId, String riskLevel) {
        try {
            AiRequestTrace trace = traceMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AiRequestTrace>()
                    .eq(AiRequestTrace::getTraceId, traceId)
            );
            if (trace != null) {
                trace.setRiskLevel(riskLevel);
                traceMapper.updateById(trace);
            }
        } catch (Exception e) {
            log.error("更新风险等级失败", e);
        }
    }
}
