package com.ecommerce.agent.ai.gateway.tool;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 工具执行结果
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ToolExecutionResult {

    private boolean success;

    private String toolCode;

    private String output;

    private String errorCode;

    private String errorMessage;

    private Long latencyMs;

    private Boolean needConfirm;

    private Boolean needHuman;

    public static ToolExecutionResult success(String toolCode, String output, Long latencyMs,
                                               Boolean needConfirm, Boolean needHuman) {
        ToolExecutionResult r = new ToolExecutionResult();
        r.setSuccess(true);
        r.setToolCode(toolCode);
        r.setOutput(output);
        r.setLatencyMs(latencyMs);
        r.setNeedConfirm(needConfirm);
        r.setNeedHuman(needHuman);
        return r;
    }

    public static ToolExecutionResult error(String errorCode, String errorMessage) {
        ToolExecutionResult r = new ToolExecutionResult();
        r.setSuccess(false);
        r.setErrorCode(errorCode);
        r.setErrorMessage(errorMessage);
        return r;
    }
}
