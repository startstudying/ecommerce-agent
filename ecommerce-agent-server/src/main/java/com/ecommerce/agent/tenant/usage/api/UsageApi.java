package com.ecommerce.agent.tenant.usage.api;

/**
 * Usage tracking API - cross-module contract for usage recording.
 * Placed in tenant.usage.api because usage tracking is a tenant-level concern.
 */
public interface UsageApi {

    void recordAgentChat(Long tenantId, Long shopId, Long userId, String sessionId, int tokenCount);

    void recordTokenUsage(Long tenantId, Long shopId, String sessionId, Long userId,
                          String model, int promptTokens, int completionTokens);

    void recordToolCall(Long tenantId, Long shopId, String sessionId, String toolName);

    void recordOrderDraft(Long tenantId, Long shopId, Long userId);

    int getCurrentMonthAgentChats(Long tenantId);

    long getCurrentMonthTokens(Long tenantId);

    int getUsedStorageGb(Long tenantId, Long shopId);
}
