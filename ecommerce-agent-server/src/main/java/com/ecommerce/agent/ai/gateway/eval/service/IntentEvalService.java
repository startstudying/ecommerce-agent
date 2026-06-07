package com.ecommerce.agent.ai.gateway.eval.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ecommerce.agent.ai.gateway.AiTraceConstants;
import com.ecommerce.agent.ai.gateway.trace.AiTraceQueryService;
import com.ecommerce.agent.entity.AiRequestTrace;
import com.ecommerce.agent.entity.AiTraceStep;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 意图评估服务
 * 从 Trace 中提取实际意图（actual intent）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IntentEvalService {

    private final AiTraceQueryService aiTraceQueryService;

    /**
     * 从 Trace 中提取实际意图。
     *
     * <pre>
     * 提取策略：
     * 1. 查找 step_type = AGENT_CALL 或 ROUTER 的步骤
     * 2. 解析 output_json 中的 "intent" 字段
     * 3. 回退到 ai_request_trace.scene
     * 4. 均无结果则返回 null
     * </pre>
     *
     * @param traceId Trace ID
     * @return 实际意图，未找到时返回 null
     */
    public String extractActualIntent(String traceId) {
        if (traceId == null || traceId.isBlank()) {
            return null;
        }

        // 1. 查找 AGENT_CALL / ROUTER 步骤
        List<AiTraceStep> agentCallSteps = aiTraceQueryService.listStepsByType(traceId, AiTraceConstants.STEP_AGENT_CALL);
        List<AiTraceStep> routerSteps = aiTraceQueryService.listStepsByType(traceId, "ROUTER");
        List<AiTraceStep> steps = new ArrayList<>(agentCallSteps);
        steps.addAll(routerSteps);
        steps.sort(Comparator.comparingInt(AiTraceStep::getStepIndex));

        // 2. 从 output_json 中提取 intent
        for (AiTraceStep step : steps) {
            String intent = extractIntentFromJson(step.getOutputJson());
            if (intent != null) {
                log.debug("Extracted intent '{}' from trace step: traceId={}, stepType={}",
                        intent, traceId, step.getStepType());
                return intent;
            }
        }

        // 3. 回退到 scene
        String scene = getTraceScene(traceId);
        if (scene != null) {
            log.debug("Using trace scene '{}' as intent fallback: traceId={}", scene, traceId);
            return scene;
        }

        log.debug("No intent found for traceId={}", traceId);
        return null;
    }

    /**
     * 从 JSON 字符串中提取 intent 字段。
     * 支持顶层 intent 字段以及嵌套在 data / result 中的 intent。
     */
    String extractIntentFromJson(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            JSONObject obj = JSON.parseObject(json);
            if (obj == null) {
                return null;
            }
            // 顶层
            String intent = obj.getString("intent");
            if (intent != null && !intent.isBlank()) {
                return intent.trim();
            }
            // data.intent
            JSONObject data = obj.getJSONObject("data");
            if (data != null) {
                intent = data.getString("intent");
                if (intent != null && !intent.isBlank()) {
                    return intent.trim();
                }
            }
            // result.intent
            JSONObject result = obj.getJSONObject("result");
            if (result != null) {
                intent = result.getString("intent");
                if (intent != null && !intent.isBlank()) {
                    return intent.trim();
                }
            }
        } catch (Exception e) {
            log.warn("Failed to parse intent from JSON: {}", json, e);
        }
        return null;
    }

    /**
     * 获取 Trace 的 scene 作为回退意图。
     */
    private String getTraceScene(String traceId) {
        try {
            AiRequestTrace trace = aiTraceQueryService.findTraceByTraceId(traceId);
            if (trace != null && trace.getScene() != null && !trace.getScene().isBlank()) {
                return trace.getScene().trim();
            }
        } catch (Exception e) {
            log.warn("Failed to get trace scene for traceId={}", traceId, e);
        }
        return null;
    }
}
