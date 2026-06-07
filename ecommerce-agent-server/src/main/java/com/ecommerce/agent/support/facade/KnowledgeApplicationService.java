package com.ecommerce.agent.support.facade;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.common.context.RequestContextHolder;
import com.ecommerce.agent.merchant.knowledge.api.KnowledgeSearchApi;
import com.ecommerce.agent.rag.dto.DocumentResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 知识库应用服务 — RAG 搜索统一入口
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeApplicationService {

    private final KnowledgeSearchApi knowledgeSearchApi;

    /**
     * 语义搜索知识库
     */
    public List<SearchHit> search(String query, Long kbId, int topK) {
        Long tenantId = RequestContextHolder.getTenantId();
        Long shopId = RequestContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "缺少租户上下文");
        }

        List<KnowledgeSearchApi.SearchHit> apiHits = knowledgeSearchApi.search(tenantId, shopId, kbId, query, topK);

        List<SearchHit> hits = new ArrayList<>();
        for (KnowledgeSearchApi.SearchHit apiHit : apiHits) {
            SearchHit hit = new SearchHit();
            hit.setChunkId(apiHit.chunkId() != null ? Long.parseLong(apiHit.chunkId()) : null);
            hit.setDocId(apiHit.docId());
            hit.setContent(apiHit.content());
            hit.setScore((float) apiHit.score());
            hit.setSectionTitle(apiHit.sectionTitle());
            hits.add(hit);
        }
        return hits;
    }

    /**
     * 文档列表
     */
    public List<DocumentResponse> listDocuments(Long kbId) {
        Long tenantId = RequestContextHolder.getTenantId();
        Long shopId = RequestContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "缺少租户上下文");
        }

        List<KnowledgeSearchApi.DocumentInfo> docs = knowledgeSearchApi.listDocuments(tenantId, shopId, kbId);
        List<DocumentResponse> responses = new ArrayList<>();
        for (KnowledgeSearchApi.DocumentInfo doc : docs) {
            DocumentResponse resp = new DocumentResponse();
            resp.setId(doc.id());
            resp.setDocName(doc.docName());
            resp.setFileType(doc.fileType());
            resp.setFileSize(doc.fileSize());
            resp.setStatus(doc.status());
            resp.setChunkCount(doc.chunkCount());
            responses.add(resp);
        }
        return responses;
    }

    @Data
    public static class SearchHit {
        private Long chunkId;
        private Long docId;
        private String content;
        private float score;
        private String sectionTitle;
    }
}
