package com.ecommerce.agent.rag.service;

import com.ecommerce.agent.rag.dto.DocumentResponse;

import java.util.List;

public interface KnowledgeDocumentService {
    Long uploadDocument(Long tenantId, Long shopId, Long userId, Long kbId, String filename, byte[] content);
    List<DocumentResponse> listDocuments(Long tenantId, Long shopId, Long kbId);
    void deleteDocument(Long tenantId, Long shopId, Long docId);
    void reindexDocument(Long tenantId, Long shopId, Long docId);
}
