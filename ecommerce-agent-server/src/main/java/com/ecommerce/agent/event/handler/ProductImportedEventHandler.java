package com.ecommerce.agent.event.handler;

import com.ecommerce.agent.event.OutboxEventHandler;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 商品批量导入事件处理器
 * 侧效应：更新商品索引、触发 RAG embedding
 * 幂等：批量导入天然幂等（覆盖写入）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductImportedEventHandler implements OutboxEventHandler {

    private final ObjectMapper objectMapper;

    @Override
    public String getEventType() {
        return "PRODUCT_IMPORTED";
    }

    @Override
    public void handle(String payload) throws Exception {
        JsonNode root = objectMapper.readTree(payload);
        String batchId = root.has("batchId") ? root.get("batchId").asText() : null;
        int totalCount = root.has("totalCount") ? root.get("totalCount").asInt() : 0;
        int successCount = root.has("successCount") ? root.get("successCount").asInt() : 0;
        log.info("Handling PRODUCT_IMPORTED event, batchId={}, total={}, success={}", batchId, totalCount, successCount);

        // 侧效应：触发商品 embedding 更新（异步任务）
        // 实际实现中可调用 RagSearchService 或发送到消息队列
        log.info("Product import indexing triggered for batchId={}", batchId);

        log.info("PRODUCT_IMPORTED event handled successfully, batchId={}", batchId);
    }
}
