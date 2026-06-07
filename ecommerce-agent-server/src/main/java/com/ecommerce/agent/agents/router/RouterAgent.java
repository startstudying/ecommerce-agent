package com.ecommerce.agent.agents.router;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ecommerce.agent.entity.RiskEvent;
import com.ecommerce.agent.enums.IntentType;
import com.ecommerce.agent.service.RiskControlService;
import com.ecommerce.agent.common.dto.agent.RouterResult;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 路由代理 - 负责用户意图识别并输出结构化路由结果
 * 优先使用 LLM 进行意图识别，LLM 不可用时降级为关键词匹配
 */
@Slf4j
@Component
public class RouterAgent {

    // ==================== LLM System Prompt ====================

    private static final String SYSTEM_PROMPT = """
            你是一个电商智能客服系统的意图分类器。你的任务是分析用户输入，判断其意图类别，并输出结构化的 JSON 结果。

            ## 意图类型（必须从以下枚举中选择一个）

            - PRODUCT_SEARCH：用户想搜索、查找、推荐商品（如"有什么手机推荐"、"找一款笔记本"）
            - PRODUCT_COMPARE：用户想对比、比较商品（如"A和B哪个好"、"对比这两款手机"）
            - ORDER_CREATE：用户想下单、购买、创建订单（如"我要买这个"、"帮我下单"、"加入购物车"）
            - ORDER_QUERY：用户想查询订单状态、订单详情（如"我的订单呢"、"查一下订单"、"订单到哪了"）
            - LOGISTICS_QUERY：用户想查询物流、快递信息（如"快递到哪了"、"什么时候发货"、"物流信息"）
            - AFTER_SALE：用户有售后问题，如退款、退货、换货、投诉（如"我要退款"、"商品有问题"、"退货流程"）
            - KNOWLEDGE_QA：用户询问政策、规则、FAQ、使用方法（如"退换货政策是什么"、"怎么使用优惠券"）
            - MARKETING_COPY：用户需要营销文案、标题、海报内容（如"帮我写个商品标题"、"写个营销文案"）
            - RISK_CHECK：用户提到风险、异常、安全、风控相关（如"这个订单有风险吗"、"异常操作"）
            - HUMAN_SERVICE：用户明确要求转人工、找人工客服（如"转人工"、"找客服"、"我要人工服务"）
            - UNKNOWN：无法判断意图，或输入与电商无关

            ## 输出格式

            你必须严格输出以下 JSON 格式，不要输出任何其他内容：

            ```json
            {
              "intent": "意图类型枚举值",
              "confidence": 0.95,
              "reason": "简短说明判断理由"
            }
            ```

            ## 注意事项

            1. intent 必须是上述枚举值之一，不要编造新的值
            2. confidence 范围 0.0-1.0，表示你对判断的置信度
            3. reason 用中文简要说明判断依据
            4. 如果用户意图模糊或包含多个意图，选择最主要的一个
            5. 只输出 JSON，不要输出其他文字
            """;

    // ==================== 意图到 Agent 映射 ====================

    private static final Map<IntentType, String> INTENT_TO_AGENT = Map.ofEntries(
            Map.entry(IntentType.PRODUCT_SEARCH, "SalesAgent"),
            Map.entry(IntentType.PRODUCT_COMPARE, "SalesAgent"),
            Map.entry(IntentType.ORDER_CREATE, "OrderAgent"),
            Map.entry(IntentType.ORDER_QUERY, "OrderAgent"),
            Map.entry(IntentType.LOGISTICS_QUERY, "OrderAgent"),
            Map.entry(IntentType.AFTER_SALE, "AfterSaleAgent"),
            Map.entry(IntentType.KNOWLEDGE_QA, "KnowledgeAgent"),
            Map.entry(IntentType.MARKETING_COPY, "MarketingAgent"),
            Map.entry(IntentType.RISK_CHECK, "RiskAgent"),
            Map.entry(IntentType.HUMAN_SERVICE, "CustomerServiceAgent"),
            Map.entry(IntentType.UNKNOWN, "CustomerServiceAgent")
    );

    // ==================== 意图到默认风险等级映射 ====================

    private static final Map<IntentType, String> INTENT_TO_RISK = Map.ofEntries(
            Map.entry(IntentType.ORDER_CREATE, "HIGH"),
            Map.entry(IntentType.AFTER_SALE, "HIGH"),
            Map.entry(IntentType.RISK_CHECK, "HIGH"),
            Map.entry(IntentType.ORDER_QUERY, "MEDIUM"),
            Map.entry(IntentType.LOGISTICS_QUERY, "MEDIUM")
    );

    // ==================== 关键词降级匹配 ====================

    private static final Map<IntentType, List<String>> INTENT_KEYWORDS = Map.ofEntries(
            Map.entry(IntentType.PRODUCT_SEARCH, List.of("商品", "产品", "搜索", "推荐", "有什么", "找", "搜", "推荐一下")),
            Map.entry(IntentType.PRODUCT_COMPARE, List.of("对比", "比较", "哪个好", "区别", "差异", "优劣")),
            Map.entry(IntentType.ORDER_CREATE, List.of("下单", "购买", "买", "订单草稿", "加入购物车", "我要买")),
            Map.entry(IntentType.ORDER_QUERY, List.of("订单", "我的订单", "查订单", "订单状态", "订单详情")),
            Map.entry(IntentType.LOGISTICS_QUERY, List.of("物流", "快递", "发货", "到哪了", "什么时候到", "配送")),
            Map.entry(IntentType.AFTER_SALE, List.of("退款", "退货", "售后", "换货", "投诉", "质量问题")),
            Map.entry(IntentType.KNOWLEDGE_QA, List.of("政策", "规则", "FAQ", "怎么", "如何", "请问", "是什么")),
            Map.entry(IntentType.MARKETING_COPY, List.of("文案", "标题", "详情", "海报", "营销", "写一个")),
            Map.entry(IntentType.RISK_CHECK, List.of("风险", "异常", "安全", "风控", "可疑")),
            Map.entry(IntentType.HUMAN_SERVICE, List.of("人工", "客服", "找人工", "转人工", "真人"))
    );

    // ==================== 注入依赖 ====================

    private final ChatLanguageModel chatLanguageModel;
    private final RiskControlService riskControlService;

    public RouterAgent(@Autowired(required = false) ChatLanguageModel chatLanguageModel,
                       RiskControlService riskControlService) {
        this.chatLanguageModel = chatLanguageModel;
        this.riskControlService = riskControlService;
    }

    // ==================== 公开方法 ====================

    /**
     * 路由用户输入，返回结构化的路由结果
     *
     * @param userInput 用户输入文本
     * @return RouterResult 包含意图、目标 Agent、风险等级等信息
     */
    public RouterResult route(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            log.warn("Empty user input, routing to CustomerServiceAgent");
            return buildResult(IntentType.UNKNOWN, "LOW", false,
                    "用户输入为空", 0.0, userInput);
        }

        String normalized = userInput.trim();

        // Prompt Injection 检查
        if (riskControlService.checkPromptInjection(normalized)) {
            log.warn("Prompt injection detected in router input");
            recordRiskEvent("PROMPT_INJECTION", "HIGH",
                    "RouterAgent 检测到 Prompt Injection: " + truncate(normalized, 200));
            return buildResult(IntentType.UNKNOWN, "HIGH", true,
                    "检测到潜在的 Prompt Injection，转人工处理", 1.0, normalized);
        }

        // LLM 意图识别（优先）或关键词降级
        IntentRecognitionResult recognition = recognizeIntent(normalized);

        IntentType intent = recognition.intent;
        String riskLevel = INTENT_TO_RISK.getOrDefault(intent, "LOW");
        boolean needHuman = intent == IntentType.HUMAN_SERVICE;
        String targetAgent = INTENT_TO_AGENT.getOrDefault(intent, "CustomerServiceAgent");

        // 高风险意图记录风险事件
        if ("HIGH".equals(riskLevel)) {
            recordRiskEvent("HIGH_RISK_INTENT", riskLevel,
                    String.format("意图=%s, 输入=%s", intent.name(), truncate(normalized, 200)));
        }

        log.info("Routed input: intent={}, agent={}, risk={}, needHuman={}, confidence={}, reason={}",
                intent, targetAgent, riskLevel, needHuman, recognition.confidence, recognition.reason);

        return buildResult(intent, riskLevel, needHuman, recognition.reason,
                recognition.confidence, normalized);
    }

    // ==================== LLM 意图识别 ====================

    /**
     * 使用 LLM 进行意图识别，失败时降级为关键词匹配
     */
    private IntentRecognitionResult recognizeIntent(String userInput) {
        // 尝试 LLM 识别
        if (chatLanguageModel != null) {
            try {
                return recognizeWithLlm(userInput);
            } catch (Exception e) {
                log.warn("LLM intent recognition failed, falling back to keyword matching: {}", e.getMessage());
            }
        } else {
            log.debug("ChatLanguageModel not available, using keyword matching");
        }

        // 降级为关键词匹配
        return recognizeWithKeywords(userInput);
    }

    /**
     * 调用 LLM 进行意图识别
     */
    private IntentRecognitionResult recognizeWithLlm(String userInput) {
        long start = System.currentTimeMillis();

        Response<AiMessage> response = chatLanguageModel.generate(
                SystemMessage.from(SYSTEM_PROMPT),
                UserMessage.from("请分析以下用户输入的意图：\n\n\"" + userInput + "\"")
        );

        long elapsed = System.currentTimeMillis() - start;
        String llmOutput = response.content().text();
        log.info("LLM intent recognition completed in {}ms, output: {}", elapsed, llmOutput);

        return parseLlmOutput(llmOutput);
    }

    /**
     * 解析 LLM 输出的 JSON 为 IntentRecognitionResult
     * 解析失败时降级为 UNKNOWN
     */
    private IntentRecognitionResult parseLlmOutput(String llmOutput) {
        try {
            // 提取 JSON（处理 LLM 可能包裹在 ```json ... ``` 中的情况）
            String jsonStr = extractJson(llmOutput);
            JSONObject json = JSON.parseObject(jsonStr);

            String intentStr = json.getString("intent");
            Double confidence = json.getDouble("confidence");
            String reason = json.getString("reason");

            IntentType intent = IntentType.fromString(intentStr);

            if (confidence == null) {
                confidence = 0.8;
            }
            if (reason == null || reason.isBlank()) {
                reason = "LLM 意图识别: " + intent.name();
            }

            return new IntentRecognitionResult(intent, confidence, reason);

        } catch (Exception e) {
            log.warn("Failed to parse LLM output as RouterResult, defaulting to UNKNOWN: {}", e.getMessage());
            return new IntentRecognitionResult(IntentType.UNKNOWN, 0.0,
                    "LLM 输出解析失败，降级为未知意图");
        }
    }

    /**
     * 从 LLM 输出中提取 JSON 字符串
     * 处理 ```json ... ``` 包裹的情况
     */
    private String extractJson(String text) {
        if (text == null) {
            return "{}";
        }
        String trimmed = text.trim();

        // 处理 ```json ... ``` 格式
        if (trimmed.startsWith("```")) {
            int start = trimmed.indexOf('{');
            int end = trimmed.lastIndexOf('}');
            if (start >= 0 && end > start) {
                return trimmed.substring(start, end + 1);
            }
        }

        // 处理纯 JSON
        if (trimmed.startsWith("{")) {
            return trimmed;
        }

        // 尝试找到第一个 { 和最后一个 }
        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return trimmed.substring(start, end + 1);
        }

        return trimmed;
    }

    // ==================== 关键词降级匹配 ====================

    /**
     * 使用关键词进行意图匹配（降级方案）
     */
    private IntentRecognitionResult recognizeWithKeywords(String userInput) {
        for (Map.Entry<IntentType, List<String>> entry : INTENT_KEYWORDS.entrySet()) {
            for (String keyword : entry.getValue()) {
                if (userInput.contains(keyword)) {
                    return new IntentRecognitionResult(entry.getKey(), 0.6,
                            "关键词匹配: \"" + keyword + "\"");
                }
            }
        }
        return new IntentRecognitionResult(IntentType.UNKNOWN, 0.0,
                "未匹配到已知意图关键词");
    }

    // ==================== 辅助方法 ====================

    private RouterResult buildResult(IntentType intent, String riskLevel, boolean needHuman,
                                     String reason, double confidence, String originalInput) {
        RouterResult result = new RouterResult();
        result.setIntent(intent.name());
        result.setTargetAgent(INTENT_TO_AGENT.getOrDefault(intent, "CustomerServiceAgent"));
        result.setRiskLevel(riskLevel);
        result.setNeedHuman(needHuman);
        result.setReason(reason);
        result.setConfidence(confidence);
        result.setOriginalInput(originalInput);
        result.setRequestId(UUID.randomUUID().toString());
        return result;
    }

    private void recordRiskEvent(String eventType, String riskLevel, String description) {
        try {
            RiskEvent event = RiskEvent.builder()
                    .eventType(eventType)
                    .riskLevel(riskLevel)
                    .description(description)
                    .triggerRule("RouterAgent")
                    .handled(false)
                    .createdAt(LocalDateTime.now())
                    .build();
            riskControlService.recordRiskEvent(event);
        } catch (Exception e) {
            log.error("Failed to record risk event: {}", e.getMessage());
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "...";
    }

    // ==================== 内部数据类 ====================

    /**
     * 意图识别结果（内部使用）
     */
    private static class IntentRecognitionResult {
        final IntentType intent;
        final double confidence;
        final String reason;

        IntentRecognitionResult(IntentType intent, double confidence, String reason) {
            this.intent = intent;
            this.confidence = confidence;
            this.reason = reason;
        }
    }
}
