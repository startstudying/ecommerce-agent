package com.ecommerce.agent.a2a.security;

import lombok.Data;

import java.util.Set;

/**
 * A2A 调用上下文，由 A2aAuthService 从 Token 解析而来。
 * 外部请求不能直接覆盖 tenantId/shopId/userId。
 */
@Data
public class A2aContext {

    private Long tenantId;
    private Long shopId;
    private Long userId;
    private String clientName;
    private Set<String> permissions;
}
