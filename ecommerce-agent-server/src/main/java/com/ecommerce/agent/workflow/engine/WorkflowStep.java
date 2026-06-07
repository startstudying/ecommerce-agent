package com.ecommerce.agent.workflow.engine;

import lombok.Data;

/**
 * 工作流步骤定义，记录每一步的执行信息。
 */
@Data
public class WorkflowStep {

    /** 步骤索引（从 1 开始） */
    private int stepIndex;

    /** 执行该步骤的 Agent 名称 */
    private String agentName;

    /** 步骤类型：ROUTER, AGENT_EXEC, TOOL_CALL, SKILL_CALL */
    private String stepType;

    /** 步骤输入 */
    private Object input;

    /** 步骤输出 */
    private Object output;

    /** 是否成功 */
    private boolean success;

    /** 错误信息（失败时） */
    private String errorMessage;

    /** 该步骤耗时（毫秒） */
    private long costMs;

    public WorkflowStep() {
    }

    public WorkflowStep(int stepIndex, String agentName, String stepType) {
        this.stepIndex = stepIndex;
        this.agentName = agentName;
        this.stepType = stepType;
    }

    public static WorkflowStep of(int stepIndex, String agentName, String stepType,
                                   Object input, Object output, boolean success,
                                   String errorMessage, long costMs) {
        WorkflowStep step = new WorkflowStep(stepIndex, agentName, stepType);
        step.setInput(input);
        step.setOutput(output);
        step.setSuccess(success);
        step.setErrorMessage(errorMessage);
        step.setCostMs(costMs);
        return step;
    }
}
