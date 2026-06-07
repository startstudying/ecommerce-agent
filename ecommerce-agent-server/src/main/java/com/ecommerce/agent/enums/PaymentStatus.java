package com.ecommerce.agent.enums;

import lombok.Getter;

/**
 * 支付状态枚举
 */
@Getter
public enum PaymentStatus {

    UNPAID(0, "未支付"),
    PAID(1, "已支付"),
    PARTIAL_REFUND(2, "部分退款"),
    FULL_REFUND(3, "全额退款"),
    PAYMENT_FAILED(4, "支付失败"),
    PAYMENT_TIMEOUT(5, "支付超时"),
    CANCELLED(6, "已取消");

    private final int code;
    private final String desc;

    PaymentStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static PaymentStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PaymentStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }

    public static String getDescByCode(Integer code) {
        PaymentStatus status = fromCode(code);
        return status != null ? status.getDesc() : "未知";
    }
}
