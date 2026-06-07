package com.ecommerce.agent.ai.gateway.eval.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ecommerce.agent.ai.gateway.AiTraceConstants;
import com.ecommerce.agent.ai.gateway.trace.AiTraceQueryService;
import com.ecommerce.agent.entity.AiTraceStep;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.StringJoiner;

/**
 * RAG 评估服务
 * 从 Trace 步骤中提取 RAG 检索到的实际文档 ID
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RagEvalService {

    private final AiTraceQueryService aiTraceQueryService;

    /**
     * 从 Trace 中提取 RAG 检索到的文档 ID。
     *
     * <pre>
     * 提取策略：
     * 1. 查找 step_type = RAG_SEARCH 或 TOOL_CALL 的步骤
     * 2. 解析 output_json 中的文档 / chunk 引用
     * 3. 返回逗号分隔的文档 ID 字符串
     * 4. 未找到则返回 null（RAG 评估为 best-effort）
     * </pre>
     *
     * @param traceId Trace ID
     * @return 逗号分隔的文档 ID，未找到时返回 null
     */
    public String extractActualDocIds(String traceId) {
        if (traceId == null || traceId.isBlank()) {
            return null;
        }

        // 1. 查找 RAG_SEARCH / TOOL_CALL 步骤
        List<AiTraceStep> ragSteps = aiTraceQueryService.listStepsByType(traceId, AiTraceConstants.STEP_RAG_SEARCH);
        List<AiTraceStep> toolSteps = aiTraceQueryService.listStepsByType(traceId, AiTraceConstants.STEP_TOOL_CALL);
        List<AiTraceStep> steps = new ArrayList<>(ragSteps);
        steps.addAll(toolSteps);
        steps.sort(Comparator.comparingInt(AiTraceStep::getStepIndex));

        // 2. 从 output_json 中提取文档 ID
        List<String> allDocIds = new ArrayList<>();
        for (AiTraceStep step : steps) {
            List<String> docIds = extractDocIdsFromJson(step.getOutputJson());
            allDocIds.addAll(docIds);
        }

        if (allDocIds.isEmpty()) {
            log.debug("No doc IDs found for traceId={}", traceId);
            return null;
        }

        // 3. 去重并返回逗号分隔字符串
        StringJoiner joiner = new StringJoiner(",");
        allDocIds.stream().distinct().forEach(joiner::add);
        String result = joiner.toString();
        log.debug("Extracted doc IDs '{}' for traceId={}", result, traceId);
        return result;
    }

    /**
     * 从 output_json 中提取文档 ID。
     * 支持多种常见结构：
     * <ul>
     *   <li>{"docIds": "id1,id2"}</li>
     *   <li>{"doc_ids": "id1,id2"}</li>
     *   <li>{"documents": [{"id": "xxx", ...}, ...]}</li>
     *   <li>{"documents": [{"docId": "xxx", ...}, ...]}</li>
     *   <li>{"documents": [{"doc_id": "xxx", ...}, ...]}</li>
     *   <li>{"chunks": [{"docId": "xxx", ...}, ...]}</li>
     *   <li>{"results": [{"docId": "xxx", ...}, ...]}</li>
     * </ul>
     */
    List<String> extractDocIdsFromJson(String json) {
        List<String> docIds = new ArrayList<>();
        if (json == null || json.isBlank()) {
            return docIds;
        }
        try {
            JSONObject obj = JSON.parseObject(json);
            if (obj == null) {
                return docIds;
            }

            // 直接的 docIds / doc_ids 字段（逗号分隔字符串）
            String directIds = obj.getString("docIds");
            if (directIds == null) {
                directIds = obj.getString("doc_ids");
            }
            if (directIds != null && !directIds.isBlank()) {
                for (String id : directIds.split(",")) {
                    String trimmed = id.trim();
                    if (!trimmed.isEmpty()) {
                        docIds.add(trimmed);
                    }
                }
                return docIds;
            }

            // documents 数组
            extractFromArray(obj.getJSONArray("documents"), docIds);
            if (!docIds.isEmpty()) {
                return docIds;
            }

            // chunks 数组
            extractFromArray(obj.getJSONArray("chunks"), docIds);
            if (!docIds.isEmpty()) {
                return docIds;
            }

            // results 数组
            extractFromArray(obj.getJSONArray("results"), docIds);
        } catch (Exception e) {
            log.warn("Failed to parse doc IDs from JSON: {}", json, e);
        }
        return docIds;
    }

    /**
     * 从 JSON 数组中提取文档 ID。
     * 尝试字段名：docId, doc_id, id, documentId, document_id
     */
    private void extractFromArray(JSONArray array, List<String> docIds) {
        if (array == null) {
            return;
        }
        for (int i = 0; i < array.size(); i++) {
            JSONObject item = array.getJSONObject(i);
            if (item == null) {
                continue;
            }
            String id = item.getString("docId");
            if (id == null) {
                id = item.getString("doc_id");
            }
            if (id == null) {
                id = item.getString("documentId");
            }
            if (id == null) {
                id = item.getString("document_id");
            }
            if (id == null) {
                id = item.getString("id");
            }
            if (id != null && !id.isBlank()) {
                docIds.add(id.trim());
            }
        }
    }
}
