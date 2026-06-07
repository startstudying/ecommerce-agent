package com.ecommerce.agent.security;

import org.springframework.stereotype.Component;

/**
 * 用户上下文持有者
 * 使用ThreadLocal存储UserContext
 */
@Component
public class UserContextHolder {

    private static final ThreadLocal<UserContext> USER_CONTEXT = new ThreadLocal<>();

    /**
     * 获取当前用户上下文
     *
     * @return UserContext
     */
    public static UserContext get() {
        return USER_CONTEXT.get();
    }

    /**
     * 设置用户上下文
     *
     * @param context 用户上下文
     */
    public static void set(UserContext context) {
        USER_CONTEXT.set(context);
    }

    /**
     * 清除用户上下文
     */
    public static void clear() {
        USER_CONTEXT.remove();
    }

    /**
     * 获取当前用户ID
     *
     * @return 用户ID
     */
    public static Long getUserId() {
        UserContext context = get();
        return context != null ? context.getUserId() : null;
    }

    /**
     * 获取当前用户名
     *
     * @return 用户名
     */
    public static String getUsername() {
        UserContext context = get();
        return context != null ? context.getUsername() : null;
    }

    /**
     * 获取当前用户角色
     *
     * @return 角色
     */
    public static String getRole() {
        UserContext context = get();
        return context != null ? context.getRole() : null;
    }

    /**
     * 检查当前用户是否有指定权限
     *
     * @param permission 权限码
     * @return true-有权限
     */
    public static boolean hasPermission(String permission) {
        UserContext context = get();
        return context != null && context.hasPermission(permission);
    }
}
