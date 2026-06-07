package com.ecommerce.agent.common;

import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
public enum ErrorCode {

    // 成功
    SUCCESS(200, "操作成功"),

    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请先登录"),
    FORBIDDEN(403, "拒绝访问，权限不足"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    CONFLICT(409, "资源冲突"),
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试"),

    // 服务端错误 5xx
    SYSTEM_ERROR(500, "系统内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂时不可用"),

    // 业务错误 1000+
    PARAM_ERROR(1000, "参数校验失败"),
    PARAM_EMPTY(1001, "参数不能为空"),
    PARAM_INVALID(1002, "参数格式错误"),

    // 用户相关 1100+
    USER_NOT_EXIST(1100, "用户不存在"),
    USER_PASSWORD_ERROR(1101, "密码错误"),
    USER_ACCOUNT_LOCKED(1102, "账号已被锁定"),
    USER_ACCOUNT_DISABLED(1103, "账号已被禁用"),
    USER_ALREADY_EXIST(1104, "用户已存在"),
    USER_LOGIN_EXPIRED(1105, "登录已过期，请重新登录"),

    // 商品相关 1200+
    PRODUCT_NOT_FOUND(1200, "商品不存在"),
    PRODUCT_NOT_EXIST(1200, "商品不存在"),
    PRODUCT_STOCK_INSUFFICIENT(1201, "商品库存不足"),
    PRODUCT_OFF_SHELF(1202, "商品已下架"),

    // 订单相关 1300+
    ORDER_NOT_EXIST(1300, "订单不存在"),
    ORDER_STATUS_ERROR(1301, "订单状态错误"),
    ORDER_CREATE_FAILED(1302, "订单创建失败"),
    ORDER_PAY_FAILED(1303, "订单支付失败"),
    ORDER_CANCEL_FAILED(1304, "订单取消失败"),

    // Agent相关 1400+
    AGENT_SESSION_NOT_EXIST(1400, "会话不存在"),
    AGENT_PROCESS_ERROR(1401, "Agent处理失败"),
    AGENT_TIMEOUT(1402, "Agent响应超时"),
    AGENT_RATE_LIMIT(1403, "请求过于频繁，请稍后再试"),

    // 库存相关 1500+
    STOCK_NOT_ENOUGH(1500, "库存不足"),
    INVENTORY_LOCK_FAILED(1501, "库存锁定失败"),
    INVENTORY_UNLOCK_FAILED(1502, "库存解锁失败"),
    INVENTORY_DEDUCT_FAILED(1503, "库存扣减失败"),

    // 商业计费相关 3000+
    SUBSCRIPTION_EXPIRED(3000, "套餐已过期，请续费"),
    SUBSCRIPTION_NOT_FOUND(3001, "未找到有效订阅"),
    USAGE_LIMIT_EXCEEDED(3002, "用量已达上限，请升级套餐"),
    RATE_LIMIT_EXCEEDED(3003, "操作过于频繁，请稍后再试"),
    PACKAGE_NOT_FOUND(3004, "套餐不存在"),
    BILLING_ERROR(3005, "计费处理失败"),

    // 多租户相关 3100+
    TENANT_NOT_FOUND(3100, "租户不存在"),
    TENANT_EXPIRED(3101, "租户已过期"),
    SHOP_NOT_FOUND(3102, "店铺不存在"),
    NO_TENANT_ACCESS(3103, "无权访问该租户"),

    // 试用相关 3200+
    TRIAL_NOT_STARTED(3200, "试用尚未开始"),
    TRIAL_ACTIVE(3201, "试用已激活"),
    TRIAL_EXPIRED(3202, "试用已过期，请升级正式套餐"),
    TRIAL_LIMIT_EXCEEDED(3203, "试用额度已用完，请升级正式套餐"),
    TRIAL_ALREADY_EXISTS(3204, "已有试用或正式订阅，无法重复申请"),

    // 业务错误
    BUSINESS_ERROR(2000, "业务处理失败");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
