package com.ecommerce.agent.agents.knowledge;

import com.ecommerce.agent.agents.BaseAgent;
import com.ecommerce.agent.rag.tool.RagKnowledgeTool;
import com.ecommerce.agent.common.dto.agent.AgentResult;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * KnowledgeAgent - 知识库Agent
 * 职责：店铺政策问答、FAQ、文档知识库问答
 * 可调用：RagKnowledgeTool
 * 规则：知识库无结果时不能编造
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KnowledgeAgent extends BaseAgent {

    private final RagKnowledgeTool ragKnowledgeTool;

    @Override
    public String getAgentName() {
        return "KnowledgeAgent";
    }

    @Override
    public String getAgentDescription() {
        return "知识库Agent，负责FAQ、政策问答";
    }

    @Override
    public List<String> getAvailableTools() {
        return Collections.singletonList("RagKnowledgeTool");
    }

    @Override
    public List<String> getAvailableSkills() {
        return Collections.emptyList();
    }

    @Override
    public AgentResult execute(String userInput, Map<String, Object> context) {
        log.info("KnowledgeAgent executing request: {}", userInput);

        AgentResult result = new AgentResult();
        result.setAgentName(getAgentName());
        result.setRequestId(generateRequestId());
        List<String> toolCalls = new ArrayList<>();

        try {
            String query = buildSearchQuery(userInput);

            toolCalls.add("RagKnowledgeTool.searchShopKnowledge");
            String knowledge = ragKnowledgeTool.searchShopKnowledge(query);

            String reply;
            if (knowledge.isEmpty() || knowledge.contains("没有找到") || knowledge.contains("不可用")
                    || knowledge.contains("检索失败")) {
                // Rule: do not fabricate answers when knowledge base has no results
                reply = "抱歉，我在知识库中没有找到与您问题相关的信息。\n\n"
                        + "建议您：\n"
                        + "1. 换个关键词再试一次\n"
                        + "2. 联系人工客服获取帮助\n"
                        + "3. 查看店铺公告了解最新政策";
            } else {
                reply = knowledge;
            }

            result.setSuccess(true);
            result.setMessage(reply);
            result.setReply(reply);
            result.setToolCallNames(toolCalls);

        } catch (Exception e) {
            log.error("KnowledgeAgent execution failed: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setMessage("抱歉，查询知识库时出现错误，请稍后再试。");
            result.setErrorMessage(e.getMessage());
        }

        return result;
    }

    private String buildSearchQuery(String userInput) {
        // Clean up common question prefixes to get a better search query
        String cleaned = userInput
                .replaceAll("(请问|我想问|帮我查|帮我看看|你知道|怎么|如何|什么|为啥|为什么)", "")
                .trim();
        return cleaned.isEmpty() ? userInput : cleaned;
    }
}
