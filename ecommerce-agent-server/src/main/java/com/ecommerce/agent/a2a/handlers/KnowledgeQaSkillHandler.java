package com.ecommerce.agent.a2a.handlers;

import com.alibaba.fastjson2.JSON;
import com.ecommerce.agent.workflow.dto.WorkflowResult;
import com.ecommerce.agent.workflow.engine.WorkflowEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 知识库问答 A2A Skill Handler。
 * 基于店铺知识库回答问题并返回来源。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KnowledgeQaSkillHandler implements A2aSkillHandler {

    private final WorkflowEngine workflowEngine;

    @Override
    public String skillId() {
        return "ecommerce.knowledge_qa";
    }

    @Override
    public Map<String, Object> handle(String taskId, Object input) {
        String userInput = buildUserInput(input);

        WorkflowResult workflowResult = workflowEngine.execute(userInput, 0L, null);

        Map<String, Object> result = new HashMap<>();
        result.put("success", workflowResult.getSuccess());
        result.put("reply", workflowResult.getReply());
        result.put("targetAgent", workflowResult.getTargetAgent());
        result.put("intent", workflowResult.getIntent());
        if (workflowResult.getFinalResult() != null) {
            result.put("data", workflowResult.getFinalResult());
        }
        return result;
    }

    private String buildUserInput(Object input) {
        if (input instanceof String s) {
            return s;
        }
        if (input instanceof Map<?, ?> map) {
            if (map.containsKey("query")) {
                return String.valueOf(map.get("query"));
            }
            if (map.containsKey("question")) {
                return String.valueOf(map.get("question"));
            }
            return "知识库问答：" + JSON.toJSONString(input);
        }
        return "知识库问答：" + String.valueOf(input);
    }
}
