package com.ecommerce.agent.common.ratelimit;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * AOP aspect that enforces rate limits on methods annotated with {@link RateLimit}.
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private final RateLimitService rateLimitService;

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        String keyValue = resolveKeyValue(rateLimit.keyType());
        if (keyValue == null || keyValue.isEmpty()) {
            // Cannot resolve key — allow the request but log a warning
            log.warn("Rate limit key could not be resolved for keyType={}, skipping", rateLimit.keyType());
            return joinPoint.proceed();
        }

        String endpoint = resolveEndpoint(joinPoint, rateLimit);
        String key = RateLimitService.buildKey(rateLimit.keyType(), keyValue, endpoint);

        if (!rateLimitService.isAllowed(key, rateLimit.maxRequests(), rateLimit.windowSeconds())) {
            throw new BusinessException(ErrorCode.RATE_LIMIT_EXCEEDED, ErrorCode.RATE_LIMIT_EXCEEDED.getMessage());
        }

        return joinPoint.proceed();
    }

    /**
     * Resolve the rate limit identifier value based on the key type.
     */
    private String resolveKeyValue(RateLimit.KeyType keyType) {
        return switch (keyType) {
            case IP -> getClientIp();
            case TENANT -> {
                Long tenantId = TenantContextHolder.getTenantId();
                yield tenantId != null ? String.valueOf(tenantId) : null;
            }
            case USER -> {
                Long userId = TenantContextHolder.getUserId();
                yield userId != null ? String.valueOf(userId) : null;
            }
        };
    }

    /**
     * Resolve the endpoint portion of the rate limit key.
     * Uses the custom key from the annotation if provided, otherwise falls back to the method signature.
     */
    private String resolveEndpoint(ProceedingJoinPoint joinPoint, RateLimit rateLimit) {
        if (rateLimit.key() != null && !rateLimit.key().isEmpty()) {
            return rateLimit.key();
        }
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        return method.getDeclaringClass().getSimpleName() + "." + method.getName();
    }

    /**
     * Extract the client IP address from the request.
     * Prefers X-Forwarded-For header (for requests behind a reverse proxy),
     * then falls back to the remote address.
     */
    private String getClientIp() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        HttpServletRequest request = attrs.getRequest();
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty()) {
            // X-Forwarded-For may contain a chain of IPs; take the first (original client)
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isEmpty()) {
            return ip.trim();
        }
        return request.getRemoteAddr();
    }
}
