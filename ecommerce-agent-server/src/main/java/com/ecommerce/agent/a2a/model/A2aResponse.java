package com.ecommerce.agent.a2a.model;

import lombok.Data;

/**
 * A2A JSON-RPC 响应。
 */
@Data
public class A2aResponse {

    private String jsonrpc = "2.0";
    private String id;
    private Object result;
    private A2aError error;

    public static A2aResponse success(String id, Object result) {
        A2aResponse resp = new A2aResponse();
        resp.setId(id);
        resp.setResult(result);
        return resp;
    }

    public static A2aResponse error(String id, int code, String message) {
        A2aResponse resp = new A2aResponse();
        resp.setId(id);
        A2aError err = new A2aError();
        err.setCode(code);
        err.setMessage(message);
        resp.setError(err);
        return resp;
    }
}
