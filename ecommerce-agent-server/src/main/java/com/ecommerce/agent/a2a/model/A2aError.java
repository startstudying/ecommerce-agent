package com.ecommerce.agent.a2a.model;

import lombok.Data;

/**
 * A2A JSON-RPC 错误对象。
 */
@Data
public class A2aError {

    private int code;
    private String message;
    private Object data;

    // 标准 JSON-RPC 错误码
    public static final int PARSE_ERROR = -32700;
    public static final int INVALID_REQUEST = -32600;
    public static final int METHOD_NOT_FOUND = -32601;
    public static final int INVALID_PARAMS = -32602;
    public static final int INTERNAL_ERROR = -32603;

    // A2A 自定义错误码
    public static final int TASK_NOT_FOUND = -32001;
    public static final int SKILL_NOT_FOUND = -32002;
    public static final int AUTH_FAILED = -32003;
    public static final int PERMISSION_DENIED = -32004;
    public static final int RATE_LIMITED = -32005;
}
