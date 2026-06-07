package com.ecommerce.agent.tenant.usage.api;

import java.time.LocalDateTime;

/**
 * Trial status query API - cross-module contract for trial status checks.
 * Placed in tenant.usage.api because trial status is a tenant-level concern
 * that billing needs to query without depending on TenantService directly.
 */
public interface TrialStatusApi {

    /**
     * Get the trial status of a tenant.
     * @return trial status string (NOT_STARTED, ACTIVE, EXPIRED, CONVERTED) or null if tenant not found
     */
    String getTrialStatus(Long tenantId);

    /**
     * Get the trial end date of a tenant.
     * @return trial end datetime, or null if not applicable
     */
    LocalDateTime getTrialEndAt(Long tenantId);
}
