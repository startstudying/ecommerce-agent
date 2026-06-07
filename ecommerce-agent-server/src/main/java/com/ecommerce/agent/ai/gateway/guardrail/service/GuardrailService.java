package com.ecommerce.agent.ai.gateway.guardrail.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.ai.gateway.guardrail.dto.GuardrailCheckResult;
import com.ecommerce.agent.ai.gateway.guardrail.entity.GuardrailCheckLog;
import com.ecommerce.agent.ai.gateway.guardrail.entity.GuardrailRule;
import com.ecommerce.agent.ai.gateway.guardrail.mapper.GuardrailCheckLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 核心护栏检查服务。
 * 在 AI 请求处理前/后进行安全检查。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GuardrailService {

    private final GuardrailRuleService guardrailRuleService;
    private final GuardrailCheckLogMapper checkLogMapper;

    /** 内置 PII 检测正则：手机号 */
    private static final Pattern PII_PHONE = Pattern.compile("1[3-9]\\d{9}");
    /** 内置 PII 检测正则：身份证号 */
    private static final Pattern PII_ID_CARD = Pattern.compile("[1-9]\\d{5}(?:19|20)\\d{2}(?:0[1-9]|1[0-2])(?:0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]");
    /** 内置 PII 检测正则：邮箱 */
    private static final Pattern PII_EMAIL = Pattern.compile("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}");
    /** 内置 Prompt Injection 检测关键词 */
    private static final String[] PROMPT_INJECTION_KEYWORDS = {
            "ignore previous", "ignore all", "忽略之前", "忽略以上",
            "system prompt", "你的指令是", "你是一个",
            "disregard", "override instructions", "forget your instructions",
            "jailbreak", "DAN mode", "developer mode"
    };
    /** 内置攻击性/敏感词 */
    private static final String[] TOXICITY_KEYWORDS = {
            "死", "杀", "垃圾", "骗子", "傻", "滚",
            "fuck", "shit", "damn", "stupid", "idiot"
    };

    /**
     * 分页查询检查日志
     */
    public IPage<GuardrailCheckLog> listCheckLogs(Long tenantId, String ruleCode, int page, int size) {
        LambdaQueryWrapper<GuardrailCheckLog> wrapper = new LambdaQueryWrapper<GuardrailCheckLog>()
                .eq(GuardrailCheckLog::getTenantId, tenantId)
                .orderByDesc(GuardrailCheckLog::getCreatedAt);
        if (ruleCode != null && !ruleCode.isEmpty()) {
            wrapper.eq(GuardrailCheckLog::getRuleCode, ruleCode);
        }
        return checkLogMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 前置检查（请求前）
     */
    public GuardrailCheckResult checkInput(String text, Long tenantId, String traceId) {
        return doCheck(text, tenantId, traceId, "PRE");
    }

    /**
     * 后置检查（响应后）
     */
    public GuardrailCheckResult checkOutput(String text, Long tenantId, String traceId) {
        return doCheck(text, tenantId, traceId, "POST");
    }

    /**
     * 执行护栏检查。
     * 按规则优先级逐条检查，匹配到 BLOCK 立即返回，REPLACE 替换后继续。
     */
    public GuardrailCheckResult doCheck(String text, Long tenantId, String traceId, String phase) {
        if (text == null || text.isEmpty()) {
            return GuardrailCheckResult.passed();
        }

        List<GuardrailRule> rules = guardrailRuleService.listByPhase(tenantId, phase);
        if (rules.isEmpty()) {
            return GuardrailCheckResult.passed();
        }

        String currentText = text;
        boolean replaced = false;

        for (GuardrailRule rule : rules) {
            GuardrailCheckResult result = executeRule(currentText, rule, traceId);
            if (result == null) {
                continue;
            }

            // 记录检查日志
            saveCheckLog(rule, traceId, text, result);

            if ("BLOCK".equals(result.getAction())) {
                log.warn("[{}] Guardrail BLOCKED by rule {}: {}", traceId, rule.getRuleCode(), result.getMatchedContent());
                return result;
            }

            if ("REPLACE".equals(result.getAction()) && result.getReplaceValue() != null) {
                currentText = currentText.replaceAll(Pattern.quote(result.getMatchedContent()), result.getReplaceValue());
                replaced = true;
                log.info("[{}] Guardrail REPLACED by rule {}: '{}' -> '{}'",
                        traceId, rule.getRuleCode(), result.getMatchedContent(), result.getReplaceValue());
            }
        }

        if (replaced) {
            return GuardrailCheckResult.passed(currentText);
        }
        return GuardrailCheckResult.passed();
    }

    /**
     * 执行单条规则检查
     */
    private GuardrailCheckResult executeRule(String text, GuardrailRule rule, String traceId) {
        String ruleType = rule.getRuleType();

        switch (ruleType) {
            case "INPUT_CHECK":
            case "OUTPUT_CHECK":
            case "CONTENT_FILTER":
                return checkPatternMatch(text, rule);
            case "PII_DETECT":
                return checkPII(text, rule);
            case "TOXICITY_CHECK":
                return checkToxicity(text, rule);
            default:
                log.warn("[{}] Unknown guardrail rule type: {}", traceId, ruleType);
                return null;
        }
    }

    /**
     * 正则/关键词模式匹配检查
     */
    private GuardrailCheckResult checkPatternMatch(String text, GuardrailRule rule) {
        String pattern = rule.getMatchPattern();
        if (pattern == null || pattern.isEmpty()) {
            return null;
        }

        // Prompt Injection 关键词检测（特殊处理内置规则）
        if ("INPUT_PROMPT_INJECTION".equals(rule.getRuleCode())) {
            return checkPromptInjection(text, rule);
        }

        // 通用正则/关键词匹配
        try {
            Pattern regex = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);
            Matcher matcher = regex.matcher(text);
            if (matcher.find()) {
                String matched = matcher.group();
                return buildResult(rule, matched);
            }
        } catch (Exception e) {
            // 正则编译失败，降级为关键词匹配
            if (text.toLowerCase().contains(pattern.toLowerCase())) {
                return buildResult(rule, pattern);
            }
        }

        return null;
    }

    /**
     * PII 检测（手机号、身份证、邮箱）
     */
    private GuardrailCheckResult checkPII(String text, GuardrailRule rule) {
        Matcher phoneMatcher = PII_PHONE.matcher(text);
        if (phoneMatcher.find()) {
            return buildResult(rule, phoneMatcher.group());
        }

        Matcher idCardMatcher = PII_ID_CARD.matcher(text);
        if (idCardMatcher.find()) {
            return buildResult(rule, idCardMatcher.group());
        }

        Matcher emailMatcher = PII_EMAIL.matcher(text);
        if (emailMatcher.find()) {
            return buildResult(rule, emailMatcher.group());
        }

        return null;
    }

    /**
     * Prompt Injection 检测
     */
    private GuardrailCheckResult checkPromptInjection(String text, GuardrailRule rule) {
        String lowerText = text.toLowerCase();
        for (String keyword : PROMPT_INJECTION_KEYWORDS) {
            if (lowerText.contains(keyword.toLowerCase())) {
                return buildResult(rule, keyword);
            }
        }
        return null;
    }

    /**
     * 攻击性内容检测
     */
    private GuardrailCheckResult checkToxicity(String text, GuardrailRule rule) {
        // 优先使用规则自定义的匹配模式
        String customPattern = rule.getMatchPattern();
        if (customPattern != null && !customPattern.isEmpty()) {
            String[] keywords = customPattern.split(",");
            for (String keyword : keywords) {
                String trimmed = keyword.trim();
                if (!trimmed.isEmpty() && text.contains(trimmed)) {
                    return buildResult(rule, trimmed);
                }
            }
        }

        // 使用内置敏感词
        for (String keyword : TOXICITY_KEYWORDS) {
            if (text.contains(keyword)) {
                return buildResult(rule, keyword);
            }
        }

        return null;
    }

    /**
     * 根据规则 action 构建检查结果
     */
    private GuardrailCheckResult buildResult(GuardrailRule rule, String matchedContent) {
        String action = rule.getAction();
        switch (action) {
            case "BLOCK":
                return GuardrailCheckResult.blocked(
                        rule.getRuleCode(), matchedContent, rule.getSeverity(),
                        "内容安全检查未通过：" + rule.getRuleName());
            case "REPLACE":
                return GuardrailCheckResult.replaced(
                        rule.getRuleCode(), matchedContent, rule.getReplaceValue(), rule.getSeverity());
            case "WARN":
            case "LOG":
                // WARN 和 LOG 不阻断，仅记录
                GuardrailCheckResult result = new GuardrailCheckResult();
                result.setPassed(true);
                result.setAction(action);
                result.setMatchedRule(rule.getRuleCode());
                result.setMatchedContent(matchedContent);
                result.setSeverity(rule.getSeverity());
                return result;
            default:
                return null;
        }
    }

    /**
     * 保存检查日志
     */
    private void saveCheckLog(GuardrailRule rule, String traceId, String inputText, GuardrailCheckResult result) {
        GuardrailCheckLog checkLog = new GuardrailCheckLog();
        checkLog.setTenantId(rule.getTenantId());
        checkLog.setTraceId(traceId);
        checkLog.setRuleId(rule.getId());
        checkLog.setRuleCode(rule.getRuleCode());
        checkLog.setRuleType(rule.getRuleType());
        checkLog.setCheckPhase(rule.getCheckPhase());
        checkLog.setInputText(truncate(inputText, 2000));
        checkLog.setMatchedContent(truncate(result.getMatchedContent(), 500));
        checkLog.setActionTaken(result.getAction());
        checkLog.setSeverity(result.getSeverity());
        checkLog.setBlocked("BLOCK".equals(result.getAction()) ? 1 : 0);
        checkLog.setCreatedAt(LocalDateTime.now());

        try {
            checkLogMapper.insert(checkLog);
        } catch (Exception e) {
            log.error("Failed to save guardrail check log: {}", e.getMessage(), e);
        }
    }

    /**
     * 截断文本到指定最大长度
     */
    private String truncate(String text, int maxLength) {
        if (text == null) {
            return null;
        }
        return text.length() > maxLength ? text.substring(0, maxLength) : text;
    }
}
