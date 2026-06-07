package com.ecommerce.agent.common.context;

public class RequestContextHolder {
    private static final ThreadLocal<RequestContext> CONTEXT = new ThreadLocal<>();

    public static void set(RequestContext context) {
        CONTEXT.set(context);
    }

    public static RequestContext get() {
        return CONTEXT.get();
    }

    public static Long getTenantId() {
        RequestContext ctx = CONTEXT.get();
        return ctx != null ? ctx.getTenantId() : null;
    }

    public static Long getShopId() {
        RequestContext ctx = CONTEXT.get();
        return ctx != null ? ctx.getShopId() : null;
    }

    public static Long getUserId() {
        RequestContext ctx = CONTEXT.get();
        return ctx != null ? ctx.getUserId() : null;
    }

    public static String getTraceId() {
        RequestContext ctx = CONTEXT.get();
        return ctx != null ? ctx.getTraceId() : null;
    }

    public static boolean isPlatformAdmin() {
        RequestContext ctx = CONTEXT.get();
        return ctx != null && ctx.isPlatformAdmin();
    }

    public static boolean hasValidContext() {
        RequestContext ctx = CONTEXT.get();
        return ctx != null && (ctx.isPlatformAdmin() || ctx.isValid());
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
