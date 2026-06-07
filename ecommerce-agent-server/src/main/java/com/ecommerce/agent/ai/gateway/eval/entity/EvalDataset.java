package com.ecommerce.agent.ai.gateway.eval.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评估数据集实体
 */
@Data
@TableName("eval_dataset")
public class EvalDataset {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private Long shopId;

    @NotBlank(message = "数据集编码不能为空")
    private String datasetCode;

    @NotBlank(message = "数据集名称不能为空")
    private String datasetName;

    private String description;

    /** 数据集类型：PROMPT_TEST, MODEL_BENCHMARK, REGRESSION */
    @NotBlank(message = "数据集类型不能为空")
    private String datasetType;

    private Integer sampleCount;

    /** 状态：ACTIVE, DISABLED */
    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
