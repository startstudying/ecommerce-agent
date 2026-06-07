package com.ecommerce.agent.ai.gateway.tool;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 工具调用速率限制器 - 限制每个会话/每分钟的工具调用次数。
 * <p>
 * 使用 Redis 滑动窗口实现，防止工具被滥用。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolCallRateLimiter {

    private final StringRedisTemplate redisTemplate;

    /**
     * 默认每会话最大调用次数
     */
    private static final int DEFAULT_MAX_CALLS_PER_SESSION = 50;

    /**
     * 默认每分钟最大调用次数
     */
    private static final int DEFAULT_MAX_CALLS_PER_MINUTE = 30;

    /**
     * Redis key 前缀
     */
    private static final String KEY_PREFIX_SESSION = "tool:rate:session:";
    private static final String KEY_PREFIX_MINUTE = "tool:rate:minute:";

    /**
     * 检查会话级别的调用是否被允许。
     *
     * @param sessionId 会话 ID
     * @param toolCode  工具编码
     * @return true 表示允许调用
     */
    public boolean isAllowedBySession(String sessionId, String toolCode) {
        if (sessionId == null || sessionId.isBlank()) {
            return true;
        }
        String key = KEY_PREFIX_SESSION + sessionId + ":" + toolCode;
        return checkRate(key, DEFAULT_MAX_CALLS_PER_SESSION, 1, TimeUnit.HOURS);
    }

    /**
     * 检查分钟级别的调用是否被允许。
     *
     * @param sessionId 会话 ID
     * @param toolCode  工具编码
     * @return true 表示允许调用
     */
    public boolean isAllowedByMinute(String sessionId, String toolCode) {
        String key = KEY_PREFIX_MINUTE + (sessionId != null ? sessionId : "global") + ":" + toolCode;
        return checkRate(key, DEFAULT_MAX_CALLS_PER_MINUTE, 1, TimeUnit.MINUTES);
    }

    /**
     * 综合检查工具调用是否被速率限制。
     *
     * @param sessionId  会话 ID
     * @param toolCode   工具编码
     * @param maxPerTool 工具定义的最大每分钟调用次数（可选，为 null 时使用默认值）
     * @return true 表示允许调用
     */
    public boolean isAllowed(String sessionId, String toolCode, Integer maxPerTool) {
        // 检查会话级限制
        if (!isAllowedBySession(sessionId, toolCode)) {
            log.warn("Tool call rate limit exceeded (session): session={}, tool={}", sessionId, toolCode);
            return false;
        }

        // 检查分钟级限制
        if (!isAllowedByMinute(sessionId, toolCode)) {
            log.warn("Tool call rate limit exceeded (per-minute): session={}, tool={}", sessionId, toolCode);
            return false;
        }

        // 如果工具定义了自定义限制，额外检查
        if (maxPerTool != null && maxPerTool > 0) {
            String customKey = KEY_PREFIX_MINUTE + "custom:" + toolCode;
            if (!checkRate(customKey, maxPerTool, 1, TimeUnit.MINUTES)) {
                log.warn("Tool call rate limit exceeded (tool-specific): tool={}, max={}", toolCode, maxPerTool);
                return false;
            }
        }

        return true;
    }

    /**
     * 使用 Redis INCR 实现简单的计数器限流。
     *
     * @param key     Redis key
     * @param limit   最大允许次数
     * @param timeout 过期时间
     * @param unit    时间单位
     * @return true 表示未超限
     */
    private boolean checkRate(String key, int limit, long timeout, TimeUnit unit) {
        try {
            Long count = redisTemplate.opsForValue().increment(key);
            if (count == null) {
                return true;
            }
            if (count == 1) {
                // 首次访问，设置过期时间
                redisTemplate.expire(key, timeout, unit);
            }
            return count <= limit;
        } catch (Exception e) {
            // Redis 不可用时放行，不阻塞业务
            log.warn("Redis rate limit check failed, allowing call: {}", e.getMessage());
            return true;
        }
    }
}
