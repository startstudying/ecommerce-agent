package com.ecommerce.agent.ai.gateway.guardrail.dto;

import lombok.Data;

/**
 * 护栏检查结果
 */
@Data
public class GuardrailCheckResult {

    /** 是否通过检查 */
    private boolean passed;

    /** 执行的动作：BLOCK, WARN, LOG, REPLACE */
    private String action;

    /** 匹配到的规则编码 */
    private String matchedRule;

    /** 匹配到的内容 */
    private String matchedContent;

    /** 替换值（action=REPLACE时） */
    private String replaceValue;

    /** 替换后的完整文本（action=REPLACE时，经规则替换后的最终文本） */
    private String replacedText;

    /** 严重程度 */
    private String severity;

    /** 给用户的消息 */
    private String message;

    /**
     * 构造通过的结果
     */
    public static GuardrailCheckResult passed() {
        GuardrailCheckResult result = new GuardrailCheckResult();
        result.setPassed(true);
        return result;
    }

    /**
     * 构造通过但文本被替换的结果
     */
    public static GuardrailCheckResult passed(String replacedText) {
        GuardrailCheckResult result = new GuardrailCheckResult();
        result.setPassed(true);
        result.setAction("REPLACE");
        result.setReplacedText(replacedText);
        return result;
    }

    /**
     * 构造被阻断的结果
     */
    public static GuardrailCheckResult blocked(String ruleCode, String matchedContent, String severity, String message) {
        GuardrailCheckResult result = new GuardrailCheckResult();
        result.setPassed(false);
        result.setAction("BLOCK");
        result.setMatchedRule(ruleCode);
        result.setMatchedContent(matchedContent);
        result.setSeverity(severity);
        result.setMessage(message);
        return result;
    }

    /**
     * 构造替换的结果
     */
    public static GuardrailCheckResult replaced(String ruleCode, String matchedContent, String replaceValue, String severity) {
        GuardrailCheckResult result = new GuardrailCheckResult();
        result.setPassed(true);
        result.setAction("REPLACE");
        result.setMatchedRule(ruleCode);
        result.setMatchedContent(matchedContent);
        result.setReplaceValue(replaceValue);
        result.setSeverity(severity);
        return result;
    }
}
