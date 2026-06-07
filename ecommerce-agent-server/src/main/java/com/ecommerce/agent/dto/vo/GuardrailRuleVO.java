package com.ecommerce.agent.dto.vo;

import com.ecommerce.agent.ai.gateway.guardrail.entity.GuardrailRule;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 护栏规则 VO — 对外展示，隐藏内部字段
 */
@Data
public class GuardrailRuleVO {

    private Long id;
    private String ruleCode;
    private String ruleName;
    private String description;
    private String ruleType;
    private String checkPhase;
    private String matchPattern;
    private String action;
    private String replaceValue;
    private String severity;
    private Integer priority;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    public static GuardrailRuleVO from(GuardrailRule e) {
        GuardrailRuleVO vo = new GuardrailRuleVO();
        vo.setId(e.getId());
        vo.setRuleCode(e.getRuleCode());
        vo.setRuleName(e.getRuleName());
        vo.setDescription(e.getDescription());
        vo.setRuleType(e.getRuleType());
        vo.setCheckPhase(e.getCheckPhase());
        vo.setMatchPattern(e.getMatchPattern());
        vo.setAction(e.getAction());
        vo.setReplaceValue(e.getReplaceValue());
        vo.setSeverity(e.getSeverity());
        vo.setPriority(e.getPriority());
        vo.setStatus(e.getStatus());
        vo.setCreatedAt(e.getCreatedAt());
        vo.setUpdatedAt(e.getUpdatedAt());
        return vo;
    }
}
