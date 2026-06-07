package com.ecommerce.agent.security;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 权限检查器
 */
@Slf4j
@Component
public class PermissionChecker {

    /**
     * 检查权限
     *
     * @param userContext 用户上下文
     * @param permission  权限码
     */
    public void check(UserContext userContext, String permission) {
        if (userContext == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        if (!userContext.hasPermission(permission)) {
            log.warn("用户[{}]无权限[{}]", userContext.getUserId(), permission);
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    /**
     * 检查任意一个权限
     *
     * @param userContext 用户上下文
     * @param permissions 权限码数组
     */
    public void checkAny(UserContext userContext, String... permissions) {
        if (userContext == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        if (!userContext.hasAnyPermission(permissions)) {
            log.warn("用户[{}]无权限[{}]", userContext.getUserId(), String.join(",", permissions));
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    /**
     * 检查订单归属
     *
     * @param userContext  用户上下文
     * @param orderUserId  订单用户ID
     */
    public void checkOrderOwner(UserContext userContext, Long orderUserId) {
        if (userContext == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        // 管理员可以查看所有订单
        if (userContext.isAdmin()) {
            return;
        }
        // 普通用户只能查看自己的订单
        if (!userContext.getUserId().equals(orderUserId)) {
            log.warn("用户[{}]尝试访问不属于他的订单[{}]", userContext.getUserId(), orderUserId);
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    /**
     * 检查数据范围
     *
     * @param userContext 用户上下文
     * @param dataUserId  数据所属用户ID
     */
    public void checkDataScope(UserContext userContext, Long dataUserId) {
        if (userContext == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        // 管理员可以查看所有数据
        if (userContext.isAdmin()) {
            return;
        }
        // 普通用户只能查看自己的数据
        if (!userContext.getUserId().equals(dataUserId)) {
            log.warn("用户[{}]尝试访问不属于他的数据[{}]", userContext.getUserId(), dataUserId);
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    /**
     * 检查区域权限
     *
     * @param userContext 用户上下文
     * @param regionId    区域ID
     */
    public void checkRegion(UserContext userContext, Long regionId) {
        if (userContext == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        // 管理员可以查看所有区域
        if (userContext.isAdmin()) {
            return;
        }
        // 检查用户是否有该区域权限
        if (userContext.getRegionId() != null && !userContext.getRegionId().equals(regionId)) {
            log.warn("用户[{}]尝试访问无权限的区域[{}]", userContext.getUserId(), regionId);
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }
}
