package com.ecommerce.agent.ai.gateway.tool;

import com.ecommerce.agent.security.SensitiveMaskUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 工具结果脱敏器 - 对工具返回的敏感数据进行脱敏处理。
 * <p>
 * 脱敏范围：手机号、邮箱、身份证号、银行卡号、详细地址。
 */
@Slf4j
@Component
public class ToolResultSanitizer {

    /**
     * 手机号正则（中国大陆 11 位）
     */
    private static final Pattern PHONE_PATTERN = Pattern.compile("(?<![\\d])1[3-9]\\d{9}(?![\\d])");

    /**
     * 邮箱正则
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.-]+");

    /**
     * 身份证号正则（18 位）
     */
    private static final Pattern ID_CARD_PATTERN = Pattern.compile("(?<![\\d])[1-9]\\d{5}(?:19|20)\\d{2}(?:0[1-9]|1[0-2])(?:0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx](?![\\d])");

    /**
     * 银行卡号正则（16-19 位数字）
     */
    private static final Pattern BANK_CARD_PATTERN = Pattern.compile("(?<![\\d])[3-6]\\d{15,18}(?![\\d])");

    /**
     * 对工具返回结果进行脱敏处理。
     *
     * @param toolCode 工具编码（用于判断是否需要脱敏）
     * @param result   原始结果字符串
     * @return 脱敏后的结果
     */
    public String sanitize(String toolCode, String result) {
        if (result == null || result.isBlank()) {
            return result;
        }

        // 知识库搜索结果不需要脱敏
        if ("knowledge-search".equals(toolCode) || "product-query".equals(toolCode)) {
            return result;
        }

        String sanitized = result;

        // 脱敏手机号
        sanitized = maskPattern(sanitized, PHONE_PATTERN, phone -> SensitiveMaskUtil.maskPhone(phone));

        // 脱敏邮箱
        sanitized = maskPattern(sanitized, EMAIL_PATTERN, email -> SensitiveMaskUtil.maskEmail(email));

        // 脱敏身份证号
        sanitized = maskPattern(sanitized, ID_CARD_PATTERN, idCard -> SensitiveMaskUtil.maskIdCard(idCard));

        // 脱敏银行卡号
        sanitized = maskPattern(sanitized, BANK_CARD_PATTERN, bankCard -> SensitiveMaskUtil.maskBankCard(bankCard));

        return sanitized;
    }

    /**
     * 使用正则匹配并替换敏感信息
     */
    private String maskPattern(String input, Pattern pattern, java.util.function.Function<String, String> masker) {
        Matcher matcher = pattern.matcher(input);
        if (!matcher.find()) {
            return input;
        }

        StringBuilder sb = new StringBuilder();
        matcher.reset();
        while (matcher.find()) {
            String matched = matcher.group();
            matcher.appendReplacement(sb, Matcher.quoteReplacement(masker.apply(matched)));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
