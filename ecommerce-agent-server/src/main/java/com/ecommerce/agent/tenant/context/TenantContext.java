package com.ecommerce.agent.tenant.context;

import lombok.Data;

/**
 * 租户上下文信息
 * 存储当前请求的租户和店铺信息
 */
@Data
public class TenantContext {

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 店铺ID
     */
    private Long shopId;

    /**
     * 租户编码
     */
    private String tenantCode;

    /**
     * 店铺编码
     */
    private String shopCode;

    /**
     * 是否为平台管理员
     */
    private boolean platformAdmin;

    /**
     * 当前用户ID
     */
    private Long userId;

    /**
     * 用户在租户中的角色
     */
    private String userRole;

    /**
     * 是否为有效的租户上下文
     */
    public boolean isValid() {
        return tenantId != null && shopId != null;
    }

    /**
     * 创建平台管理员上下文
     */
    public static TenantContext platformAdmin(Long userId) {
        TenantContext context = new TenantContext();
        context.setPlatformAdmin(true);
        context.setUserId(userId);
        return context;
    }

    /**
     * 创建普通租户上下文
     */
    public static TenantContext of(Long tenantId, Long shopId, Long userId) {
        TenantContext context = new TenantContext();
        context.setTenantId(tenantId);
        context.setShopId(shopId);
        context.setUserId(userId);
        context.setPlatformAdmin(false);
        return context;
    }

    /**
     * 创建带编码的租户上下文
     */
    public static TenantContext of(Long tenantId, Long shopId, String tenantCode, String shopCode, Long userId) {
        TenantContext context = new TenantContext();
        context.setTenantId(tenantId);
        context.setShopId(shopId);
        context.setTenantCode(tenantCode);
        context.setShopCode(shopCode);
        context.setUserId(userId);
        context.setPlatformAdmin(false);
        return context;
    }
}
