package com.ecommerce.agent.ai.gateway.eval.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评估运行实体
 */
@Data
@TableName("eval_run")
public class EvalRun {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private Long shopId;

    private String runCode;

    private String runName;

    private Long datasetId;

    /** 目标类型：MODEL, PROMPT, SKILL */
    private String targetType;

    /** 目标编码（modelCode/promptCode/skillCode） */
    private String targetCode;

    /** 使用的模型 */
    private String modelCode;

    /** 使用的提示词 */
    private String promptCode;

    private Integer totalSamples;

    private Integer completedSamples;

    private Integer failedSamples;

    private BigDecimal avgScore;

    private Long avgLatencyMs;

    private Integer totalTokens;

    /** 状态：PENDING, RUNNING, COMPLETED, FAILED */
    private String status;

    private String errorMessage;

    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
