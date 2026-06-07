package com.ecommerce.agent.policy;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 策略评估结果
 */
@Data
public class PolicyResult {

    /** 决策 */
    private PolicyDecision decision;

    /** 原因说明 */
    private String reason;

    /** 做出决策的策略名称 */
    private String policyName;

    /** 附加上下文信息 */
    private Map<String, Object> context;

    public PolicyResult() {
        this.context = new HashMap<>();
    }

    public PolicyResult(PolicyDecision decision, String policyName, String reason) {
        this.decision = decision;
        this.policyName = policyName;
        this.reason = reason;
        this.context = new HashMap<>();
    }

    /**
     * 创建允许结果
     */
    public static PolicyResult allow(String policyName) {
        return new PolicyResult(PolicyDecision.ALLOW, policyName, null);
    }

    /**
     * 创建拒绝结果
     */
    public static PolicyResult deny(String policyName, String reason) {
        return new PolicyResult(PolicyDecision.DENY, policyName, reason);
    }

    /**
     * 创建需要二次确认结果
     */
    public static PolicyResult requireConfirmation(String policyName, String reason) {
        return new PolicyResult(PolicyDecision.REQUIRE_CONFIRMATION, policyName, reason);
    }

    /**
     * 创建需要人工审核结果
     */
    public static PolicyResult requireHumanReview(String policyName, String reason) {
        return new PolicyResult(PolicyDecision.REQUIRE_HUMAN_REVIEW, policyName, reason);
    }

    /**
     * 创建额度超限结果
     */
    public static PolicyResult limitExceeded(String policyName, String reason) {
        return new PolicyResult(PolicyDecision.LIMIT_EXCEEDED, policyName, reason);
    }

    /**
     * 添加上下文信息
     */
    public PolicyResult withContext(String key, Object value) {
        this.context.put(key, value);
        return this;
    }

    /**
     * 判断是否允许
     */
    public boolean isAllowed() {
        return decision == PolicyDecision.ALLOW;
    }

    /**
     * 判断是否拒绝
     */
    public boolean isDenied() {
        return decision == PolicyDecision.DENY;
    }
}
