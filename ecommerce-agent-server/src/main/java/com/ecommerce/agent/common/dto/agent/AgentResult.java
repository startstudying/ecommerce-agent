package com.ecommerce.agent.common.dto.agent;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Agent 执行结果 DTO。
 */
@Data
public class AgentResult {

    /** Agent 名称 */
    private String agentName;

    /** 是否成功 */
    private Boolean success;

    /** 执行结果（通用对象） */
    private Object result;

    /** 回复文本 */
    private String reply;

    /** 工具调用列表（每个元素为一次工具调用的详情 Map） */
    private List<Map<String, Object>> toolCalls;

    /** 工具调用名称列表（兼容旧字段） */
    private List<String> toolCallNames;

    /** 是否需要用户确认 */
    private Boolean needConfirm;

    /** 确认动作类型 */
    private String confirmActionType;

    /** 确认动作 ID */
    private String confirmActionId;

    /** 错误信息 */
    private String errorMessage;

    /** 请求 ID */
    private String requestId;

    /** 消息（兼容旧字段） */
    private String message;

    /** 执行耗时（毫秒） */
    private Long costMs;
}
