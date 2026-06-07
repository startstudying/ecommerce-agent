package com.ecommerce.agent.ai.gateway.router;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * 意图分类器 — 基于关键词快速分类，无需模型调用。
 * 将用户消息路由到最合适的执行路径。
 */
@Slf4j
@Component
public class IntentClassifier {

    private static final List<String> FAST_KEYWORDS = List.of(
            "订单状态", "查物流", "物流查询", "我的订单", "订单查询",
            "order status", "tracking", "where is my order"
    );

    private static final List<String> TOOL_KEYWORDS = List.of(
            "查商品", "搜索商品", "库存", "价格", "多少钱",
            "search", "stock", "price", "product", "购物车"
    );

    private static final List<String> RAG_KEYWORDS = List.of(
            "退货政策", "发货时间", "售后", "怎么退", "退换货",
            "保修", "发票", "售后政策", "配送规则",
            "policy", "return", "faq", "warranty", "refund policy"
    );

    /**
     * 根据用户消息分类执行路径
     *
     * @param message  用户消息
     * @param tenantId 租户ID（预留，后续可用于个性化分类）
     * @return 执行路径
     */
    public ExecutionPath classify(String message, Long tenantId) {
        if (message == null || message.isBlank()) {
            return ExecutionPath.AGENT_PATH;
        }

        String lower = message.toLowerCase(Locale.ROOT);

        // FAST_PATH 优先 — 确定性查询最快
        for (String kw : FAST_KEYWORDS) {
            if (lower.contains(kw.toLowerCase(Locale.ROOT))) {
                log.info("[IntentClassifier] tenant={}, message='{}' -> FAST_PATH (matched: '{}')",
                        tenantId, truncate(message, 50), kw);
                return ExecutionPath.FAST_PATH;
            }
        }

        // RAG_PATH — 知识库问答
        for (String kw : RAG_KEYWORDS) {
            if (lower.contains(kw.toLowerCase(Locale.ROOT))) {
                log.info("[IntentClassifier] tenant={}, message='{}' -> RAG_PATH (matched: '{}')",
                        tenantId, truncate(message, 50), kw);
                return ExecutionPath.RAG_PATH;
            }
        }

        // TOOL_PATH — 单工具调用
        for (String kw : TOOL_KEYWORDS) {
            if (lower.contains(kw.toLowerCase(Locale.ROOT))) {
                log.info("[IntentClassifier] tenant={}, message='{}' -> TOOL_PATH (matched: '{}')",
                        tenantId, truncate(message, 50), kw);
                return ExecutionPath.TOOL_PATH;
            }
        }

        // 默认走完整 Agent
        log.info("[IntentClassifier] tenant={}, message='{}' -> AGENT_PATH (default)",
                tenantId, truncate(message, 50));
        return ExecutionPath.AGENT_PATH;
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return null;
        return s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }
}
