package com.ecommerce.agent.ai.gateway.model;

import com.ecommerce.agent.ai.gateway.model.entity.AiModelConfig;
import com.ecommerce.agent.module.FeatureFlagService;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 根据 AiModelConfig 动态创建 ChatLanguageModel 实例。
 * 目前支持 openai 协议的 provider（openai, azure, aliyun-dashscope 等）。
 * 已创建的模型实例会被缓存，避免重复构建。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatModelFactory {

    private final FeatureFlagService featureFlagService;
    private Map<String, ChatLanguageModel> cache = new ConcurrentHashMap<>();

    /**
     * 根据模型配置创建（或从缓存获取）ChatLanguageModel。
     *
     * @param config 模型配置
     * @return ChatLanguageModel 实例，配置不合法时返回 null
     */
    public ChatLanguageModel createModel(AiModelConfig config) {
        if (config == null) {
            return null;
        }

        String cacheKey = buildCacheKey(config);
        return cache.computeIfAbsent(cacheKey, k -> doCreate(config));
    }

    /**
     * 从缓存中移除指定模型实例（配置变更时调用）。
     */
    public void evict(AiModelConfig config) {
        if (config != null) {
            cache.remove(buildCacheKey(config));
        }
    }

    /**
     * 清空全部缓存。
     */
    public void evictAll() {
        cache.clear();
    }

    private ChatLanguageModel doCreate(AiModelConfig config) {
        String provider = config.getProvider();
        if (provider == null) {
            log.warn("Model provider is null for modelCode={}", config.getModelCode());
            return null;
        }

        // Feature flag check for MiMo Token Plan
        if ("xiaomi_mimo".equals(provider.toLowerCase()) && !featureFlagService.isEnabled("xiaomi_mimo_token_plan_enabled")) {
            log.info("xiaomi_mimo provider disabled by feature flag");
            return null;
        }

        try {
            return switch (provider.toLowerCase()) {
                case "openai", "azure", "aliyun", "dashscope", "deepseek", "zhipu", "moonshot", "xiaomi_mimo" ->
                        buildOpenAiCompatible(config);
                default -> {
                    log.warn("Unsupported model provider: {}", provider);
                    yield null;
                }
            };
        } catch (Exception e) {
            log.error("Failed to create ChatLanguageModel for modelCode={}, error: {}",
                    config.getModelCode(), e.getMessage(), e);
            return null;
        }
    }

    /**
     * 构建 OpenAI 兼容的 ChatLanguageModel。
     * 大多数国产模型（通义千问、智谱、月之暗面等）都兼容 OpenAI API。
     */
    private ChatLanguageModel buildOpenAiCompatible(AiModelConfig config) {
        OpenAiChatModel.OpenAiChatModelBuilder builder = OpenAiChatModel.builder()
                .modelName(config.getModelId());

        // API Key：优先使用配置中的加密 key，否则使用全局环境变量
        if (config.getApiKeyEncrypted() != null && !config.getApiKeyEncrypted().isEmpty()) {
            builder.apiKey(config.getApiKeyEncrypted());
        }

        // 自定义 API 端点
        if (config.getApiEndpoint() != null && !config.getApiEndpoint().isEmpty()) {
            builder.baseUrl(config.getApiEndpoint());
        }

        // 温度
        if (config.getTemperature() != null) {
            builder.temperature(config.getTemperature().doubleValue());
        }

        // 最大 token
        if (config.getMaxTokens() != null) {
            builder.maxTokens(config.getMaxTokens());
        }

        // 超时
        if (config.getTimeoutSeconds() != null) {
            builder.timeout(Duration.ofSeconds(config.getTimeoutSeconds()));
        }

        // 重试
        builder.maxRetries(2);

        log.info("Created ChatLanguageModel: provider={}, modelId={}, endpoint={}",
                config.getProvider(), config.getModelId(), config.getApiEndpoint());

        return builder.build();
    }

    private String buildCacheKey(AiModelConfig config) {
        return config.getTenantId() + ":" + config.getModelCode();
    }
}
