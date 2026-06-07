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
 * 营销文案 A2A Skill Handler。
 * 生成商品标题、详情页文案、促销文案。
 */
@Slf4j
@Component("a2aMarketingCopySkillHandler")
@RequiredArgsConstructor
public class MarketingCopySkillHandler implements A2aSkillHandler {

    private final WorkflowEngine workflowEngine;

    @Override
    public String skillId() {
        return "ecommerce.marketing_copy";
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
            if (map.containsKey("productName") && map.containsKey("type")) {
                return "为商品「" + map.get("productName") + "」生成" + map.get("type") + "文案";
            }
            if (map.containsKey("productName")) {
                return "为商品「" + map.get("productName") + "」生成营销文案";
            }
            return "生成营销文案：" + JSON.toJSONString(input);
        }
        return "生成营销文案：" + String.valueOf(input);
    }
}
