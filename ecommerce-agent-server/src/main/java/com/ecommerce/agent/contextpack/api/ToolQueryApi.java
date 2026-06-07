package com.ecommerce.agent.contextpack.api;

import java.util.List;

/**
 * 工具查询 API — contextpack 模块的稳定契约。
 * 由 ai.gateway.tool 模块提供实现。
 */
public interface ToolQueryApi {

    /**
     * 获取租户的活跃工具摘要列表。
     *
     * @param tenantId 租户 ID
     * @return 工具摘要列表
     */
    List<ToolSummary> listActiveToolSummaries(Long tenantId);
}
