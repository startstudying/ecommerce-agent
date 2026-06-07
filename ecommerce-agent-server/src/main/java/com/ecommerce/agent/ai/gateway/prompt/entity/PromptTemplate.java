package com.ecommerce.agent.ai.gateway.prompt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 提示词模板实体
 */
@Data
@TableName("prompt_template")
public class PromptTemplate {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private String templateCode;

    private String templateName;

    private String description;

    /** 分类：SYSTEM, AGENT, SKILL, GUARDRAIL */
    private String category;

    /** 模板变量定义 JSON: [{"name":"productName","type":"string","required":true}] */
    private String variables;

    /** 状态：ACTIVE, DISABLED */
    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
