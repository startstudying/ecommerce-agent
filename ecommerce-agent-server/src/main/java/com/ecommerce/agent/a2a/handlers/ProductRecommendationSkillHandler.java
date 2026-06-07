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
 * 商品推荐 A2A Skill Handler。
 * 内部调用 WorkflowEngine → RouterAgent → SalesAgent。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductRecommendationSkillHandler implements A2aSkillHandler {

    private final WorkflowEngine workflowEngine;

    @Override
    public String skillId() {
        return "ecommerce.product_recommendation";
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
            // 尝试提取 query 字段
            if (map.containsKey("query")) {
                return String.valueOf(map.get("query"));
            }
            if (map.containsKey("productName")) {
                StringBuilder sb = new StringBuilder();
                sb.append("帮我推荐商品：").append(map.get("productName"));
                if (map.containsKey("budget")) {
                    sb.append("，预算").append(map.get("budget"));
                }
                if (map.containsKey("requirements")) {
                    sb.append("，需求：").append(map.get("requirements"));
                }
                return sb.toString();
            }
            return JSON.toJSONString(input);
        }
        return String.valueOf(input);
    }
}
