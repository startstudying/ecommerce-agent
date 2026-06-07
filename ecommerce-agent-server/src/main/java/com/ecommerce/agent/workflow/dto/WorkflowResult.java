package com.ecommerce.agent.workflow.dto;

import com.ecommerce.agent.common.dto.agent.RouterResult;
import com.ecommerce.agent.workflow.engine.WorkflowStep;
import lombok.Data;

import java.util.List;

/**
 * 工作流最终结果 DTO。
 */
@Data
public class WorkflowResult {

    /** 是否成功 */
    private Boolean success;

    /** 最终结果（通用对象） */
    private Object finalResult;

    /** 执行步骤列表 */
    private List<WorkflowStep> steps;

    /** 总耗时（毫秒） */
    private Long totalCostMs;

    /** 错误信息 */
    private String errorMessage;

    /** 路由结果 */
    private RouterResult routerResult;

    // ---- 兼容字段（保持与现有代码的向后兼容） ----

    /** 意图类型 */
    private String intent;

    /** 目标 Agent 名称 */
    private String targetAgent;

    /** 回复文本 */
    private String reply;

    /** 工具调用名称列表 */
    private List<String> toolCalls;

    /** 风险等级 */
    private String riskLevel;

    /** 是否需要人工 */
    private Boolean needHuman;

    /** 是否需要确认 */
    private Boolean needConfirm;

    /** 请求 ID */
    private String requestId;

    /** 执行耗时（毫秒） */
    private Long costMs;
}
