package com.ecommerce.agent.contextpack.api;

import java.util.Map;

/**
 * 提示词渲染 API — contextpack 模块的稳定契约。
 * 由 ai.gateway.prompt 模块提供实现。
 */
public interface PromptRenderApi {

    /**
     * 渲染提示词模板。
     *
     * @param tenantId     租户 ID
     * @param templateCode 模板编码
     * @param variables    变量值 Map
     * @return 渲染后的提示词，模板不存在时返回 null
     */
    String render(Long tenantId, String templateCode, Map<String, String> variables);
}
