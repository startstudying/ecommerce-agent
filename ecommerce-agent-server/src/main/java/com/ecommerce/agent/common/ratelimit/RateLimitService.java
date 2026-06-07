package com.ecommerce.agent.common.ratelimit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Redis-based sliding window rate limiter.
 * Uses INCR + EXPIRE to implement a fixed-window counter.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final StringRedisTemplate stringRedisTemplate;

    private static final String KEY_PREFIX = "rate_limit";

    /**
     * Check whether the request is allowed under the rate limit.
     *
     * @param key           the full rate limit key (e.g. "rate_limit:TENANT:42:/api/chat")
     * @param maxRequests   maximum requests allowed in the window
     * @param windowSeconds window duration in seconds
     * @return true if the request is allowed, false if the limit has been exceeded
     */
    public boolean isAllowed(String key, int maxRequests, int windowSeconds) {
        try {
            Long count = stringRedisTemplate.opsForValue().increment(key);
            if (count == null) {
                // Redis returned null — treat as first request
                stringRedisTemplate.opsForValue().set(key, "1", Duration.ofSeconds(windowSeconds));
                return true;
            }
            if (count == 1) {
                // First request in this window — set expiry
                stringRedisTemplate.expire(key, Duration.ofSeconds(windowSeconds));
            }
            if (count > maxRequests) {
                log.warn("Rate limit exceeded for key={}, count={}, max={}", key, count, maxRequests);
                return false;
            }
            return true;
        } catch (Exception e) {
            // If Redis is unavailable, fail open — allow the request
            log.error("Redis error during rate limit check, allowing request. key={}", key, e);
            return true;
        }
    }

    /**
     * Build a rate limit key from its components.
     *
     * @param keyType  the dimension (IP, TENANT, USER)
     * @param keyValue the identifier value
     * @param endpoint the endpoint or custom key
     * @return the full Redis key
     */
    public static String buildKey(RateLimit.KeyType keyType, String keyValue, String endpoint) {
        return String.join(":", KEY_PREFIX, keyType.name(), keyValue, endpoint);
    }
}
