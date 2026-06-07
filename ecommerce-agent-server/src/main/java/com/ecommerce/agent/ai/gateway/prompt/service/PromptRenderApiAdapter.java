package com.ecommerce.agent.ai.gateway.prompt.service;

import com.ecommerce.agent.contextpack.api.PromptRenderApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * PromptRenderApi 适配器 — 委托给 PromptRenderService，异常时返回 null。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PromptRenderApiAdapter implements PromptRenderApi {

    private final PromptRenderService promptRenderService;

    @Override
    public String render(Long tenantId, String templateCode, Map<String, String> variables) {
        try {
            return promptRenderService.render(tenantId, templateCode, variables);
        } catch (Exception e) {
            log.debug("Prompt render failed for tenant={}, template={}: {}", tenantId, templateCode, e.getMessage());
            return null;
        }
    }
}
