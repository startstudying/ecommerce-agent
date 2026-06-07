package com.ecommerce.agent.utils;

import cn.hutool.core.date.DateUtil;
import lombok.experimental.UtilityClass;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * 日期工具类
 */
@UtilityClass
public class DateUtils {

    public static final String YYYY_MM_DD = "yyyy-MM-dd";
    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    public static final String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";

    public LocalDateTime now() {
        return LocalDateTime.now();
    }

    public String format(LocalDateTime dateTime, String pattern) {
        return DateUtil.format(dateTime, pattern);
    }

    public String format(LocalDateTime dateTime) {
        return format(dateTime, YYYY_MM_DD_HH_MM_SS);
    }

    public LocalDateTime parse(String str, String pattern) {
        return DateUtil.parseLocalDateTime(str, pattern);
    }

    public LocalDateTime toLocalDateTime(Date date) {
        return DateUtil.toLocalDateTime(date);
    }

    public Date toDate(LocalDateTime localDateTime) {
        return DateUtil.date(localDateTime);
    }

    public String generateOrderNo() {
        return DateUtil.format(new Date(), YYYYMMDDHHMMSS) + cn.hutool.core.util.RandomUtil.randomNumbers(6);
    }
}
