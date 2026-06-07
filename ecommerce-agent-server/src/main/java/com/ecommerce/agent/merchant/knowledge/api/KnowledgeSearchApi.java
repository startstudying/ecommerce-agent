package com.ecommerce.agent.merchant.knowledge.api;

import java.util.List;

/**
 * Knowledge search API - cross-module contract for semantic search over knowledge base.
 * Combines the search capabilities from RAG and support modules.
 */
public interface KnowledgeSearchApi {

    /**
     * Search result record.
     */
    record SearchHit(String chunkId, Long docId, String content, double score, String sectionTitle) {}

    /**
     * Document info record.
     */
    record DocumentInfo(Long id, String docName, String fileType, Long fileSize, String status, int chunkCount) {}

    /**
     * Semantic search over knowledge base.
     */
    List<SearchHit> search(Long tenantId, Long shopId, Long kbId, String query, int topK);

    /**
     * List documents in a knowledge base.
     */
    List<DocumentInfo> listDocuments(Long tenantId, Long shopId, Long kbId);
}
