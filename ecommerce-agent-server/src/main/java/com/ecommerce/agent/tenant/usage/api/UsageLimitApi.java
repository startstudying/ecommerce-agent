package com.ecommerce.agent.tenant.usage.api;

/**
 * Usage limit API - cross-module contract for quota checking.
 */
public interface UsageLimitApi {

    boolean canUseAgentChat(Long tenantId);

    boolean canCreateOrderDraft(Long tenantId);

    boolean canAddProduct(Long tenantId, Long shopId);

    boolean canAddStaff(Long tenantId);

    boolean canCreateShop(Long tenantId);

    int getRemainingAgentChats(Long tenantId);

    int getRemainingProducts(Long tenantId, Long shopId);

    void checkAgentChatLimit(Long tenantId);

    void checkProductLimit(Long tenantId, Long shopId);

    void checkTrialLimit(Long tenantId, String resourceType);
}
