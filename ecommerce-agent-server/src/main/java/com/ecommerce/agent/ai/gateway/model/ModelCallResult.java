package com.ecommerce.agent.ai.gateway.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 模型调用结果
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ModelCallResult {

    private boolean success;

    private String modelCode;

    private String reply;

    private String errorCode;

    private String errorMessage;

    private Long latencyMs;

    public static ModelCallResult success(String modelCode, String reply, Long latencyMs) {
        ModelCallResult r = new ModelCallResult();
        r.setSuccess(true);
        r.setModelCode(modelCode);
        r.setReply(reply);
        r.setLatencyMs(latencyMs);
        return r;
    }

    public static ModelCallResult error(String errorCode, String errorMessage) {
        ModelCallResult r = new ModelCallResult();
        r.setSuccess(false);
        r.setErrorCode(errorCode);
        r.setErrorMessage(errorMessage);
        return r;
    }
}
