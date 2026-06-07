package com.ecommerce.agent.ai.gateway.trace.api;

import com.ecommerce.agent.entity.AgentToolLog;

/**
 * Tool call log query API - cross-module contract.
 */
public interface ToolCallLogQueryApi {

    AgentToolLog findFirstToolBySessionId(Long sessionId);

    Long countByTenantId(Long tenantId, Long shopId);

    Long countFailedByTenantId(Long tenantId, Long shopId);
}
