package com.ecommerce.agent.common.log;

import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 日志脱敏转换器
 * 对敏感数据（手机号、邮箱、身份证、API Key、银行卡等）进行脱敏处理
 */
public class SensitiveDataConverter extends ClassicConverter {

    // 手机号：138****1234
    private static final Pattern PHONE_PATTERN = Pattern.compile("(1[3-9]\\d)\\d{4}(\\d{4})");
    // 邮箱：t***@example.com
    private static final Pattern EMAIL_PATTERN = Pattern.compile("(\\w{1,3})\\w+(@\\w+\\.\\w+)");
    // 身份证：110***********1234
    private static final Pattern ID_CARD_PATTERN = Pattern.compile("(\\d{3})\\d{11}(\\d{4})");
    // API Key：ak_****abcd（保留前缀和后4位）
    private static final Pattern API_KEY_PATTERN = Pattern.compile("(ak_|sk_|key_)(\\w{4})(\\w+)(\\w{4})");
    // 银行卡：6222****1234
    private static final Pattern BANK_CARD_PATTERN = Pattern.compile("(\\d{4})\\d{8,12}(\\d{4})");

    @Override
    public String convert(ILoggingEvent event) {
        String message = event.getFormattedMessage();
        if (message == null || message.isEmpty()) {
            return message;
        }
        return desensitize(message);
    }

    private String desensitize(String message) {
        // 手机号
        message = replacePattern(message, PHONE_PATTERN, "$1****$2");
        // 邮箱
        message = replacePattern(message, EMAIL_PATTERN, "$1***$2");
        // 身份证
        message = replacePattern(message, ID_CARD_PATTERN, "$1***********$2");
        // API Key
        message = replacePattern(message, API_KEY_PATTERN, "$1****$4");
        // 银行卡
        message = replacePattern(message, BANK_CARD_PATTERN, "$1****$2");
        return message;
    }

    private String replacePattern(String message, Pattern pattern, String replacement) {
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            return matcher.replaceAll(replacement);
        }
        return message;
    }
}
