package com.ecommerce.agent.ai.gateway.router;

import com.ecommerce.agent.ai.gateway.AiTraceConstants;
import com.ecommerce.agent.ai.gateway.AiTraceStepService;
import com.ecommerce.agent.dto.response.AgentChatResponse;
import com.ecommerce.agent.rag.dto.RagSearchResult;
import com.ecommerce.agent.rag.service.RagSearchService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * RAG_PATH 处理器 — 直接查询知识库，不经过模型。
 * 命中则返回带引用的回答，未命中则返回提示。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RagPathHandler {

    private final RagSearchService ragSearchService;
    private final AiTraceStepService stepService;

    /**
     * 处理知识库问答请求
     *
     * @param message  用户消息
     * @param tenantId 租户ID
     * @param shopId   店铺ID
     * @param traceId  链路追踪ID
     * @return Agent 响应
     */
    public AgentChatResponse handle(String message, Long tenantId, Long shopId, String traceId) {
        long startTime = System.currentTimeMillis();

        try {
            // 调用 RAG 检索
            List<RagSearchResult> results = ragSearchService.search(tenantId, shopId, null, message, 3);

            long latency = System.currentTimeMillis() - startTime;
            String reply;

            if (results != null && !results.isEmpty()) {
                reply = formatAnswerWithCitations(results);
                stepService.recordStep(traceId, AiTraceConstants.STEP_RAG_SEARCH,
                        "RAG_PATH", Map.of("query", message),
                        Map.of("hitCount", results.size(), "reply", truncate(reply, 200)), latency);
            } else {
                reply = "未找到相关知识，请联系客服或尝试其他问题。";
                stepService.recordStep(traceId, AiTraceConstants.STEP_RAG_SEARCH,
                        "RAG_PATH", Map.of("query", message),
                        Map.of("hitCount", 0, "reply", reply), latency);
            }

            AgentChatResponse response = new AgentChatResponse();
            response.setReply(reply);
            return response;

        } catch (Exception e) {
            long latency = System.currentTimeMillis() - startTime;
            log.error("[{}] RagPathHandler error: {}", traceId, e.getMessage(), e);
            stepService.recordErrorStep(traceId, AiTraceConstants.STEP_ERROR,
                    "RAG_PATH 异常", null, e.getMessage(), latency);

            AgentChatResponse fallback = new AgentChatResponse();
            fallback.setReply("知识库查询失败，请稍后重试。");
            return fallback;
        }
    }

    /**
     * 格式化带引用的回答
     */
    private String formatAnswerWithCitations(List<RagSearchResult> results) {
        StringBuilder sb = new StringBuilder();
        sb.append("根据知识库为您找到以下信息：\n\n");

        for (int i = 0; i < results.size(); i++) {
            RagSearchResult r = results.get(i);
            sb.append("[").append(i + 1).append("] ");
            if (r.getSectionTitle() != null && !r.getSectionTitle().isEmpty()) {
                sb.append(r.getSectionTitle()).append(" - ");
            }
            sb.append(r.getChunkContent());
            sb.append("\n    —— 来源：").append(r.getDocName() != null ? r.getDocName() : "知识库");
            if (r.getPageNo() != null) {
                sb.append(" 第").append(r.getPageNo()).append("页");
            }
            sb.append("\n\n");
        }

        return sb.toString().trim();
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return null;
        return s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }
}
