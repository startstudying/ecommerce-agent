package com.ecommerce.agent.ai.gateway.guardrail.api;

/**
 * Guardrail log query API - cross-module contract.
 */
public interface GuardrailLogQueryApi {

    Long countBlocked(Long tenantId);
}
