package com.ecommerce.agent.tenant.context;

/**
 * 租户上下文持有者
 * 使用 ThreadLocal 存储当前线程的租户上下文
 */
public class TenantContextHolder {

    private static final ThreadLocal<TenantContext> CONTEXT = new ThreadLocal<>();

    /**
     * 设置租户上下文
     */
    public static void setContext(TenantContext context) {
        CONTEXT.set(context);
    }

    /**
     * 获取租户上下文
     */
    public static TenantContext getContext() {
        return CONTEXT.get();
    }

    /**
     * 获取当前租户ID
     */
    public static Long getTenantId() {
        TenantContext context = CONTEXT.get();
        return context != null ? context.getTenantId() : null;
    }

    /**
     * 获取当前店铺ID
     */
    public static Long getShopId() {
        TenantContext context = CONTEXT.get();
        return context != null ? context.getShopId() : null;
    }

    /**
     * 获取当前用户ID
     */
    public static Long getUserId() {
        TenantContext context = CONTEXT.get();
        return context != null ? context.getUserId() : null;
    }

    /**
     * 判断是否为平台管理员
     */
    public static boolean isPlatformAdmin() {
        TenantContext context = CONTEXT.get();
        return context != null && context.isPlatformAdmin();
    }

    /**
     * 清除租户上下文
     */
    public static void clear() {
        CONTEXT.remove();
    }

    /**
     * 验证租户上下文是否有效
     */
    public static boolean hasValidContext() {
        TenantContext context = CONTEXT.get();
        return context != null && (context.isPlatformAdmin() || context.isValid());
    }

    /**
     * 验证是否为有效的租户上下文（非平台管理员）
     */
    public static boolean hasValidTenantContext() {
        TenantContext context = CONTEXT.get();
        return context != null && !context.isPlatformAdmin() && context.isValid();
    }

    /**
     * 断言存在有效的租户上下文
     */
    public static void assertValidContext() {
        if (!hasValidContext()) {
            throw new IllegalStateException("租户上下文未设置或无效");
        }
    }

    /**
     * 断言存在有效的租户上下文（非平台管理员）
     */
    public static void assertValidTenantContext() {
        if (!hasValidTenantContext()) {
            throw new IllegalStateException("租户上下文未设置或无效");
        }
    }
}
