package com.ecommerce.agent.a2a.model;

import lombok.Data;

import java.util.Map;

/**
 * A2A JSON-RPC 请求。
 */
@Data
public class A2aRequest {

    /** JSON-RPC 版本，固定 "2.0" */
    private String jsonrpc = "2.0";

    /** 请求 ID */
    private String id;

    /** 方法名：tasks/send, tasks/get, tasks/cancel, tasks/sendSubscribe */
    private String method;

    /** 方法参数 */
    private Map<String, Object> params;
}
