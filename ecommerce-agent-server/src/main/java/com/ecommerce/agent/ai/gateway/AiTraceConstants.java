package com.ecommerce.agent.ai.gateway;

/**
 * AI Trace 步骤类型常量
 */
public final class AiTraceConstants {

    private AiTraceConstants() {}

    /** 收到请求 */
    public static final String STEP_REQUEST_RECEIVED = "REQUEST_RECEIVED";

    /** 上下文构建完成 */
    public static final String STEP_CONTEXT_BUILT = "CONTEXT_BUILT";

    /** 风险检查 */
    public static final String STEP_RISK_CHECK = "RISK_CHECK";

    /** 调用 Agent */
    public static final String STEP_AGENT_CALL = "AGENT_CALL";

    /** 工具调用（预留） */
    public static final String STEP_TOOL_CALL = "TOOL_CALL";

    /** 知识库检索（预留） */
    public static final String STEP_RAG_SEARCH = "RAG_SEARCH";

    /** 模型调用 */
    public static final String STEP_MODEL_CALL = "MODEL_CALL";

    /** 最终响应 */
    public static final String STEP_FINAL_RESPONSE = "FINAL_RESPONSE";

    /** 上下文包构建 */
    public static final String STEP_CONTEXT_PACK = "CONTEXT_PACK";

    /** 异常 */
    public static final String STEP_ERROR = "ERROR";
}
