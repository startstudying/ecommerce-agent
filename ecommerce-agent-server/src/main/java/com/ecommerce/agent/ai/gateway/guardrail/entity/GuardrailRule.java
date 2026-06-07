package com.ecommerce.agent.ai.gateway.guardrail.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 护栏规则实体
 */
@Data
@TableName("guardrail_rule")
public class GuardrailRule {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String ruleCode;
    private String ruleName;
    private String description;
    /** INPUT_CHECK, OUTPUT_CHECK, CONTENT_FILTER, PII_DETECT, TOXICITY_CHECK */
    private String ruleType;
    /** PRE-请求前, POST-响应后, BOTH-双向 */
    private String checkPhase;
    /** 匹配模式（正则/关键词/JSON规则） */
    private String matchPattern;
    /** BLOCK-阻断, WARN-警告, LOG-仅记录, REPLACE-替换 */
    private String action;
    /** 替换值（action=REPLACE时使用） */
    private String replaceValue;
    /** LOW, MEDIUM, HIGH, CRITICAL */
    private String severity;
    /** 优先级，数字越小优先级越高 */
    private Integer priority;
    /** ACTIVE, DISABLED */
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
