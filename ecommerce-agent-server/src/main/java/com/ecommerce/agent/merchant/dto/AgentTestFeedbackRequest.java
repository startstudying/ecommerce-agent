package com.ecommerce.agent.merchant.dto;

import lombok.Data;

/**
 * Agent 测试台反馈请求 DTO
 */
@Data
public class AgentTestFeedbackRequest {

    /**
     * 请求链路 ID
     */
    private String traceId;

    /**
     * 反馈类型：SATISFIED, UNSATISFIED, NEED_KNOWLEDGE, NEED_HUMAN
     */
    private String feedbackType;

    /**
     * 反馈说明（可选）
     */
    private String feedbackText;
}
