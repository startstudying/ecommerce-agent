package com.ecommerce.agent.merchant.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ecommerce.agent.ai.gateway.api.AiGatewayApi;
import com.ecommerce.agent.ai.gateway.AiTraceConstants;
import com.ecommerce.agent.ai.gateway.feedback.api.FeedbackApi;
import com.ecommerce.agent.ai.gateway.trace.api.AiTraceQueryApi;
import com.ecommerce.agent.dto.response.AgentChatResponse;
import com.ecommerce.agent.entity.AiRequestTrace;
import com.ecommerce.agent.entity.AiTraceStep;
import com.ecommerce.agent.merchant.dto.AgentTestFeedbackRequest;
import com.ecommerce.agent.merchant.dto.AgentTestResponse;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Agent 测试台服务
 * 调用 Agent，收集 trace/工具/知识库命中信息
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentTestService {

    private final AiGatewayApi aiGatewayApi;
    private final AiTraceQueryApi aiTraceQueryApi;
    private final FeedbackApi feedbackApi;

    /**
     * 发送测试问题并收集结构化结果
     */
    public AgentTestResponse testAgent(String message) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long userId = TenantContextHolder.getUserId();

        // 记录调用前时间，用于后续查找 trace
        LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(2);

        // 1. 调用 AiGatewayService.chat()
        AgentChatResponse chatResponse = aiGatewayApi.chat(userId, null, message);

        // 2. 查找刚创建的 trace（按创建时间倒序取最新一条）
        AiRequestTrace trace = aiTraceQueryApi.findLatestTrace(tenantId, userId, beforeCall);

        // 3. 组装响应
        AgentTestResponse response = new AgentTestResponse();
        response.setAnswer(chatResponse.getReply());

        if (trace != null) {
            response.setTraceId(trace.getTraceId());
            response.setLatencyMs(trace.getLatencyMs());

            // 4. 从 trace step 中提取工具调用信息
            List<Map<String, Object>> toolsCalled = extractToolsCalled(trace.getTraceId());
            response.setToolsCalled(toolsCalled);

            // 5. 从 trace step 中提取知识库命中信息
            List<Map<String, Object>> knowledgeHits = extractKnowledgeHits(trace.getTraceId());
            response.setKnowledgeHits(knowledgeHits);

            // 6. 从 trace step 中提取 prompt 信息
            String promptUsed = extractPromptUsed(trace.getTraceId());
            response.setPromptUsed(promptUsed);

            // 7. Token 信息
            if (trace.getTotalTokens() != null && trace.getTotalTokens() > 0) {
                response.setInputTokens(trace.getTotalTokens());
                response.setOutputTokens(0);
            }
            response.setTotalTokens(trace.getTotalTokens());

            // 8. 风险等级
            response.setRiskLevel(trace.getRiskLevel());

            // 9. 从 trace step 中提取模型和 prompt 版本信息
            extractModelAndPromptInfo(trace.getTraceId(), response);

            // 10. 链路步骤摘要
            List<Map<String, Object>> traceSteps = extractTraceSteps(trace.getTraceId());
            response.setTraceSteps(traceSteps);

            // 11. 预估费用（基于 token 数粗略计算）
            if (trace.getTotalTokens() != null && trace.getTotalTokens() > 0) {
                double cost = trace.getTotalTokens() * 0.000002; // 粗略估算
                response.setEstimatedCost(String.format("%.6f", cost));
            }
        }

        // 工具调用信息也可能来自 AgentChatResponse
        if (chatResponse.getToolCalls() != null && !chatResponse.getToolCalls().isEmpty()) {
            if (response.getToolsCalled() == null || response.getToolsCalled().isEmpty()) {
                response.setToolsCalled(chatResponse.getToolCalls());
            }
        }

        return response;
    }

    /**
     * 提交测试反馈
     */
    public void submitFeedback(AgentTestFeedbackRequest request) {
        String traceId = request.getTraceId();
        if (traceId == null || traceId.isBlank()) {
            throw new IllegalArgumentException("traceId 不能为空");
        }

        // 将自定义反馈类型映射到评分和标准反馈类型
        int rating;
        String feedbackType;
        switch (request.getFeedbackType()) {
            case "SATISFIED":
                rating = 5;
                feedbackType = "LIKE";
                break;
            case "UNSATISFIED":
                rating = 1;
                feedbackType = "DISLIKE";
                break;
            case "NEED_KNOWLEDGE":
            case "NEED_HUMAN":
                rating = 2;
                feedbackType = "REPORT";
                break;
            default:
                rating = 3;
                feedbackType = "DISLIKE";
                break;
        }

        // 查找 trace 记录（通过 UUID 字符串查找，获取数据库主键）
        AiRequestTrace trace = aiTraceQueryApi.findTraceByTraceId(traceId);
        if (trace == null) {
            throw new IllegalArgumentException("请求链路不存在: traceId=" + traceId);
        }

        // 委托给 AiFeedbackService 保存反馈
        feedbackApi.submitFeedback(trace.getId(), rating, feedbackType, request.getFeedbackText());

        log.info("Agent test feedback submitted: traceId={}, type={}, rating={}",
                traceId, request.getFeedbackType(), rating);
    }

    /**
     * 从 trace step 中提取工具调用信息
     */
    private List<Map<String, Object>> extractToolsCalled(String traceId) {
        List<Map<String, Object>> tools = new ArrayList<>();
        try {
            List<AiTraceStep> steps = aiTraceQueryApi.listStepsByType(traceId, AiTraceConstants.STEP_TOOL_CALL);
            for (AiTraceStep step : steps) {
                Map<String, Object> toolInfo = new HashMap<>();
                toolInfo.put("stepName", step.getStepName());
                toolInfo.put("costMs", step.getCostMs());
                if (step.getInputJson() != null) {
                    toolInfo.put("input", JSON.parseObject(step.getInputJson()));
                }
                if (step.getOutputJson() != null) {
                    toolInfo.put("output", JSON.parseObject(step.getOutputJson()));
                }
                tools.add(toolInfo);
            }

            // 也从 AGENT_CALL step 的 output 中提取工具调用信息
            if (tools.isEmpty()) {
                List<AiTraceStep> agentSteps = aiTraceQueryApi.listStepsByType(traceId, AiTraceConstants.STEP_AGENT_CALL);
                for (AiTraceStep step : agentSteps) {
                    if (step.getOutputJson() != null) {
                        JSONObject output = JSON.parseObject(step.getOutputJson());
                        if (output.containsKey("toolCalls")) {
                            JSONArray toolCalls = output.getJSONArray("toolCalls");
                            for (int i = 0; i < toolCalls.size(); i++) {
                                tools.add(toolCalls.getJSONObject(i));
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Failed to extract tools called for traceId={}: {}", traceId, e.getMessage());
        }
        return tools;
    }

    /**
     * 从 trace step 中提取知识库命中信息
     */
    private List<Map<String, Object>> extractKnowledgeHits(String traceId) {
        List<Map<String, Object>> hits = new ArrayList<>();
        try {
            List<AiTraceStep> steps = aiTraceQueryApi.listStepsByType(traceId, AiTraceConstants.STEP_RAG_SEARCH);
            for (AiTraceStep step : steps) {
                Map<String, Object> hitInfo = new HashMap<>();
                hitInfo.put("stepName", step.getStepName());
                if (step.getOutputJson() != null) {
                    JSONObject output = JSON.parseObject(step.getOutputJson());
                    hitInfo.put("results", output);
                }
                hits.add(hitInfo);
            }
        } catch (Exception e) {
            log.warn("Failed to extract knowledge hits for traceId={}: {}", traceId, e.getMessage());
        }
        return hits;
    }

    /**
     * 从 trace step 中提取 prompt 信息
     */
    private String extractPromptUsed(String traceId) {
        try {
            List<AiTraceStep> steps = aiTraceQueryApi.listStepsByType(traceId, AiTraceConstants.STEP_MODEL_CALL);
            if (!steps.isEmpty()) {
                AiTraceStep step = steps.get(0);
                if (step.getOutputJson() != null) {
                    JSONObject output = JSON.parseObject(step.getOutputJson());
                    return output.getString("systemPromptPreview");
                }
            }
        } catch (Exception e) {
            log.warn("Failed to extract prompt for traceId={}: {}", traceId, e.getMessage());
        }
        return null;
    }

    /**
     * 从 trace step 中提取模型和 prompt 版本信息
     */
    private void extractModelAndPromptInfo(String traceId, AgentTestResponse response) {
        try {
            List<AiTraceStep> steps = aiTraceQueryApi.listStepsByType(traceId, AiTraceConstants.STEP_MODEL_CALL);
            if (!steps.isEmpty()) {
                AiTraceStep step = steps.get(0);
                if (step.getOutputJson() != null) {
                    JSONObject output = JSON.parseObject(step.getOutputJson());
                    response.setModelCode(output.getString("modelCode"));
                    response.setPromptTemplateCode(output.getString("promptTemplateCode"));
                    if (output.containsKey("promptVersion")) {
                        response.setPromptVersion(output.getIntValue("promptVersion"));
                    }
                }
                if (step.getInputJson() != null) {
                    JSONObject input = JSON.parseObject(step.getInputJson());
                    if (response.getModelCode() == null) {
                        response.setModelCode(input.getString("modelCode"));
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Failed to extract model/prompt info for traceId={}: {}", traceId, e.getMessage());
        }
    }

    /**
     * 提取链路步骤摘要
     */
    private List<Map<String, Object>> extractTraceSteps(String traceId) {
        List<Map<String, Object>> stepsSummary = new ArrayList<>();
        try {
            List<AiTraceStep> steps = aiTraceQueryApi.listStepsByTraceId(traceId);
            for (AiTraceStep step : steps) {
                Map<String, Object> stepInfo = new HashMap<>();
                stepInfo.put("stepIndex", step.getStepIndex());
                stepInfo.put("stepType", step.getStepType());
                stepInfo.put("stepName", step.getStepName());
                stepInfo.put("success", step.getSuccess());
                stepInfo.put("costMs", step.getCostMs());
                if (step.getErrorMessage() != null) {
                    stepInfo.put("errorMessage", step.getErrorMessage());
                }
                stepsSummary.add(stepInfo);
            }
        } catch (Exception e) {
            log.warn("Failed to extract trace steps for traceId={}: {}", traceId, e.getMessage());
        }
        return stepsSummary;
    }
}
