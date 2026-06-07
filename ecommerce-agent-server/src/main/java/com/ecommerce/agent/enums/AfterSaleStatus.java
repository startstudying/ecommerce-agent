package com.ecommerce.agent.enums;

import lombok.Getter;

/**
 * 售后状态枚举
 */
@Getter
public enum AfterSaleStatus {

    NO_AFTER_SALE(0, "无售后"),
    PENDING_REVIEW(10, "待审核"),
    PENDING_RETURN(20, "待退货"),
    PENDING_RECEIVE(30, "待收货"),
    PENDING_REFUND(40, "待退款"),
    REFUND_SUCCESS(50, "退款成功"),
    CLOSED(60, "已关闭");

    private final int code;
    private final String desc;

    AfterSaleStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static AfterSaleStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (AfterSaleStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }

    public static String getDescByCode(Integer code) {
        AfterSaleStatus status = fromCode(code);
        return status != null ? status.getDesc() : "未知";
    }
}
