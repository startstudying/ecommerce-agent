package com.ecommerce.agent.enums;

import lombok.Getter;

/**
 * 物流状态枚举
 */
@Getter
public enum LogisticsStatus {

    NOT_SHIPPED(0, "未发货"),
    PARTIAL_SHIPPED(1, "部分发货"),
    SHIPPED(2, "已发货"),
    IN_TRANSIT(3, "运输中"),
    DELIVERED(4, "已送达"),
    RECEIVED(5, "已签收"),
    EXCEPTION(6, "异常");

    private final int code;
    private final String desc;

    LogisticsStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static LogisticsStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (LogisticsStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }

    public static String getDescByCode(Integer code) {
        LogisticsStatus status = fromCode(code);
        return status != null ? status.getDesc() : "未知";
    }
}
