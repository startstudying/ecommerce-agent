package com.ecommerce.agent.policy;

import com.ecommerce.agent.tenant.entity.Tenant;
import com.ecommerce.agent.tenant.mapper.TenantMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 租户隔离策略
 * 检查 tenantId 是否存在、是否过期、试用状态
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TenantPolicy implements Policy {

    /** 策略名称 */
    private static final String POLICY_NAME = "TenantPolicy";

    private final TenantMapper tenantMapper;

    @Override
    public String getName() {
        return POLICY_NAME;
    }

    @Override
    public int getOrder() {
        return 20;
    }

    @Override
    public PolicyResult evaluate(PolicyContext context) {
        Long tenantId = context.getTenantId();

        // 平台级操作跳过租户检查
        if (tenantId == null) {
            log.debug("No tenantId in context, skipping tenant check");
            return PolicyResult.allow(POLICY_NAME);
        }

        // 查询租户信息
        Tenant tenant = tenantMapper.selectById(tenantId);
        if (tenant == null) {
            log.warn("Tenant not found: {}", tenantId);
            return PolicyResult.deny(POLICY_NAME, "租户不存在");
        }

        // 检查租户是否被禁用
        if (tenant.getStatus() != null && tenant.getStatus() != 1) {
            log.warn("Tenant [{}] is disabled: status={}", tenantId, tenant.getStatus());
            return PolicyResult.deny(POLICY_NAME, "租户已被禁用");
        }

        // 检查是否已删除
        if (tenant.getDeleted() != null && tenant.getDeleted() == 1) {
            log.warn("Tenant [{}] has been deleted", tenantId);
            return PolicyResult.deny(POLICY_NAME, "租户已被删除");
        }

        // 检查套餐是否过期
        if (tenant.getPlanExpireAt() != null && tenant.getPlanExpireAt().isBefore(LocalDateTime.now())) {
            // 套餐过期，检查试用状态
            String trialStatus = tenant.getTrialStatus();
            if ("ACTIVE".equals(trialStatus)) {
                // 试用期内，检查试用是否过期
                if (tenant.getTrialEndAt() != null && tenant.getTrialEndAt().isBefore(LocalDateTime.now())) {
                    log.warn("Tenant [{}] trial expired: trialEndAt={}", tenantId, tenant.getTrialEndAt());
                    return PolicyResult.deny(POLICY_NAME, "试用已过期，请升级正式套餐");
                }
                // 试用期内允许
                return PolicyResult.allow(POLICY_NAME);
            }

            log.warn("Tenant [{}] plan expired: planExpireAt={}, trialStatus={}",
                    tenantId, tenant.getPlanExpireAt(), trialStatus);
            return PolicyResult.deny(POLICY_NAME, "套餐已过期，请续费");
        }

        return PolicyResult.allow(POLICY_NAME);
    }
}
