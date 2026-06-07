package com.ecommerce.agent.ai.gateway.feedback.api;

import java.util.List;

/**
 * Feedback query API - cross-module contract for feedback read operations.
 */
public interface FeedbackQueryApi {

    double getSatisfactionRate(List<Long> tenantIds);

    double getSatisfactionRate(Long tenantId, Long shopId);

    Long countByTenantId(Long tenantId);

    Long countSatisfied(Long tenantId);
}
