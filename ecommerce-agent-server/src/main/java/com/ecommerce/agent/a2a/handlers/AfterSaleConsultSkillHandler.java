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
 * 售后咨询 A2A Skill Handler。
 * 只能咨询和建议，不能自动退款。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AfterSaleConsultSkillHandler implements A2aSkillHandler {

    private final WorkflowEngine workflowEngine;

    @Override
    public String skillId() {
        return "ecommerce.after_sale_consult";
    }

    @Override
    public Map<String, Object> handle(String taskId, Object input) {
        String userInput = buildUserInput(input);

        WorkflowResult workflowResult = workflowEngine.execute(userInput, 0L, null);

        Map<String, Object> result = new HashMap<>();
        result.put("success", workflowResult.getSuccess());
        result.put("reply", workflowResult.getReply());
        result.put("targetAgent", workflowResult.getTargetAgent());
        result.put("advisoryOnly", true);
        result.put("needHuman", workflowResult.getNeedHuman());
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
            if (map.containsKey("orderId") && map.containsKey("issue")) {
                return "订单 " + map.get("orderId") + " 的售后问题：" + map.get("issue");
            }
            return "售后咨询：" + JSON.toJSONString(input);
        }
        return "售后咨询：" + String.valueOf(input);
    }
}
