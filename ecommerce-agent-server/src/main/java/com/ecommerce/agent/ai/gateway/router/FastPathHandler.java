package com.ecommerce.agent.ai.gateway.router;

import com.ecommerce.agent.ai.gateway.AiTraceConstants;
import com.ecommerce.agent.ai.gateway.AiTraceStepService;
import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.dto.response.AgentChatResponse;
import com.ecommerce.agent.dto.response.LogisticsResponse;
import com.ecommerce.agent.dto.response.SalesOrderResponse;
import com.ecommerce.agent.service.LogisticsService;
import com.ecommerce.agent.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;

/**
 * FAST_PATH 处理器 — 确定性查询，直接调用业务服务，不经过模型。
 * <p>
 * 支持：
 * - 订单查询（按用户）
 * - 物流查询（按订单）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FastPathHandler {

    private final OrderService orderService;
    private final LogisticsService logisticsService;
    private final AiTraceStepService stepService;

    /**
     * 处理确定性查询请求
     *
     * @param message  用户消息
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @param traceId  链路追踪ID
     * @return Agent 响应
     */
    public AgentChatResponse handle(String message, Long userId, Long tenantId, String traceId) {
        long startTime = System.currentTimeMillis();

        try {
            String lower = message.toLowerCase(Locale.ROOT);
            String reply;

            if (containsAny(lower, "订单", "order")) {
                reply = handleOrderQuery(userId);
            } else if (containsAny(lower, "物流", "tracking", "快递")) {
                reply = handleLogisticsQuery(userId);
            } else {
                reply = "抱歉，我暂时无法处理该查询，请尝试更详细地描述您的需求。";
            }

            long latency = System.currentTimeMillis() - startTime;
            stepService.recordStep(traceId, AiTraceConstants.STEP_TOOL_CALL,
                    "FAST_PATH", null, Map.of("reply", truncate(reply, 200)), latency);

            AgentChatResponse response = new AgentChatResponse();
            response.setReply(reply);
            return response;

        } catch (Exception e) {
            long latency = System.currentTimeMillis() - startTime;
            log.error("[{}] FastPathHandler error: {}", traceId, e.getMessage(), e);
            stepService.recordErrorStep(traceId, AiTraceConstants.STEP_ERROR,
                    "FAST_PATH 异常", null, e.getMessage(), latency);

            AgentChatResponse fallback = new AgentChatResponse();
            fallback.setReply("查询失败，请稍后重试。");
            return fallback;
        }
    }

    private String handleOrderQuery(Long userId) {
        PageResult<SalesOrderResponse> orders = orderService.getUserOrders(userId, null, 1, 5);
        if (orders == null || orders.getRecords() == null || orders.getRecords().isEmpty()) {
            return "您目前没有订单记录。";
        }

        StringBuilder sb = new StringBuilder("您的最近订单：\n");
        for (SalesOrderResponse order : orders.getRecords()) {
            sb.append("- 订单号: ").append(order.getOrderNo())
                    .append(", 状态: ").append(order.getStatusDesc() != null ? order.getStatusDesc() : "未知")
                    .append(", 金额: ").append(order.getPayableAmount())
                    .append("\n");
        }
        return sb.toString().trim();
    }

    private String handleLogisticsQuery(Long userId) {
        // 查询用户最近订单的物流信息
        PageResult<SalesOrderResponse> orders = orderService.getUserOrders(userId, null, 1, 1);
        if (orders == null || orders.getRecords() == null || orders.getRecords().isEmpty()) {
            return "您目前没有订单，无法查询物流信息。";
        }

        SalesOrderResponse latestOrder = orders.getRecords().get(0);
        try {
            LogisticsResponse logistics = logisticsService.getLogisticsInfo(latestOrder.getOrderId());
            if (logistics == null) {
                return "订单 " + latestOrder.getOrderNo() + " 暂无物流信息。";
            }
            return "订单 " + latestOrder.getOrderNo() + " 的物流状态：\n"
                    + "- 快递公司: " + (logistics.getCompanyName() != null ? logistics.getCompanyName() : "未知") + "\n"
                    + "- 快递单号: " + (logistics.getTrackingNo() != null ? logistics.getTrackingNo() : "未知") + "\n"
                    + "- 当前状态: " + (logistics.getStatusDesc() != null ? logistics.getStatusDesc() : "未知");
        } catch (Exception e) {
            log.warn("[FastPathHandler] Logistics query failed for order {}: {}", latestOrder.getOrderId(), e.getMessage());
            return "订单 " + latestOrder.getOrderNo() + " 的物流信息查询失败，请稍后重试。";
        }
    }

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return null;
        return s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }
}
