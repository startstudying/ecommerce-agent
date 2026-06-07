package com.ecommerce.agent.ai.gateway.prompt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提示词版本实体
 */
@Data
@TableName("prompt_version")
public class PromptVersion {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private Long templateId;

    private Integer version;

    private String systemPrompt;

    /** 支持 {{variable}} 变量占位符 */
    private String userPromptTemplate;

    /** 推荐使用的模型 */
    private String modelCode;

    private BigDecimal temperature;

    private Integer maxTokens;

    private String changeLog;

    /** 状态：DRAFT, ACTIVE, DEPRECATED */
    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
