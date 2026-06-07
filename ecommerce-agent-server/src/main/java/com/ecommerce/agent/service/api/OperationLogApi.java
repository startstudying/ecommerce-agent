package com.ecommerce.agent.service.api;

/**
 * Operation log API - cross-module contract for audit logging.
 */
public interface OperationLogApi {

    /**
     * Record an operation log entry.
     *
     * @param module module name
     * @param action action type
    * @param detail operation detail
     */
    void log(String module, String action, String detail);

    /**
     * Record an operation log entry with target ID.
     *
     * @param module   module name
     * @param action   action type
     * @param targetId target object ID
     * @param detail   operation detail
     */
    void log(String module, String action, Long targetId, String detail);
}
