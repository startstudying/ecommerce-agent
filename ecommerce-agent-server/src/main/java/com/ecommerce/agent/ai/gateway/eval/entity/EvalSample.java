package com.ecommerce.agent.ai.gateway.eval.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评估样本实体
 */
@Data
@TableName("eval_sample")
public class EvalSample {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private Long shopId;

    private Long datasetId;

    private Integer sampleIndex;

    @NotBlank(message = "输入文本不能为空")
    private String inputText;

    /** 期望输出（用于自动评分） */
    private String expectedOutput;

    /** 上下文信息（如知识库、用户画像等），JSON 格式 */
    private String contextJson;

    /** 元数据，JSON 格式 */
    private String metadataJson;

    /** 期望意图 */
    private String expectedIntent;

    /** 期望工具 */
    private String expectedTool;

    /** 期望文档ID，逗号分隔 */
    private String expectedDocIds;

    /** 期望关键词，逗号分隔 */
    private String expectedAnswerKeywords;

    /** 标签 */
    private String tags;

    /** 状态 */
    private String status;

    private LocalDateTime createdAt;
}
