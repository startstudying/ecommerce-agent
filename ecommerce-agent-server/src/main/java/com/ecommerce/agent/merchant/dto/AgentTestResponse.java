package com.ecommerce.agent.merchant.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Agent 测试台响应 DTO
 */
@Data
public class AgentTestResponse {

    /**
     * Agent 回答
     */
    private String answer;

    /**
     * 请求链路 ID
     */
    private String traceId;

    /**
     * 调用的工具列表
     */
    private List<Map<String, Object>> toolsCalled;

    /**
     * 命中的知识库片段
     */
    private List<Map<String, Object>> knowledgeHits;

    /**
     * 使用的 Prompt 信息
     */
    private String promptUsed;

    /**
     * 输入 Token 数
     */
    private Integer inputTokens;

    /**
     * 输出 Token 数
     */
    private Integer outputTokens;

    /**
     * 响应延迟（毫秒）
     */
    private Long latencyMs;

    /**
     * 使用的模型编码
     */
    private String modelCode;

    /**
     * Prompt 模板编码
     */
    private String promptTemplateCode;

    /**
     * Prompt 版本号
     */
    private Integer promptVersion;

    /**
     * 总 Token 数
     */
    private Integer totalTokens;

    /**
     * 预估费用
     */
    private String estimatedCost;

    /**
     * 链路步骤摘要
     */
    private List<Map<String, Object>> traceSteps;

    /**
     * 风险等级
     */
    private String riskLevel;
}
