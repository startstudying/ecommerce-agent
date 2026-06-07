package com.ecommerce.agent.common.dto.agent;

import lombok.Data;

/**
 * 路由结果 DTO，由 RouterAgent 产出。
 */
@Data
public class RouterResult {

    /** 意图类型 */
    private String intent;

    /** 目标 Agent 名称 */
    private String targetAgent;

    /** 风险等级：LOW / MEDIUM / HIGH */
    private String riskLevel;

    /** 是否需要人工介入 */
    private Boolean needHuman;

    /** 路由原因说明 */
    private String reason;

    /** 路由置信度 */
    private Double confidence;

    /** 原始输入 */
    private String originalInput;

    /** 请求 ID */
    private String requestId;
}
