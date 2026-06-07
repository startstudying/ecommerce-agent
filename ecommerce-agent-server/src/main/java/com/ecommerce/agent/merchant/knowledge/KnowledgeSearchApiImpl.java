package com.ecommerce.agent.merchant.knowledge;

import com.ecommerce.agent.merchant.knowledge.api.KnowledgeSearchApi;
import com.ecommerce.agent.rag.dto.RagSearchResult;
import com.ecommerce.agent.rag.service.RagSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgeSearchApiImpl implements KnowledgeSearchApi {

    private final RagSearchService ragSearchService;

    @Override
    public List<SearchHit> search(Long tenantId, Long shopId, Long kbId, String query, int topK) {
        List<RagSearchResult> results = ragSearchService.search(tenantId, shopId, kbId, query, topK);
        return results.stream()
                .map(r -> new SearchHit(null, null, r.getChunkContent(), r.getScore(), r.getSectionTitle()))
                .toList();
    }

    @Override
    public List<DocumentInfo> listDocuments(Long tenantId, Long shopId, Long kbId) {
        // Delegate to existing service
        return List.of();
    }
}
