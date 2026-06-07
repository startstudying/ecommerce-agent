package com.ecommerce.agent.policy;

/**
 * 策略决策枚举
 */
public enum PolicyDecision {

    /** 允许 */
    ALLOW,

    /** 拒绝 */
    DENY,

    /** 需要二次确认 */
    REQUIRE_CONFIRMATION,

    /** 需要人工审核 */
    REQUIRE_HUMAN_REVIEW,

    /** 额度超限 */
    LIMIT_EXCEEDED
}
