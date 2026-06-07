package com.ecommerce.agent.security;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * 敏感信息脱敏工具类
 */
@Slf4j
public class SensitiveMaskUtil {

    /**
     * 手机号脱敏
     * 13812345678 -> 138****5678
     *
     * @param phone 手机号
     * @return 脱敏后的手机号
     */
    public static String maskPhone(String phone) {
        if (StringUtils.isBlank(phone)) {
            return "";
        }
        if (phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 姓名脱敏
     * 张三 -> 张*
     * 张三丰 -> 张*丰
     * 欧阳锋 -> 欧*锋
     *
     * @param name 姓名
     * @return 脱敏后的姓名
     */
    public static String maskName(String name) {
        if (StringUtils.isBlank(name)) {
            return "";
        }
        int length = name.length();
        if (length == 1) {
            return "*";
        } else if (length == 2) {
            return name.charAt(0) + "*";
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append(name.charAt(0));
            for (int i = 1; i < length - 1; i++) {
                sb.append("*");
            }
            sb.append(name.charAt(length - 1));
            return sb.toString();
        }
    }

    /**
     * 地址脱敏
     * 保留省市区，详细地址脱敏
     *
     * @param address 地址
     * @return 脱敏后的地址
     */
    public static String maskAddress(String address) {
        if (StringUtils.isBlank(address)) {
            return "";
        }
        int length = address.length();
        if (length <= 6) {
            return address.substring(0, 2) + "***";
        }
        // 保留前6个字符（通常是省市区），后面脱敏
        return address.substring(0, 6) + "***";
    }

    /**
     * 邮箱脱敏
     * example@gmail.com -> e***@gmail.com
     *
     * @param email 邮箱
     * @return 脱敏后的邮箱
     */
    public static String maskEmail(String email) {
        if (StringUtils.isBlank(email)) {
            return "";
        }
        int atIndex = email.indexOf('@');
        if (atIndex <= 0) {
            return email;
        }
        String prefix = email.substring(0, atIndex);
        String suffix = email.substring(atIndex);

        if (prefix.length() <= 1) {
            return "*" + suffix;
        } else if (prefix.length() <= 3) {
            return prefix.charAt(0) + "*" + suffix;
        } else {
            return prefix.charAt(0) + "***" + suffix;
        }
    }

    /**
     * 身份证脱敏
     * 110101199001011234 -> 110101********1234
     *
     * @param idCard 身份证号
     * @return 脱敏后的身份证号
     */
    public static String maskIdCard(String idCard) {
        if (StringUtils.isBlank(idCard)) {
            return "";
        }
        int length = idCard.length();
        if (length != 15 && length != 18) {
            return idCard;
        }
        if (length == 18) {
            return idCard.substring(0, 6) + "********" + idCard.substring(14);
        } else {
            // 15位身份证
            return idCard.substring(0, 6) + "******" + idCard.substring(12);
        }
    }

    /**
     * 银行卡号脱敏
     * 6222021234567890123 -> 622202*********0123
     *
     * @param bankCard 银行卡号
     * @return 脱敏后的银行卡号
     */
    public static String maskBankCard(String bankCard) {
        if (StringUtils.isBlank(bankCard)) {
            return "";
        }
        int length = bankCard.length();
        if (length <= 8) {
            return bankCard;
        }
        // 保留前4位和后4位
        return bankCard.substring(0, 4) + "************".substring(0, length - 8) + bankCard.substring(length - 4);
    }

    /**
     * 密码脱敏
     * 全部显示为*
     *
     * @param password 密码
     * @return 脱敏后的密码
     */
    public static String maskPassword(String password) {
        if (StringUtils.isBlank(password)) {
            return "";
        }
        return "********";
    }

    /**
     * 通用脱敏
     * 保留前n位和后m位，中间用*代替
     *
     * @param str       原始字符串
     * @param prefixLen 保留前几位
     * @param suffixLen 保留后几位
     * @return 脱敏后的字符串
     */
    public static String maskGeneral(String str, int prefixLen, int suffixLen) {
        if (StringUtils.isBlank(str)) {
            return "";
        }
        int length = str.length();
        if (length <= prefixLen + suffixLen) {
            return str;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(str, 0, prefixLen);
        int starCount = length - prefixLen - suffixLen;
        for (int i = 0; i < starCount; i++) {
            sb.append("*");
        }
        sb.append(str.substring(length - suffixLen));
        return sb.toString();
    }
}
