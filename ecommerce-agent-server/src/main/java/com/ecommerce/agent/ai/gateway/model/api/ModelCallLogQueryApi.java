package com.ecommerce.agent.ai.gateway.model.api;

import com.ecommerce.agent.ai.gateway.metrics.entity.AiCostDailySummary;

import java.time.LocalDate;
import java.util.List;

/**
 * Model call log query API - cross-module contract.
 */
public interface ModelCallLogQueryApi {

    Long countFailed(Long tenantId, Long shopId);

    Long countTotal(Long tenantId, Long shopId);

    List<AiCostDailySummary> aggregateByDate(LocalDate date);
}
