package com.ecommerce.agent.policy;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Set;

/**
 * 风险评估策略
 * 检查频繁操作、大额操作、异常行为
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RiskPolicy implements Policy {

    /** 策略名称 */
    private static final String POLICY_NAME = "RiskPolicy";

    /** 高风险操作集合 */
    private static final Set<String> HIGH_RISK_ACTIONS = Set.of(
            "payment_process", "order_cancel", "after_sale_approve",
            "user_delete", "product_delete", "refund_process"
    );

    /** 中风险操作集合 */
    private static final Set<String> MEDIUM_RISK_ACTIONS = Set.of(
            "order_create", "after_sale_apply", "product_update",
            "agent_config", "workflow_manage"
    );

    /** 频率限制：每分钟最大操作次数 */
    private static final int MAX_OPS_PER_MINUTE = 30;

    /** Redis Key 模板：用户操作频率 */
    private static final String KEY_USER_OPS_RATE = "risk:user:%d:ops:minute";

    /** 大额阈值 */
    private static final long HIGH_AMOUNT_THRESHOLD = 10000;

    private final StringRedisTemplate redisTemplate;

    @Override
    public String getName() {
        return POLICY_NAME;
    }

    @Override
    public int getOrder() {
        return 40;
    }

    @Override
    public PolicyResult evaluate(PolicyContext context) {
        Long userId = context.getUserId();
        String action = context.getAction();

        if (userId == null || action == null) {
            return PolicyResult.allow(POLICY_NAME);
        }

        // 1. 检查操作频率
        PolicyResult rateResult = checkOperationRate(userId);
        if (rateResult.isDenied()) {
            return rateResult;
        }

        // 2. 检查高风险操作
        if (HIGH_RISK_ACTIONS.contains(action)) {
            log.warn("High-risk action detected: user={}, action={}", userId, action);

            // 检查是否有大额操作
            Long amount = context.getLongParam("amount");
            if (amount != null && amount > HIGH_AMOUNT_THRESHOLD) {
                log.warn("High amount operation: user={}, action={}, amount={}", userId, action, amount);
                return PolicyResult.requireHumanReview(POLICY_NAME,
                        "高风险大额操作需要人工审核: amount=" + amount)
                        .withContext("action", action)
                        .withContext("amount", amount);
            }

            return PolicyResult.requireConfirmation(POLICY_NAME,
                    "高风险操作需要二次确认: " + action)
                    .withContext("action", action);
        }

        // 3. 检查中风险操作
        if (MEDIUM_RISK_ACTIONS.contains(action)) {
            log.info("Medium-risk action detected: user={}, action={}", userId, action);
            return PolicyResult.requireConfirmation(POLICY_NAME,
                    "中风险操作需要二次确认: " + action)
                    .withContext("action", action);
        }

        return PolicyResult.allow(POLICY_NAME);
    }

    /**
     * 检查用户操作频率
     */
    private PolicyResult checkOperationRate(Long userId) {
        String key = String.format(KEY_USER_OPS_RATE, userId);

        String countStr = redisTemplate.opsForValue().get(key);
        int count = countStr != null ? Integer.parseInt(countStr) : 0;

        if (count >= MAX_OPS_PER_MINUTE) {
            log.warn("User [{}] operation rate exceeded: {}/{}", userId, count, MAX_OPS_PER_MINUTE);
            return PolicyResult.deny(POLICY_NAME,
                    "操作过于频繁，请稍后再试")
                    .withContext("current", count)
                    .withContext("limit", MAX_OPS_PER_MINUTE);
        }

        // 递增计数器
        redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, Duration.ofMinutes(1));

        return PolicyResult.allow(POLICY_NAME);
    }
}
