package com.ecommerce.agent.enums;

/**
 * 意图类型枚举
 * 定义 RouterAgent 可识别的所有用户意图
 */
public enum IntentType {

    /** 商品搜索 */
    PRODUCT_SEARCH,
    /** 商品对比 */
    PRODUCT_COMPARE,
    /** 创建订单 */
    ORDER_CREATE,
    /** 订单查询 */
    ORDER_QUERY,
    /** 物流查询 */
    LOGISTICS_QUERY,
    /** 售后问题 */
    AFTER_SALE,
    /** 知识库问答 */
    KNOWLEDGE_QA,
    /** 营销文案 */
    MARKETING_COPY,
    /** 风控检查 */
    RISK_CHECK,
    /** 人工客服 */
    HUMAN_SERVICE,
    /** 未知意图 */
    UNKNOWN;

    /**
     * 安全解析字符串为 IntentType，解析失败返回 UNKNOWN
     */
    public static IntentType fromString(String value) {
        if (value == null || value.isBlank()) {
            return UNKNOWN;
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }
}
