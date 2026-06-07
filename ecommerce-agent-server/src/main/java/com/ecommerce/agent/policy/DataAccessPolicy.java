package com.ecommerce.agent.policy;

import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 数据访问控制策略
 * 检查是否访问自己的数据，防止跨租户数据泄露
 */
@Slf4j
@Component
public class DataAccessPolicy implements Policy {

    /** 策略名称 */
    private static final String POLICY_NAME = "DataAccessPolicy";

    @Override
    public String getName() {
        return POLICY_NAME;
    }

    @Override
    public int getOrder() {
        return 70;
    }

    @Override
    public PolicyResult evaluate(PolicyContext context) {
        Long contextTenantId = context.getTenantId();
        Long contextShopId = context.getShopId();

        // 平台管理员跳过数据访问检查
        if (TenantContextHolder.isPlatformAdmin()) {
            return PolicyResult.allow(POLICY_NAME);
        }

        // 获取当前请求的租户上下文
        Long currentTenantId = TenantContextHolder.getTenantId();
        Long currentShopId = TenantContextHolder.getShopId();

        // 检查租户ID一致性
        if (contextTenantId != null && currentTenantId != null
                && !contextTenantId.equals(currentTenantId)) {
            log.warn("Cross-tenant data access attempt: contextTenantId={}, currentTenantId={}, userId={}",
                    contextTenantId, currentTenantId, context.getUserId());
            return PolicyResult.deny(POLICY_NAME,
                    "无权访问其他租户的数据")
                    .withContext("contextTenantId", contextTenantId)
                    .withContext("currentTenantId", currentTenantId);
        }

        // 检查店铺ID一致性
        if (contextShopId != null && currentShopId != null
                && !contextShopId.equals(currentShopId)) {
            log.warn("Cross-shop data access attempt: contextShopId={}, currentShopId={}, userId={}",
                    contextShopId, currentShopId, context.getUserId());
            return PolicyResult.deny(POLICY_NAME,
                    "无权访问其他店铺的数据")
                    .withContext("contextShopId", contextShopId)
                    .withContext("currentShopId", currentShopId);
        }

        // 检查资源级别的数据归属
        Long resourceTenantId = context.getLongParam("resourceTenantId");
        if (resourceTenantId != null && currentTenantId != null
                && !resourceTenantId.equals(currentTenantId)) {
            log.warn("Cross-tenant resource access attempt: resourceTenantId={}, currentTenantId={}, userId={}",
                    resourceTenantId, currentTenantId, context.getUserId());
            return PolicyResult.deny(POLICY_NAME,
                    "无权访问其他租户的资源")
                    .withContext("resourceTenantId", resourceTenantId)
                    .withContext("currentTenantId", currentTenantId);
        }

        Long resourceShopId = context.getLongParam("resourceShopId");
        if (resourceShopId != null && currentShopId != null
                && !resourceShopId.equals(currentShopId)) {
            log.warn("Cross-shop resource access attempt: resourceShopId={}, currentShopId={}, userId={}",
                    resourceShopId, currentShopId, context.getUserId());
            return PolicyResult.deny(POLICY_NAME,
                    "无权访问其他店铺的资源")
                    .withContext("resourceShopId", resourceShopId)
                    .withContext("currentShopId", currentShopId);
        }

        return PolicyResult.allow(POLICY_NAME);
    }
}
