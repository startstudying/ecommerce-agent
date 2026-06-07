package com.ecommerce.agent.contextpack.provider;

import com.ecommerce.agent.contextpack.ContextPack;
import com.ecommerce.agent.contextpack.ContextPackProvider;
import com.ecommerce.agent.contextpack.ContextPackRequest;
import com.ecommerce.agent.contextpack.api.PromptRenderApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;

/**
 * 系统提示词上下文包提供者
 * 优先级最高（1），从 PromptRenderService 获取或使用硬编码默认值。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SystemPromptPackProvider implements ContextPackProvider {

    private final PromptRenderApi promptRenderApi;

    private static final String DEFAULT_SYSTEM_PROMPT =
            "你是一个专业的电商智能客服助手。请根据用户的问题提供准确、友好的回答。" +
            "如果涉及订单、商品、售后等问题，请使用可用工具查询实时数据。" +
            "回答要简洁明了，避免冗长。如果无法确定答案，请如实告知用户。";

    @Override
    public String getName() {
        return "system-prompt";
    }

    @Override
    public int getDefaultPriority() {
        return 1;
    }

    @Override
    public int getDefaultTokenBudget() {
        return 2000;
    }

    @Override
    public ContextPack build(ContextPackRequest request) {
        String content = resolveSystemPrompt(request.getTenantId());

        return ContextPack.builder()
                .name(getName())
                .priority(getDefaultPriority())
                .tokenBudget(getDefaultTokenBudget())
                .content(content)
                .compressed(false)
                .metadata(Map.of("source", content.equals(DEFAULT_SYSTEM_PROMPT) ? "DEFAULT" : "PROMPT_CENTER"))
                .build();
    }

    /**
     * 解析系统提示词，优先从 Prompt Center 获取，失败则使用默认值
     */
    private String resolveSystemPrompt(Long tenantId) {
        if (tenantId == null) {
            return DEFAULT_SYSTEM_PROMPT;
        }
        try {
            String rendered = promptRenderApi.render(tenantId, "system-default", Collections.emptyMap());
            if (rendered != null && !rendered.isEmpty()) {
                return rendered;
            }
        } catch (Exception e) {
            log.debug("Prompt Center unavailable for tenant {}, using default: {}", tenantId, e.getMessage());
        }
        return DEFAULT_SYSTEM_PROMPT;
    }
}
