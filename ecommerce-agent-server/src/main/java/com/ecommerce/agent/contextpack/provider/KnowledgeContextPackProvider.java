package com.ecommerce.agent.contextpack.provider;

import com.ecommerce.agent.contextpack.ContextPack;
import com.ecommerce.agent.contextpack.ContextPackProvider;
import com.ecommerce.agent.contextpack.ContextPackRequest;
import com.ecommerce.agent.rag.dto.RagSearchResult;
import com.ecommerce.agent.rag.service.RagSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 知识库（RAG）上下文包提供者
 * 使用用户消息进行 RAG 检索，将相关知识片段作为上下文。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KnowledgeContextPackProvider implements ContextPackProvider {

    private final RagSearchService ragSearchService;

    @Override
    public String getName() {
        return "knowledge-context";
    }

    @Override
    public int getDefaultPriority() {
        return 6;
    }

    @Override
    public int getDefaultTokenBudget() {
        return 1500;
    }

    @Override
    public ContextPack build(ContextPackRequest request) {
        String userMessage = request.getUserMessage();
        Long tenantId = request.getTenantId();
        Long shopId = request.getShopId();

        if (userMessage == null || userMessage.isBlank() || tenantId == null || shopId == null) {
            return null;
        }

        try {
            // 使用用户消息作为 RAG 查询，检索 top 3
            List<RagSearchResult> results = ragSearchService.search(tenantId, shopId, null, userMessage, 3);
            if (results == null || results.isEmpty()) {
                return null;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("相关知识库内容:\n");
            for (int i = 0; i < results.size(); i++) {
                RagSearchResult r = results.get(i);
                sb.append(i + 1).append(". ");
                if (r.getDocName() != null) {
                    sb.append("[").append(r.getDocName()).append("] ");
                }
                if (r.getSectionTitle() != null) {
                    sb.append(r.getSectionTitle()).append(": ");
                }
                sb.append(r.getChunkContent());
                sb.append("\n");
            }

            return ContextPack.builder()
                    .name(getName())
                    .priority(getDefaultPriority())
                    .tokenBudget(getDefaultTokenBudget())
                    .content(sb.toString())
                    .compressed(false)
                    .metadata(Map.of("resultCount", results.size()))
                    .build();
        } catch (Exception e) {
            log.debug("RAG search failed for tenant={}, shopId={}: {}", tenantId, shopId, e.getMessage());
            return null;
        }
    }
}
