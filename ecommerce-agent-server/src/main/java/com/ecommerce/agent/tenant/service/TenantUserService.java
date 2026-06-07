package com.ecommerce.agent.tenant.service;

import com.ecommerce.agent.tenant.entity.TenantUser;

import java.util.List;

/**
 * 租户用户服务
 */
public interface TenantUserService {

    /**
     * 获取用户的默认租户关系
     */
    TenantUser getDefaultTenantUser(Long userId);

    /**
     * 添加员工到租户
     */
    void addStaff(Long tenantId, Long userId, String role);

    /**
     * 移除租户员工
     */
    void removeStaff(Long tenantId, Long userId);

    /**
     * 获取租户的所有员工
     */
    List<TenantUser> getStaffList(Long tenantId);

    /**
     * 统计租户员工数
     */
    int countStaff(Long tenantId);

    /**
     * 检查用户是否有权限访问租户
     */
    boolean hasTenantAccess(Long userId, Long tenantId);

    /**
     * 检查用户角色
     */
    String getUserRole(Long userId, Long tenantId);

    /**
     * 检查用户是否有权限访问指定店铺
     */
    boolean hasShopAccess(Long userId, Long tenantId, Long shopId);
}
