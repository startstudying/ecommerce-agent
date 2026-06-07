package com.ecommerce.agent.ai.gateway.model;

import com.ecommerce.agent.ai.gateway.AiRequestContext;
import com.ecommerce.agent.ai.gateway.model.entity.AiModelCallLog;
import com.ecommerce.agent.ai.gateway.model.entity.AiModelConfig;
import com.ecommerce.agent.ai.gateway.model.service.ModelConfigService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 模型网关
 * 统一模型调用入口：路由模型 -> 调用模型 -> 记录日志 -> 返回结果
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ModelGateway {

    private final ModelRouter modelRouter;
    private final ModelConfigService configService;
    private final ChatModelFactory chatModelFactory;

    /**
     * Spring 自动配置的默认 ChatLanguageModel（作为 fallback）。
     * 当数据库中没有可用的模型配置时，使用此 bean。
     */
    @Qualifier("chatLanguageModel")
    private final ChatLanguageModel defaultModel;

    /**
     * 统一模型调用入口。
     *
     * @param ctx    AI 请求上下文
     * @param prompt 用户提示词
     * @return 模型调用结果
     */
    public ModelCallResult call(AiRequestContext ctx, String prompt) {
        return call(ctx, null, prompt);
    }

    /**
     * 统一模型调用入口（带 system prompt）。
     *
     * @param ctx          AI 请求上下文
     * @param systemPrompt 系统提示词（可选）
     * @param prompt       用户提示词
     * @return 模型调用结果
     */
    public ModelCallResult call(AiRequestContext ctx, String systemPrompt, String prompt) {
        long startTime = System.currentTimeMillis();

        // 1. 路由模型
        AiModelConfig modelConfig = modelRouter.route(ctx);

        // 2. 构建消息列表
        List<ChatMessage> messages = buildMessages(systemPrompt, prompt);

        // 3. 调用模型（优先使用路由到的配置模型，降级到默认 bean）
        try {
            String reply;
            String modelCode;

            if (modelConfig != null) {
                ChatLanguageModel model = chatModelFactory.createModel(modelConfig);
                if (model != null) {
                    Response<AiMessage> response = model.generate(messages);
                    reply = response.content().text();
                    modelCode = modelConfig.getModelCode();
                } else {
                    // 工厂创建失败，降级到默认模型
                    log.warn("[{}] Factory failed for modelCode={}, falling back to default",
                            ctx.getTraceId(), modelConfig.getModelCode());
                    Response<AiMessage> response = defaultModel.generate(messages);
                    reply = response.content().text();
                    modelCode = "default";
                }
            } else {
                // 无可用模型配置，使用默认 bean
                log.info("[{}] No model config found, using default model", ctx.getTraceId());
                Response<AiMessage> response = defaultModel.generate(messages);
                reply = response.content().text();
                modelCode = "default";
            }

            long latencyMs = System.currentTimeMillis() - startTime;

            // 4. 记录调用日志
            saveCallLog(ctx, modelCode, modelConfig, latencyMs, 1, null);

            return ModelCallResult.success(modelCode, reply, latencyMs);

        } catch (Exception e) {
            long latencyMs = System.currentTimeMillis() - startTime;
            log.error("[{}] Model call failed: {}", ctx.getTraceId(), e.getMessage(), e);

            // 记录失败日志
            String modelCode = modelConfig != null ? modelConfig.getModelCode() : "default";
            saveCallLog(ctx, modelCode, modelConfig, latencyMs, 0, e.getMessage());

            return ModelCallResult.error("MODEL_ERROR", e.getMessage());
        }
    }

    /**
     * 带降级的模型调用：主模型失败时自动尝试默认模型。
     */
    public ModelCallResult callWithFallback(AiRequestContext ctx, String systemPrompt, String prompt) {
        ModelCallResult result = call(ctx, systemPrompt, prompt);

        // 如果调用成功或已经降级到 default，直接返回
        if (result.isSuccess() || "default".equals(result.getModelCode())) {
            return result;
        }

        // 主模型失败，尝试默认模型
        log.warn("[{}] Primary model {} failed, trying default model",
                ctx.getTraceId(), result.getModelCode());

        try {
            List<ChatMessage> messages = buildMessages(systemPrompt, prompt);
            Response<AiMessage> response = defaultModel.generate(messages);
            String reply = response.content().text();
            long latencyMs = result.getLatencyMs() != null ? result.getLatencyMs() : 0;

            return ModelCallResult.success("default", reply, latencyMs);

        } catch (Exception e) {
            log.error("[{}] Fallback model also failed: {}", ctx.getTraceId(), e.getMessage());
            return ModelCallResult.error("ALL_MODELS_FAILED", "所有模型调用均失败");
        }
    }

    private List<ChatMessage> buildMessages(String systemPrompt, String userPrompt) {
        List<ChatMessage> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isEmpty()) {
            messages.add(new SystemMessage(systemPrompt));
        }
        messages.add(new UserMessage(userPrompt));
        return messages;
    }

    private void saveCallLog(AiRequestContext ctx, String modelCode, AiModelConfig config,
                             long latencyMs, int success, String errorMessage) {
        try {
            AiModelCallLog callLog = new AiModelCallLog();
            callLog.setTenantId(ctx.getTenantId());
            callLog.setShopId(ctx.getShopId());
            callLog.setTraceId(ctx.getTraceId());
            callLog.setModelCode(modelCode);
            callLog.setModelId(config != null ? config.getModelId() : "default");
            callLog.setProviderCode(config != null ? config.getProviderCode() : null);
            callLog.setBaseUrlType(config != null ? resolveBaseUrlType(config) : null);
            callLog.setScene(ctx.getScene());
            callLog.setLatencyMs(latencyMs);
            callLog.setSuccess(success);
            callLog.setErrorMessage(errorMessage);
            callLog.setCreatedAt(LocalDateTime.now());
            configService.logCall(callLog);
        } catch (Exception e) {
            log.warn("[{}] Failed to save model call log: {}", ctx.getTraceId(), e.getMessage());
        }
    }

    private String resolveBaseUrlType(AiModelConfig config) {
        if (config.getProviderCode() != null && config.getProviderCode().contains("token_plan")) {
            return "TOKEN_PLAN";
        }
        return "PAY_AS_YOU_GO";
    }
}
