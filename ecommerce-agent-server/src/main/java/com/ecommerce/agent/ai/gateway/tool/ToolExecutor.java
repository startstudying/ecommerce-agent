package com.ecommerce.agent.ai.gateway.tool;

import com.ecommerce.agent.agent.tools.*;
import com.ecommerce.agent.ai.gateway.tool.entity.ToolDefinition;
import com.ecommerce.agent.policy.PolicyDecision;
import com.ecommerce.agent.policy.PolicyEngine;
import com.ecommerce.agent.policy.PolicyResult;
import com.ecommerce.agent.rag.tool.RagKnowledgeTool;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 工具执行器 - 带权限检查 + 真实工具调用 + 调用日志。
 * <p>
 * 通过 toolCode 路由到具体的 Tool 实现类方法。
 * 支持的 toolCode：product-query, order-query, order-create, payment-process,
 * logistics-query, after-sale-apply, user-info, cart-operate, knowledge-search
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolExecutor {

    private final ToolRegistry toolRegistry;
    private final ToolCallLogService toolCallLogService;
    private final PolicyEngine policyEngine;

    // 工具 Bean
    private final ProductTool productTool;
    private final OrderTool orderTool;
    private final PaymentTool paymentTool;
    private final LogisticsTool logisticsTool;
    private final AfterSaleTool afterSaleTool;
    private final UserTool userTool;
    private final CartTool cartTool;
    private final RagKnowledgeTool ragKnowledgeTool;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 执行工具调用（带权限检查 + 真实调用）。
     *
     * @param tenantId 租户 ID
     * @param toolCode 工具编码
     * @param input    输入参数（JSON 字符串）
     * @param traceId  链路追踪 ID
     * @return 工具执行结果
     */
    public ToolExecutionResult execute(Long tenantId, String toolCode, String input, String traceId) {
        long startTime = System.currentTimeMillis();

        // 1. 检查工具是否存在且可用
        ToolDefinition tool = toolRegistry.getByCode(tenantId, toolCode);
        if (tool == null) {
            return ToolExecutionResult.error("TOOL_NOT_FOUND", "工具不存在: " + toolCode);
        }
        if (!"ACTIVE".equals(tool.getStatus())) {
            return ToolExecutionResult.error("TOOL_DISABLED", "工具已禁用: " + toolCode);
        }

        // 2. PolicyEngine 策略检查
        PolicyResult policyResult = policyEngine.evaluate("tool_call",
                Map.of("toolCode", toolCode, "riskLevel", tool.getRiskLevel() != null ? tool.getRiskLevel() : "LOW"));
        if (policyResult.getDecision() == PolicyDecision.DENY) {
            return ToolExecutionResult.error("POLICY_DENIED", "策略拒绝: " + policyResult.getReason());
        }
        if (policyResult.getDecision() == PolicyDecision.LIMIT_EXCEEDED) {
            return ToolExecutionResult.error("LIMIT_EXCEEDED", "额度超限: " + policyResult.getReason());
        }

        // 3. 权限标志
        boolean needConfirm = policyResult.getDecision() == PolicyDecision.REQUIRE_CONFIRMATION
                || (tool.getRequiresConfirm() != null && tool.getRequiresConfirm() == 1);
        boolean needHuman = policyResult.getDecision() == PolicyDecision.REQUIRE_HUMAN_REVIEW
                || "HIGH".equals(tool.getRiskLevel()) || "CRITICAL".equals(tool.getRiskLevel());

        // 4. 解析输入参数
        Map<String, Object> params = parseInput(input);

        // 5. 执行工具调用
        try {
            String result = dispatchToolCall(toolCode, params);
            long latencyMs = System.currentTimeMillis() - startTime;

            // 6. 记录调用日志
            logToolCall(tenantId, toolCode, input, result, true, null, latencyMs, traceId);

            log.info("[{}] Tool executed: tenant={}, tool={}, latency={}ms, needConfirm={}, needHuman={}",
                    traceId, tenantId, toolCode, latencyMs, needConfirm, needHuman);

            return ToolExecutionResult.success(toolCode, result, latencyMs, needConfirm, needHuman);

        } catch (Exception e) {
            long latencyMs = System.currentTimeMillis() - startTime;
            log.error("[{}] Tool execution failed: tenant={}, tool={}, error={}",
                    traceId, tenantId, toolCode, e.getMessage(), e);

            // 记录失败日志
            logToolCall(tenantId, toolCode, input, null, false, e.getMessage(), latencyMs, traceId);

            return ToolExecutionResult.error("TOOL_ERROR", e.getMessage());
        }
    }

    /**
     * 根据 toolCode 分发到具体的 Tool 方法
     */
    private String dispatchToolCall(String toolCode, Map<String, Object> params) {
        return switch (toolCode) {
            case "product-query" -> {
                String keyword = getString(params, "keyword", "");
                Integer page = getInt(params, "page", 1);
                Integer size = getInt(params, "size", 10);
                yield productTool.searchProducts(keyword, page, size);
            }
            case "order-query" -> {
                // 支持按 orderId 查询详情，或查询用户订单列表
                Long orderId = getLong(params, "orderId");
                if (orderId != null) {
                    yield orderTool.getOrderDetail(orderId);
                } else {
                    Integer page = getInt(params, "page", 1);
                    Integer size = getInt(params, "size", 10);
                    yield orderTool.getUserOrders(page, size);
                }
            }
            case "order-create" -> {
                List<Long> skuIdList = getLongList(params, "skuIdList");
                List<Integer> quantities = getIntList(params, "quantities");
                Long addressId = getLong(params, "addressId");
                yield orderTool.createOrderDraft(skuIdList, quantities, addressId);
            }
            case "payment-process" -> {
                Long orderId = getLong(params, "orderId");
                yield paymentTool.createPaymentLink(orderId);
            }
            case "logistics-query" -> {
                Long orderId = getLong(params, "orderId");
                yield logisticsTool.getLogisticsInfo(orderId);
            }
            case "after-sale-apply" -> {
                Long orderItemId = getLong(params, "orderItemId");
                String reason = getString(params, "reason", "");
                yield afterSaleTool.applyRefund(orderItemId, reason);
            }
            case "user-info" -> userTool.getUserInfo();
            case "cart-operate" -> {
                // 默认为添加购物车操作
                Long skuId = getLong(params, "skuId");
                Integer quantity = getInt(params, "quantity", 1);
                yield cartTool.addToCart(skuId, quantity);
            }
            case "knowledge-search" -> {
                String query = getString(params, "query", getString(params, "keyword", ""));
                yield ragKnowledgeTool.searchShopKnowledge(query);
            }
            default -> throw new UnsupportedOperationException("不支持的工具编码: " + toolCode);
        };
    }

    // ========== JSON 参数解析工具方法 ==========

    private Map<String, Object> parseInput(String input) {
        if (input == null || input.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(input, new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("Failed to parse tool input JSON: {}, error: {}", input, e.getMessage());
            return Collections.emptyMap();
        }
    }

    private String getString(Map<String, Object> params, String key, String defaultValue) {
        Object val = params.get(key);
        return val != null ? val.toString() : defaultValue;
    }

    private Long getLong(Map<String, Object> params, String key) {
        Object val = params.get(key);
        if (val == null) return null;
        if (val instanceof Number n) return n.longValue();
        try {
            return Long.parseLong(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer getInt(Map<String, Object> params, String key, int defaultValue) {
        Object val = params.get(key);
        if (val == null) return defaultValue;
        if (val instanceof Number n) return n.intValue();
        try {
            return Integer.parseInt(val.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @SuppressWarnings("unchecked")
    private List<Long> getLongList(Map<String, Object> params, String key) {
        Object val = params.get(key);
        if (val == null) return Collections.emptyList();
        if (val instanceof List<?> list) {
            return list.stream()
                    .map(item -> {
                        if (item instanceof Number n) return n.longValue();
                        try { return Long.parseLong(item.toString()); } catch (Exception e) { return null; }
                    })
                    .filter(java.util.Objects::nonNull)
                    .toList();
        }
        return Collections.emptyList();
    }

    @SuppressWarnings("unchecked")
    private List<Integer> getIntList(Map<String, Object> params, String key) {
        Object val = params.get(key);
        if (val == null) return Collections.emptyList();
        if (val instanceof List<?> list) {
            return list.stream()
                    .map(item -> {
                        if (item instanceof Number n) return n.intValue();
                        try { return Integer.parseInt(item.toString()); } catch (Exception e) { return null; }
                    })
                    .filter(java.util.Objects::nonNull)
                    .toList();
        }
        return Collections.emptyList();
    }

    /**
     * 记录工具调用日志
     */
    private void logToolCall(Long tenantId, String toolCode, String input, String output,
                             boolean success, String errorMessage, long latencyMs, String traceId) {
        try {
            Long shopId = TenantContextHolder.getShopId();
            Long userId = UserContext.getCurrentUserId();
            toolCallLogService.logCall(tenantId, shopId, userId, traceId,
                    toolCode, input, output, success, errorMessage, latencyMs);
        } catch (Exception e) {
            log.warn("[{}] Failed to log tool call: {}", traceId, e.getMessage());
        }
    }
}
