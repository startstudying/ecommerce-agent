package com.ecommerce.agent.enums;

import lombok.Getter;

/**
 * 订单状态枚举
 * 统一使用 10/20/30/40/50/60 状态码
 */
@Getter
public enum OrderStatus {

    PENDING_PAYMENT(10, "待付款"),
    PAID_PENDING_SHIPMENT(20, "已付款/待发货"),
    SHIPPED(30, "已发货/待收货"),
    COMPLETED(40, "已完成"),
    CANCELLED(50, "已取消"),
    AFTER_SALE(60, "售后中");

    private final int code;
    private final String desc;

    OrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OrderStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OrderStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }

    public static String getDescByCode(Integer code) {
        OrderStatus status = fromCode(code);
        return status != null ? status.getDesc() : "未知";
    }
}
