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
 * 物流查询 A2A Skill Handler。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LogisticsQuerySkillHandler implements A2aSkillHandler {

    private final WorkflowEngine workflowEngine;

    @Override
    public String skillId() {
        return "ecommerce.logistics_query";
    }

    @Override
    public Map<String, Object> handle(String taskId, Object input) {
        String userInput = buildUserInput(input);

        WorkflowResult workflowResult = workflowEngine.execute(userInput, 0L, null);

        Map<String, Object> result = new HashMap<>();
        result.put("success", workflowResult.getSuccess());
        result.put("reply", workflowResult.getReply());
        result.put("targetAgent", workflowResult.getTargetAgent());
        result.put("readOnly", true);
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
            if (map.containsKey("orderId")) {
                return "查询订单 " + map.get("orderId") + " 的物流状态和轨迹";
            }
            if (map.containsKey("trackingNumber")) {
                return "查询物流单号 " + map.get("trackingNumber") + " 的状态";
            }
            return "查询物流状态：" + JSON.toJSONString(input);
        }
        return "查询物流状态：" + String.valueOf(input);
    }
}
