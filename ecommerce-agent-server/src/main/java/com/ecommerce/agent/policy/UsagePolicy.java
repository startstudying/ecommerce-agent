package com.ecommerce.agent.policy;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Map;

/**
 * 用量限制策略
 * 检查试用额度（每日会话数、Token 数、商品数、知识条数）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UsagePolicy implements Policy {

    /** 策略名称 */
    private static final String POLICY_NAME = "UsagePolicy";

    /** 试用默认限制 */
    private static final int TRIAL_MAX_SESSIONS_PER_DAY = 50;
    private static final int TRIAL_MAX_TOKENS_PER_DAY = 100_000;
    private static final int TRIAL_MAX_PRODUCTS = 100;
    private static final int TRIAL_MAX_KNOWLEDGE_ITEMS = 200;

    /** Redis Key 模板 */
    private static final String KEY_SESSIONS_DAILY = "usage:tenant:%d:sessions:daily:%s";
    private static final String KEY_TOKENS_DAILY = "usage:tenant:%d:tokens:daily:%s";
    private static final String KEY_PRODUCTS_TOTAL = "usage:tenant:%d:products:total";
    private static final String KEY_KNOWLEDGE_TOTAL = "usage:tenant:%d:knowledge:total";

    private final StringRedisTemplate redisTemplate;

    @Override
    public String getName() {
        return POLICY_NAME;
    }

    @Override
    public int getOrder() {
        return 30;
    }

    @Override
    public PolicyResult evaluate(PolicyContext context) {
        Long tenantId = context.getTenantId();
        if (tenantId == null) {
            return PolicyResult.allow(POLICY_NAME);
        }

        String action = context.getAction();
        if (action == null) {
            return PolicyResult.allow(POLICY_NAME);
        }

        // 根据 action 类型检查不同的配额
        return switch (action) {
            case "ai_chat" -> checkSessionLimit(tenantId);
            case "tool_call" -> checkTokenLimit(tenantId, context);
            case "product_create" -> checkProductLimit(tenantId);
            case "knowledge_manage" -> checkKnowledgeLimit(tenantId);
            default -> PolicyResult.allow(POLICY_NAME);
        };
    }

    /**
     * 检查每日会话数限制
     */
    private PolicyResult checkSessionLimit(Long tenantId) {
        String today = LocalDate.now().toString();
        String key = String.format(KEY_SESSIONS_DAILY, tenantId, today);

        String countStr = redisTemplate.opsForValue().get(key);
        int count = countStr != null ? Integer.parseInt(countStr) : 0;

        if (count >= TRIAL_MAX_SESSIONS_PER_DAY) {
            log.warn("Tenant [{}] daily session limit exceeded: {}/{}", tenantId, count, TRIAL_MAX_SESSIONS_PER_DAY);
            return PolicyResult.limitExceeded(POLICY_NAME,
                    "每日会话数已达上限(" + TRIAL_MAX_SESSIONS_PER_DAY + "次)，请升级套餐")
                    .withContext("current", count)
                    .withContext("limit", TRIAL_MAX_SESSIONS_PER_DAY);
        }

        // 递增计数器
        redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, Duration.ofDays(1));

        return PolicyResult.allow(POLICY_NAME);
    }

    /**
     * 检查每日 Token 数限制
     */
    private PolicyResult checkTokenLimit(Long tenantId, PolicyContext context) {
        String today = LocalDate.now().toString();
        String key = String.format(KEY_TOKENS_DAILY, tenantId, today);

        String countStr = redisTemplate.opsForValue().get(key);
        int count = countStr != null ? Integer.parseInt(countStr) : 0;

        // 从参数中获取本次消耗的 token 数
        Integer tokens = context.getIntParam("tokens");
        int tokensToConsume = tokens != null ? tokens : 0;

        if (count + tokensToConsume > TRIAL_MAX_TOKENS_PER_DAY) {
            log.warn("Tenant [{}] daily token limit exceeded: {}/{}", tenantId, count, TRIAL_MAX_TOKENS_PER_DAY);
            return PolicyResult.limitExceeded(POLICY_NAME,
                    "每日Token数已达上限(" + TRIAL_MAX_TOKENS_PER_DAY + "Token)，请升级套餐")
                    .withContext("current", count)
                    .withContext("limit", TRIAL_MAX_TOKENS_PER_DAY);
        }

        return PolicyResult.allow(POLICY_NAME);
    }

    /**
     * 检查商品数量限制
     */
    private PolicyResult checkProductLimit(Long tenantId) {
        String key = String.format(KEY_PRODUCTS_TOTAL, tenantId);

        String countStr = redisTemplate.opsForValue().get(key);
        int count = countStr != null ? Integer.parseInt(countStr) : 0;

        if (count >= TRIAL_MAX_PRODUCTS) {
            log.warn("Tenant [{}] product limit exceeded: {}/{}", tenantId, count, TRIAL_MAX_PRODUCTS);
            return PolicyResult.limitExceeded(POLICY_NAME,
                    "商品数已达上限(" + TRIAL_MAX_PRODUCTS + "个)，请升级套餐")
                    .withContext("current", count)
                    .withContext("limit", TRIAL_MAX_PRODUCTS);
        }

        return PolicyResult.allow(POLICY_NAME);
    }

    /**
     * 检查知识条目数量限制
     */
    private PolicyResult checkKnowledgeLimit(Long tenantId) {
        String key = String.format(KEY_KNOWLEDGE_TOTAL, tenantId);

        String countStr = redisTemplate.opsForValue().get(key);
        int count = countStr != null ? Integer.parseInt(countStr) : 0;

        if (count >= TRIAL_MAX_KNOWLEDGE_ITEMS) {
            log.warn("Tenant [{}] knowledge limit exceeded: {}/{}", tenantId, count, TRIAL_MAX_KNOWLEDGE_ITEMS);
            return PolicyResult.limitExceeded(POLICY_NAME,
                    "知识条目数已达上限(" + TRIAL_MAX_KNOWLEDGE_ITEMS + "条)，请升级套餐")
                    .withContext("current", count)
                    .withContext("limit", TRIAL_MAX_KNOWLEDGE_ITEMS);
        }

        return PolicyResult.allow(POLICY_NAME);
    }
}
