package com.ecommerce.agent.a2a.handlers;

import java.util.Map;

/**
 * A2A Skill Handler 接口。
 * 每个 A2A 可调用的 Skill 实现此接口。
 */
public interface A2aSkillHandler {

    /**
     * 返回此 Handler 处理的 Skill ID。
     */
    String skillId();

    /**
     * 执行 Skill 并返回结果。
     *
     * @param taskId 任务 ID
     * @param input  输入参数（已解析的 Map）
     * @return 结果 Map
     */
    Map<String, Object> handle(String taskId, Object input);
}
