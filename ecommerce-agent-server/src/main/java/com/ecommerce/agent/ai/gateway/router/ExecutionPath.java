package com.ecommerce.agent.ai.gateway.router;

/**
 * AI 请求执行路径
 * 根据用户意图选择最快、最便宜的执行路径
 */
public enum ExecutionPath {

    /** 确定性查询，不用模型 (查订单状态、查物流) */
    FAST_PATH,

    /** 知识库问答 (FAQ、政策) */
    RAG_PATH,

    /** 单工具调用 (查商品、查库存) */
    TOOL_PATH,

    /** 完整 Agent (复杂咨询、多轮对话) */
    AGENT_PATH
}
