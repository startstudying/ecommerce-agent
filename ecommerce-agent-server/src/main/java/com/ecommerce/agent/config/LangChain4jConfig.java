package com.ecommerce.agent.config;

import com.ecommerce.agent.agent.SalesAgent;
import com.ecommerce.agent.agent.tools.*;
import com.ecommerce.agent.rag.tool.RagKnowledgeTool;
import com.ecommerce.agent.skill.tool.SkillTool;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * LangChain4j配置类
 * 配置AI服务并注册Agent Tools
 */
@Slf4j
@Configuration
public class LangChain4jConfig {

    @Value("${langchain4j.open-ai.chat-model.api-key:${langchain4j.open-ai.api-key:}}")
    private String apiKey;

    /**
     * 配置SalesAgent并注册所有工具（需要有API Key）
     */
    @Bean
    public SalesAgent salesAgent(
            ChatLanguageModel chatLanguageModel,
            ProductTool productTool,
            OrderTool orderTool,
            PaymentTool paymentTool,
            LogisticsTool logisticsTool,
            AfterSaleTool afterSaleTool,
            UserTool userTool,
            CartTool cartTool,
            RagKnowledgeTool ragKnowledgeTool,
            SkillTool skillTool) {

        if (apiKey == null || apiKey.isBlank()) {
            log.warn("API key not configured, using mock SalesAgent");
            return new MockSalesAgent();
        }

        log.info("Initializing SalesAgent with AI model and tools (including RAG and Skills), apiKey={}", apiKey.substring(0, Math.min(10, apiKey.length())) + "...");
        return AiServices.builder(SalesAgent.class)
                .chatLanguageModel(chatLanguageModel)
                .tools(productTool, orderTool, paymentTool, logisticsTool,
                       afterSaleTool, userTool, cartTool, ragKnowledgeTool, skillTool)
                .build();
    }
}