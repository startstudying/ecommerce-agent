package com.ecommerce.agent.policy;

import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 策略上下文
 * 包含策略评估所需的所有信息
 */
@Data
@Builder
public class PolicyContext {

    /** 租户ID */
    private Long tenantId;

    /** 店铺ID */
    private Long shopId;

    /** 用户ID */
    private Long userId;

    /** 操作类型 */
    private String action;

    /** 资源类型 */
    private String resourceType;

    /** 额外参数 */
    @Builder.Default
    private Map<String, Object> params = new HashMap<>();

    /**
     * 获取参数值
     */
    public Object getParam(String key) {
        return params.get(key);
    }

    /**
     * 获取字符串参数
     */
    public String getStringParam(String key) {
        Object val = params.get(key);
        return val != null ? val.toString() : null;
    }

    /**
     * 获取字符串参数（带默认值）
     */
    public String getStringParam(String key, String defaultValue) {
        Object val = params.get(key);
        return val != null ? val.toString() : defaultValue;
    }

    /**
     * 获取整数参数
     */
    public Integer getIntParam(String key) {
        Object val = params.get(key);
        if (val == null) return null;
        if (val instanceof Number n) return n.intValue();
        try {
            return Integer.parseInt(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 获取长整数参数
     */
    public Long getLongParam(String key) {
        Object val = params.get(key);
        if (val == null) return null;
        if (val instanceof Number n) return n.longValue();
        try {
            return Long.parseLong(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
