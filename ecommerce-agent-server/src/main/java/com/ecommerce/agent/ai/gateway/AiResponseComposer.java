package com.ecommerce.agent.ai.gateway;

import com.ecommerce.agent.workflow.dto.WorkflowResult;
import lombok.Data;

/**
 * AI 响应组合器，封装 AI 请求的统一响应结构。
 */
@Data
public class AiResponseComposer {

    /**
     * 从 WorkflowResult 构建 AiResponseComposer。
     *
     * @param result 工作流执行结果
     * @return 填充了 workflow 字段的 AiResponseComposer
     */
    public static AiResponseComposer fromWorkflowResult(WorkflowResult result) {
        AiResponseComposer composer = new AiResponseComposer();
        composer.setSuccess(result.getSuccess());
        composer.setReply(result.getReply());
        composer.setData(result.getFinalResult());
        composer.setErrorMessage(result.getErrorMessage());
        composer.setIntent(result.getIntent());
        composer.setTargetAgent(result.getTargetAgent());
        composer.setRiskLevel(result.getRiskLevel());
        composer.setNeedHuman(result.getNeedHuman());
        composer.setNeedConfirm(result.getNeedConfirm());
        return composer;
    }

    /** 全链路追踪 ID */
    private String traceId;

    /** 是否成功 */
    private Boolean success;

    /** 回复文本 */
    private String reply;

    /** 附加数据 */
    private Object data;

    /** 错误信息 */
    private String errorMessage;

    /** 识别的意图 */
    private String intent;

    /** 目标 Agent 名称 */
    private String targetAgent;

    /** 处理耗时（毫秒） */
    private Long costMs;

    /** 总 Token 消耗 */
    private Integer totalTokens;

    /** 风险等级 */
    private String riskLevel;

    /** 是否需要人工介入 */
    private Boolean needHuman;

    /** 是否需要用户确认 */
    private Boolean needConfirm;
}
