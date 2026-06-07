package com.ecommerce.agent.rag.tool;

import com.ecommerce.agent.rag.dto.RagSearchResult;
import com.ecommerce.agent.rag.service.RagSearchService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class RagKnowledgeTool {

    private final RagSearchService ragSearchService;

    @Tool("搜索店铺知识库，根据用户问题检索相关文档片段。用于回答店铺政策、售后规则、发货规则、商品说明、FAQ等问题。")
    public String searchShopKnowledge(String query) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            return "知识库服务暂时不可用";
        }

        try {
            List<RagSearchResult> results = ragSearchService.search(tenantId, shopId, null, query, 5);
            if (results.isEmpty()) {
                return "当前知识库中没有找到与\"" + query + "\"相关的资料。";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("从知识库中找到以下相关资料：\n\n");
            for (int i = 0; i < results.size(); i++) {
                RagSearchResult r = results.get(i);
                sb.append("[").append(i + 1).append("] ")
                  .append("来源：").append(r.getDocName()).append("\n")
                  .append(r.getChunkContent()).append("\n\n");
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("RAG search error", e);
            return "知识库检索失败，请稍后重试。";
        }
    }
}
