package com.ecommerce.agent.agent;

import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.Map;

/**
 * 提示词构建器
 */
@UtilityClass
public class PromptBuilder {

    /**
     * 构建商品推荐提示词
     *
     * @param userNeeds    用户需求
     * @param productList  商品列表
     * @return 完整提示词
     */
    public String buildRecommendPrompt(String userNeeds, List<Map<String, Object>> productList) {
        StringBuilder sb = new StringBuilder();
        sb.append("用户需求：").append(userNeeds).append("\n\n");
        sb.append("可选商品列表：\n");

        for (int i = 0; i < productList.size(); i++) {
            Map<String, Object> product = productList.get(i);
            sb.append(i + 1).append(". ")
                    .append(product.getOrDefault("name", "未知商品"))
                    .append(" - ¥").append(product.getOrDefault("price", "0"))
                    .append(" - ").append(product.getOrDefault("description", ""))
                    .append("\n");
        }

        sb.append("\n请根据用户需求，从以上商品中推荐最合适的1-3个，并说明推荐理由。");
        return sb.toString();
    }

    /**
     * 构建订单查询提示词
     *
     * @param orderInfo 订单信息
     * @param userQuestion 用户问题
     * @return 完整提示词
     */
    public String buildOrderQueryPrompt(Map<String, Object> orderInfo, String userQuestion) {
        StringBuilder sb = new StringBuilder();
        sb.append("订单信息：\n");
        sb.append("- 订单号：").append(orderInfo.getOrDefault("orderNo", "")).append("\n");
        sb.append("- 订单状态：").append(orderInfo.getOrDefault("status", "")).append("\n");
        sb.append("- 下单时间：").append(orderInfo.getOrDefault("createTime", "")).append("\n");
        sb.append("- 商品总额：¥").append(orderInfo.getOrDefault("totalAmount", "0")).append("\n");
        sb.append("- 实付金额：¥").append(orderInfo.getOrDefault("payAmount", "0")).append("\n");

        sb.append("\n用户问题：").append(userQuestion);
        sb.append("\n\n请根据订单信息回答用户问题。");
        return sb.toString();
    }

    /**
     * 构建会话上下文提示词
     *
     * @param recentMessages 最近消息记录
     * @param currentMessage 当前消息
     * @return 完整提示词
     */
    public String buildContextPrompt(List<String> recentMessages, String currentMessage) {
        StringBuilder sb = new StringBuilder();

        if (!recentMessages.isEmpty()) {
            sb.append("以下是与用户的最近对话记录（按时间倒序）：\n\n");
            for (int i = recentMessages.size() - 1; i >= 0; i--) {
                sb.append(recentMessages.get(i)).append("\n");
            }
            sb.append("\n---\n\n");
        }

        sb.append("当前用户消息：").append(currentMessage);
        return sb.toString();
    }

    /**
     * 构建意图识别提示词
     *
     * @param userMessage 用户消息
     * @return 完整提示词
     */
    public String buildIntentRecognitionPrompt(String userMessage) {
        return """
                请分析以下用户消息，识别用户意图。
                可选意图：QUERY_PRODUCT（查询商品）、RECOMMEND（商品推荐）、
                QUERY_ORDER（查询订单）、PLACE_ORDER（下单购买）、
                AFTER_SALE（售后咨询）、CHAT（闲聊）

                请只返回意图标识，不要其他内容。

                用户消息：%s
                """.formatted(userMessage);
    }
}
