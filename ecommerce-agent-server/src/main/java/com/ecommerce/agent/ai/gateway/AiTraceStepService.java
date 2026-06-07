package com.ecommerce.agent.ai.gateway;

import com.ecommerce.agent.entity.AiTraceStep;
import com.ecommerce.agent.mapper.AiTraceStepMapper;
import com.alibaba.fastjson2.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * AI Trace Step 服务
 * 负责记录 ai_trace_step
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiTraceStepService {

    private final AiTraceStepMapper stepMapper;

    /**
     * 记录一个步骤
     */
    public void recordStep(String traceId, String stepType, String stepName,
                           Object input, Object output, boolean success,
                           String errorMessage, long costMs) {
        try {
            AiTraceStep step = new AiTraceStep();
            step.setTraceId(traceId);
            step.setStepIndex(nextStepIndex(traceId));
            step.setStepType(stepType);
            step.setStepName(stepName);
            step.setInputJson(input != null ? JSON.toJSONString(input) : null);
            step.setOutputJson(output != null ? JSON.toJSONString(output) : null);
            step.setSuccess(success);
            step.setErrorMessage(errorMessage);
            step.setCostMs(costMs);
            step.setCreatedAt(LocalDateTime.now());
            stepMapper.insert(step);
        } catch (Exception e) {
            log.error("记录 Trace Step 失败: traceId={}, stepType={}", traceId, stepType, e);
        }
    }

    /**
     * 记录成功步骤
     */
    public void recordStep(String traceId, String stepType, String stepName,
                           Object input, Object output, long costMs) {
        recordStep(traceId, stepType, stepName, input, output, true, null, costMs);
    }

    /**
     * 记录失败步骤
     */
    public void recordErrorStep(String traceId, String stepType, String stepName,
                                Object input, String errorMessage, long costMs) {
        recordStep(traceId, stepType, stepName, input, null, false, errorMessage, costMs);
    }

    /**
     * 获取下一个步骤序号
     */
    private int nextStepIndex(String traceId) {
        Long count = stepMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AiTraceStep>()
                .eq(AiTraceStep::getTraceId, traceId)
        );
        return count != null ? count.intValue() : 0;
    }
}
