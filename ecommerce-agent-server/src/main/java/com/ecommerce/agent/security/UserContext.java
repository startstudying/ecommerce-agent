package com.ecommerce.agent.security;

import cn.dev33.satoken.stp.StpUtil;
import lombok.Data;

/**
 * 用户上下文
 * 支持作为实例对象使用，同时保留静态便捷方法
 */
@Data
public class UserContext {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 角色
     */
    private String role;

    /**
     * 区域ID
     */
    private Long regionId;

    public UserContext() {
    }

    public UserContext(Long userId, String username, String role, Long regionId) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.regionId = regionId;
    }

    /**
     * 检查当前用户是否有指定权限
     *
     * @param permission 权限码
     * @return true-有权限
     */
    public boolean hasPermission(String permission) {
        return StpUtil.hasPermission(permission);
    }

    /**
     * 检查当前用户是否有任意一个权限
     *
     * @param permissions 权限码数组
     * @return true-有权限
     */
    public boolean hasAnyPermission(String... permissions) {
        for (String permission : permissions) {
            if (hasPermission(permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查当前用户是否有指定角色
     *
     * @param role 角色标识
     * @return true-有角色
     */
    public boolean hasRole(String role) {
        return StpUtil.hasRole(role);
    }

    /**
     * 检查是否是管理员
     *
     * @return true-是管理员
     */
    public boolean isAdmin() {
        return hasRole("ADMIN") || hasRole("admin");
    }

    /**
     * 权限列表（用于SaTokenInterceptor设置）
     */
    private java.util.List<String> permissions;

    public java.util.List<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(java.util.List<String> permissions) {
        this.permissions = permissions;
    }

    /**
     * 获取当前登录用户ID
     *
     * @return 用户ID
     */
    public static Long getCurrentUserId() {
        if (StpUtil.isLogin()) {
            return StpUtil.getLoginIdAsLong();
        }
        return null;
    }

    /**
     * 获取当前登录用户ID（字符串）
     *
     * @return 用户ID
     */
    public static String getUserIdAsString() {
        return StpUtil.getLoginIdAsString();
    }

    /**
     * 检查是否已登录
     *
     * @return true-已登录
     */
    public static boolean isLogin() {
        return StpUtil.isLogin();
    }

    /**
     * 获取当前会话Token
     *
     * @return Token值
     */
    public static String getToken() {
        return StpUtil.getTokenValue();
    }
}
