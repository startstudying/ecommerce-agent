package com.ecommerce.agent.tenant.interceptor;

import cn.dev33.satoken.stp.StpUtil;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.tenant.context.TenantContext;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import com.ecommerce.agent.tenant.entity.Shop;
import com.ecommerce.agent.tenant.entity.TenantUser;
import com.ecommerce.agent.tenant.mapper.ShopMapper;
import com.ecommerce.agent.tenant.service.TenantUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 租户上下文拦截器
 * 从请求中解析租户信息并设置到上下文
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TenantContextInterceptor implements HandlerInterceptor {

    private final TenantUserService tenantUserService;
    private final ShopMapper shopMapper;

    // 请求头中的租户信息
    private static final String HEADER_TENANT_ID = "X-Tenant-Id";
    private static final String HEADER_SHOP_ID = "X-Shop-Id";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        try {
            // 1. 检查是否为平台管理员
            if (isPlatformAdmin()) {
                Long userId = StpUtil.getLoginIdAsLong();
                TenantContext context = TenantContext.platformAdmin(userId);
                TenantContextHolder.setContext(context);
                log.debug("Set platform admin context for user: {}", userId);
                return true;
            }

            // 2. 从请求头获取租户和店铺ID
            String tenantIdStr = request.getHeader(HEADER_TENANT_ID);
            String shopIdStr = request.getHeader(HEADER_SHOP_ID);

            // 3. 如果用户已登录，优先基于用户权限建立上下文
            if (StpUtil.isLogin()) {
                Long userId = StpUtil.getLoginIdAsLong();

                // 3a. 如果请求头中包含租户/店铺信息，必须验证用户是否有权限访问
                if (tenantIdStr != null && shopIdStr != null) {
                    Long tenantId = parseLongOrNull(tenantIdStr);
                    Long shopId = parseLongOrNull(shopIdStr);

                    if (tenantId != null && shopId != null
                            && tenantUserService.hasShopAccess(userId, tenantId, shopId)) {
                        // 用户有权限，使用请求头中的租户/店铺
                        TenantUser tenantUser = tenantUserService.getDefaultTenantUser(userId);
                        TenantContext context = TenantContext.of(tenantId, shopId, userId);
                        if (tenantUser != null) {
                            context.setUserRole(tenantUser.getRole());
                        }
                        TenantContextHolder.setContext(context);
                        log.debug("Set tenant context from validated header: tenantId={}, shopId={}, userId={}",
                                tenantId, shopId, userId);
                        return true;
                    }

                    // 验证失败，记录日志并回退到用户默认租户/店铺
                    log.warn("User {} does not have access to tenant={}/shop={}, falling back to default",
                            userId, tenantId, shopId);
                }

                // 3b. 回退：从当前用户的默认租户关系中获取
                TenantUser tenantUser = tenantUserService.getDefaultTenantUser(userId);
                if (tenantUser != null) {
                    Long tenantId = tenantUser.getTenantId();
                    // 查询租户的主店铺作为 shopId，而不是使用 tenant_user.id
                    Shop mainShop = shopMapper.selectMainShop(tenantId);
                    Long shopId = mainShop != null ? mainShop.getId() : tenantUser.getShopId();

                    if (shopId == null) {
                        log.error("Cannot determine shopId for user {} in tenant {}", userId, tenantId);
                        throw new BusinessException(ErrorCode.SHOP_NOT_FOUND, "无法确定默认店铺，请联系管理员");
                    }

                    TenantContext context = TenantContext.of(tenantId, shopId, userId);
                    context.setUserRole(tenantUser.getRole());
                    TenantContextHolder.setContext(context);
                    log.debug("Set tenant context from user default: tenantId={}, shopId={}, userId={}",
                            tenantId, shopId, userId);
                    return true;
                }

                // 用户已登录但没有租户关系
                log.error("User {} has no tenant association", userId);
                throw new BusinessException(ErrorCode.NO_TENANT_ACCESS, "用户未关联任何租户");
            }

            // 4. 未登录用户：仅当请求头中包含有效租户/店铺时才允许（用于匿名访问特定租户资源的场景）
            if (tenantIdStr != null && shopIdStr != null) {
                Long tenantId = parseLongOrNull(tenantIdStr);
                Long shopId = parseLongOrNull(shopIdStr);

                if (tenantId != null && shopId != null) {
                    TenantContext context = TenantContext.of(tenantId, shopId, null);
                    TenantContextHolder.setContext(context);
                    log.debug("Set tenant context from header for anonymous request: tenantId={}, shopId={}",
                            tenantId, shopId);
                    return true;
                }
            }

            // 5. 允许匿名访问的接口（如登录、注册）
            log.debug("No tenant context set for anonymous request: {}", request.getRequestURI());
            return true;

        } catch (BusinessException e) {
            log.error("Failed to set tenant context: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Failed to set tenant context", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "租户上下文初始化失败");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清理租户上下文，防止内存泄漏
        TenantContextHolder.clear();
        log.debug("Cleared tenant context");
    }

    /**
     * 判断当前用户是否为平台管理员
     */
    private boolean isPlatformAdmin() {
        if (!StpUtil.isLogin()) {
            return false;
        }
        try {
            // 检查是否有平台管理员角色
            return StpUtil.hasRole("PLATFORM_ADMIN") || StpUtil.hasRole("SUPER_ADMIN");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 安全地将字符串解析为 Long，解析失败返回 null
     */
    private Long parseLongOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            log.warn("Invalid long value: {}", value);
            return null;
        }
    }
}
