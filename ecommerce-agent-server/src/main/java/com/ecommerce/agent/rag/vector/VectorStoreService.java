package com.ecommerce.agent.rag.vector;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
public class VectorStoreService {

    @Data
    public static class VectorRecord {
        private String vectorId;
        private float[] vector;
        private Long tenantId;
        private Long shopId;
        private Long kbId;
        private Long docId;
        private Long chunkId;
        private String status;
    }

    @Data
    public static class SearchResult {
        private String vectorId;
        private float score;
        private Long docId;
        private Long chunkId;
    }

    private final Map<String, VectorRecord> store = new ConcurrentHashMap<>();

    public void upsert(String vectorId, float[] vector, Long tenantId, Long shopId, Long kbId, Long docId, Long chunkId) {
        VectorRecord record = new VectorRecord();
        record.setVectorId(vectorId);
        record.setVector(vector);
        record.setTenantId(tenantId);
        record.setShopId(shopId);
        record.setKbId(kbId);
        record.setDocId(docId);
        record.setChunkId(chunkId);
        record.setStatus("ACTIVE");
        store.put(vectorId, record);
        log.debug("Upserted vector: {}", vectorId);
    }

    public List<SearchResult> search(float[] queryVector, Long tenantId, Long shopId, Long kbId, int topK) {
        return store.values().stream()
            .filter(r -> r.getTenantId().equals(tenantId))
            .filter(r -> r.getShopId().equals(shopId))
            .filter(r -> kbId == null || r.getKbId().equals(kbId))
            .filter(r -> "ACTIVE".equals(r.getStatus()))
            .map(r -> {
                SearchResult result = new SearchResult();
                result.setVectorId(r.getVectorId());
                result.setScore(cosineSimilarity(queryVector, r.getVector()));
                result.setDocId(r.getDocId());
                result.setChunkId(r.getChunkId());
                return result;
            })
            .sorted(Comparator.comparing(SearchResult::getScore).reversed())
            .limit(topK)
            .collect(Collectors.toList());
    }

    public void deleteByDocId(Long docId) {
        store.values().removeIf(r -> r.getDocId().equals(docId));
        log.debug("Deleted vectors for doc: {}", docId);
    }

    private float cosineSimilarity(float[] a, float[] b) {
        float dot = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
        }
        return dot; // vectors are already normalized
    }
}
