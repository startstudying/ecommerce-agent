package com.ecommerce.agent.common.idempotent;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * 幂等性切面
 * 通过 Redis setIfAbsent 实现分布式幂等锁
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class IdempotentAspect {

    private final StringRedisTemplate redisTemplate;

    @Around("@annotation(com.ecommerce.agent.common.idempotent.Idempotent)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Idempotent idempotent = method.getAnnotation(Idempotent.class);

        String key = buildKey(idempotent, method);

        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, "1", idempotent.expireSeconds(), TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(success)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, idempotent.message());
        }

        try {
            return joinPoint.proceed();
        } catch (Exception e) {
            // 失败时删除 key 允许重试
            redisTemplate.delete(key);
            throw e;
        }
    }

    private String buildKey(Idempotent idempotent, Method method) {
        String baseKey = idempotent.key();
        if (baseKey.isEmpty()) {
            baseKey = method.getDeclaringClass().getSimpleName() + "." + method.getName();
        }

        Long userId = TenantContextHolder.getUserId();
        Long tenantId = TenantContextHolder.getTenantId();

        return String.format("idempotent:%s:%s:%s", tenantId, userId, baseKey);
    }
}
