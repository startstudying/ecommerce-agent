package com.ecommerce.agent.policy.api;

/**
 * 工具查找 API — policy 模块的稳定契约。
 * 由 ai.gateway.tool 模块提供实现。
 */
public interface ToolLookupApi {

    /**
     * 根据工具编码查找工具定义摘要。
     *
     * @param tenantId 租户 ID
     * @param toolCode 工具编码
     * @return 工具查找结果，不存在时返回 null
     */
    ToolLookupResult lookupTool(Long tenantId, String toolCode);
}
