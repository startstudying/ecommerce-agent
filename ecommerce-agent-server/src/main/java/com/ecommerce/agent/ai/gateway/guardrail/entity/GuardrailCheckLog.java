package com.ecommerce.agent.ai.gateway.guardrail.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 护栏检查日志实体
 */
@Data
@TableName("guardrail_check_log")
public class GuardrailCheckLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String traceId;
    private Long ruleId;
    private String ruleCode;
    private String ruleType;
    /** PRE, POST */
    private String checkPhase;
    /** 被检查的输入文本 */
    private String inputText;
    /** 匹配到的内容 */
    private String matchedContent;
    /** BLOCK, WARN, LOG, REPLACE */
    private String actionTaken;
    /** LOW, MEDIUM, HIGH, CRITICAL */
    private String severity;
    /** 是否被阻断：0-否，1-是 */
    private Integer blocked;
    private LocalDateTime createdAt;
}
