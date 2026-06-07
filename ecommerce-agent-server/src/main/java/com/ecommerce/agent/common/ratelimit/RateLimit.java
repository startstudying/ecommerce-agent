package com.ecommerce.agent.common.ratelimit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Rate limiting annotation.
 * Apply to controller or service methods to enforce request rate limits.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    /**
     * Custom key prefix. If empty, the method signature is used.
     */
    String key() default "";

    /**
     * Maximum number of requests allowed within the time window.
     */
    int maxRequests() default 10;

    /**
     * Time window in seconds.
     */
    int windowSeconds() default 60;

    /**
     * The dimension used to build the rate limit key.
     */
    KeyType keyType() default KeyType.TENANT;

    enum KeyType {
        IP,
        TENANT,
        USER
    }
}
