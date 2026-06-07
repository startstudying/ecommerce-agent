package com.ecommerce.agent.a2a.security;

/**
 * A2A 上下文持有者，使用 ThreadLocal 存储当前 A2A 调用的身份信息。
 */
public class A2aContextHolder {

    private static final ThreadLocal<A2aContext> CONTEXT = new ThreadLocal<>();

    public static void setContext(A2aContext context) {
        CONTEXT.set(context);
    }

    public static A2aContext getContext() {
        return CONTEXT.get();
    }

    public static Long getTenantId() {
        A2aContext ctx = CONTEXT.get();
        return ctx != null ? ctx.getTenantId() : null;
    }

    public static Long getShopId() {
        A2aContext ctx = CONTEXT.get();
        return ctx != null ? ctx.getShopId() : null;
    }

    public static Long getUserId() {
        A2aContext ctx = CONTEXT.get();
        return ctx != null ? ctx.getUserId() : null;
    }

    public static String getClientName() {
        A2aContext ctx = CONTEXT.get();
        return ctx != null ? ctx.getClientName() : null;
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
