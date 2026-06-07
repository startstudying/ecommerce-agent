package com.ecommerce.agent.common.idempotent;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.tenant.context.TenantContext;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IdempotentAspectTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private MethodSignature methodSignature;

    private IdempotentAspect idempotentAspect;

    @BeforeEach
    void setUp() {
        idempotentAspect = new IdempotentAspect(redisTemplate);
        TenantContextHolder.setContext(TenantContext.of(1L, 100L, 1000L));
    }

    @AfterEach
    void cleanup() {
        TenantContextHolder.clear();
    }

    @Test
    @DisplayName("First call succeeds and sets Redis key")
    void firstCall_succeeds() throws Throwable {
        Method method = SampleService.class.getMethod("idempotentMethod");
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(method);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), eq("1"), anyLong(), any(TimeUnit.class)))
                .thenReturn(Boolean.TRUE);
        when(joinPoint.proceed()).thenReturn("result");

        Object result = idempotentAspect.around(joinPoint);

        assertThat(result).isEqualTo("result");
        verify(valueOperations).setIfAbsent(anyString(), eq("1"), eq(30L), eq(TimeUnit.SECONDS));
        verify(joinPoint).proceed();
    }

    @Test
    @DisplayName("Duplicate call is rejected with BusinessException")
    void duplicateCall_rejected() throws Throwable {
        Method method = SampleService.class.getMethod("idempotentMethod");
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(method);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), eq("1"), anyLong(), any(TimeUnit.class)))
                .thenReturn(Boolean.FALSE);

        assertThatThrownBy(() -> idempotentAspect.around(joinPoint))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("请勿重复提交");

        verify(joinPoint, never()).proceed();
    }

    @Test
    @DisplayName("Failed call deletes Redis key to allow retry")
    void failedCall_deletesKey_forRetry() throws Throwable {
        Method method = SampleService.class.getMethod("idempotentMethod");
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(method);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), eq("1"), anyLong(), any(TimeUnit.class)))
                .thenReturn(Boolean.TRUE);
        when(joinPoint.proceed()).thenThrow(new RuntimeException("processing failed"));

        assertThatThrownBy(() -> idempotentAspect.around(joinPoint))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("processing failed");

        verify(redisTemplate).delete(anyString());
    }

    @Test
    @DisplayName("Key includes tenantId and userId for isolation")
    void key_includesTenantAndUser() throws Throwable {
        Method method = SampleService.class.getMethod("idempotentMethod");
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(method);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), eq("1"), anyLong(), any(TimeUnit.class)))
                .thenReturn(Boolean.TRUE);
        when(joinPoint.proceed()).thenReturn("ok");

        idempotentAspect.around(joinPoint);

        verify(valueOperations).setIfAbsent(
                argThat(key -> key.contains("1") && key.contains("1000")),
                eq("1"), anyLong(), any(TimeUnit.class));
    }

    @Test
    @DisplayName("Custom key is used when specified")
    void customKey_isUsed() throws Throwable {
        Method method = SampleService.class.getMethod("customKeyMethod");
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(method);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), eq("1"), anyLong(), any(TimeUnit.class)))
                .thenReturn(Boolean.TRUE);
        when(joinPoint.proceed()).thenReturn("ok");

        idempotentAspect.around(joinPoint);

        verify(valueOperations).setIfAbsent(
                argThat(key -> key.contains("my-custom-key")),
                eq("1"), anyLong(), any(TimeUnit.class));
    }

    // Sample service class for method reflection
    static class SampleService {

        @Idempotent
        public String idempotentMethod() {
            return "result";
        }

        @Idempotent(key = "my-custom-key", expireSeconds = 60, message = "custom message")
        public String customKeyMethod() {
            return "result";
        }
    }
}
