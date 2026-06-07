package com.ecommerce.agent.ai.gateway.trace.api;

import com.ecommerce.agent.entity.AiRequestTrace;
import com.ecommerce.agent.entity.AiTraceStep;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * AI trace query API - cross-module contract for trace read operations.
 */
public interface AiTraceQueryApi {

    AiRequestTrace findLatestTrace(Long tenantId, Long userId, LocalDateTime after);

    AiRequestTrace findTraceByTraceId(String traceId);

    List<AiTraceStep> listStepsByTraceId(String traceId);

    List<AiTraceStep> listStepsByType(String traceId, String stepType);

    Long countTracesByTenantIds(List<Long> tenantIds);

    int sumTokensByTenantId(Long tenantId);

    long getAvgLatency(Long tenantId, Long shopId);

    String findTopFailureScene(List<Long> tenantIds);

    Set<Long> getActiveMerchantIds(List<Long> tenantIds, LocalDateTime since);

    LocalDateTime getLastActiveTime(Long tenantId);

    Long countByTenantId(Long tenantId);

    List<AiRequestTrace> listTracesByTenantId(Long tenantId);
}
