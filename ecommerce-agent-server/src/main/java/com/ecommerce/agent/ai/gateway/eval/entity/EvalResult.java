package com.ecommerce.agent.ai.gateway.eval.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评估结果详情实体
 */
@Data
@TableName("eval_result")
public class EvalResult {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private Long shopId;

    private Long runId;

    private Long sampleId;

    private String actualOutput;

    /** 评分 0-100 */
    private BigDecimal score;

    /** 各维度评分详情，JSON 格式 */
    private String scoreDetail;

    private Long latencyMs;

    private Integer tokensUsed;

    /** 评分使用的模型 */
    private String judgeModel;

    /** 评分理由 */
    private String judgeReason;

    /** 状态：PENDING, COMPLETED, FAILED */
    private String status;

    private String errorMessage;

    /** 关联TraceID */
    private String traceId;

    /** 实际意图 */
    private String actualIntent;

    /** 实际工具 */
    private String actualTool;

    /** 实际文档ID */
    private String actualDocIds;

    /** 是否通过 */
    private Integer passed;

    private Integer inputTokens;

    private Integer outputTokens;

    private LocalDateTime createdAt;
}
