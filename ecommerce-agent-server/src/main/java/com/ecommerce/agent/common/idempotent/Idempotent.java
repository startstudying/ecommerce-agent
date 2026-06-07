package com.ecommerce.agent.common.idempotent;

import java.lang.annotation.*;

/**
 * 幂等性注解
 * 防止重复提交，基于 Redis 的分布式锁实现
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /**
     * 幂等 key（为空时自动使用 类名.方法名）
     */
    String key() default "";

    /**
     * 过期时间（秒）
     */
    int expireSeconds() default 30;

    /**
     * 重复提交时的提示消息
     */
    String message() default "请勿重复提交";
}
