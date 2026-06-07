package com.ecommerce.agent.rag.service;

import com.ecommerce.agent.rag.config.RagEngineConfig;
import com.ecommerce.agent.rag.dto.RagSearchResult;
import com.ecommerce.agent.rag.entity.KbDocChunk;
import com.ecommerce.agent.rag.entity.KbDocument;
import com.ecommerce.agent.rag.mapper.KbDocChunkMapper;
import com.ecommerce.agent.rag.mapper.KbDocumentMapper;
import com.ecommerce.agent.rag.embedding.EmbeddingService;
import com.ecommerce.agent.rag.vector.VectorStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RagSearchService {

    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;
    private final KbDocChunkMapper chunkMapper;
    private final KbDocumentMapper documentMapper;
    private final RagEngineConfig ragEngineConfig;

    public List<RagSearchResult> search(Long tenantId, Long shopId, Long kbId, String query, int topK) {
        if (tenantId == null || shopId == null) {
            throw new IllegalArgumentException("tenantId and shopId are required for RAG search");
        }
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("search query must not be empty");
        }

        float[] queryVector = embeddingService.embed(query);
        List<VectorStoreService.SearchResult> results = vectorStoreService.search(queryVector, tenantId, shopId, kbId, topK);

        double threshold = ragEngineConfig.getSimilarityThreshold();
        List<RagSearchResult> searchResults = new ArrayList<>();
        for (VectorStoreService.SearchResult result : results) {
            if (result.getScore() < threshold) {
                continue;
            }
            KbDocChunk chunk = chunkMapper.selectById(result.getChunkId());
            if (chunk != null && "ACTIVE".equals(chunk.getStatus())) {
                RagSearchResult sr = new RagSearchResult();
                sr.setChunkContent(chunk.getContent());
                sr.setScore(result.getScore());
                sr.setPageNo(chunk.getPageNo());
                sr.setSectionTitle(chunk.getSectionTitle());
                // Get doc name from kb_document
                KbDocument doc = documentMapper.selectById(chunk.getDocId());
                sr.setDocName(doc != null ? doc.getDocName() : "未知文档");
                searchResults.add(sr);
            }
        }
        return searchResults;
    }
}
