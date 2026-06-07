package com.ecommerce.agent.tenant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.agent.tenant.usage.api.UsageApi;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.tenant.entity.Tenant;
import com.ecommerce.agent.tenant.mapper.TenantMapper;
import com.ecommerce.agent.tenant.service.TenantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 租户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TenantServiceImpl extends ServiceImpl<TenantMapper, Tenant> implements TenantService {

    private final UsageApi usageApi;

    /** 试用天数 */
    private static final int TRIAL_DAYS = 7;
    /** 试用每日会话限制 */
    private static final int TRIAL_DAILY_SESSIONS = 50;
    /** 试用每日 Token 限制 */
    private static final int TRIAL_DAILY_TOKENS = 100_000;
    /** 试用商品数量限制 */
    private static final int TRIAL_MAX_PRODUCTS = 100;
    /** 试用知识库条目限制 */
    private static final int TRIAL_MAX_KNOWLEDGE = 200;

    @Override
    public Tenant getById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public Tenant getByCode(String code) {
        return baseMapper.selectByCode(code);
    }

    @Override
    public Tenant getByDomain(String domain) {
        return baseMapper.selectByDomain(domain);
    }

    @Override
    public Tenant createTenant(Tenant tenant) {
        // 检查编码是否已存在
        Tenant existing = getByCode(tenant.getTenantCode());
        if (existing != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "租户编码已存在");
        }

        // 生成API Key
        tenant.setApiKey(generateApiKey());
        tenant.setStatus(1); // 启用
        tenant.setIsPlatform(0); // 非平台租户
        tenant.setCreatedAt(LocalDateTime.now());
        tenant.setUpdatedAt(LocalDateTime.now());

        save(tenant);
        log.info("Created tenant: code={}, name={}", tenant.getTenantCode(), tenant.getTenantName());

        return tenant;
    }

    @Override
    public void updateTenant(Tenant tenant) {
        tenant.setUpdatedAt(LocalDateTime.now());
        updateById(tenant);
    }

    @Override
    public boolean isTenantValid(Long tenantId) {
        Tenant tenant = getById(tenantId);
        if (tenant == null || tenant.getDeleted() == 1) {
            return false;
        }
        if (tenant.getStatus() != 1) {
            return false;
        }
        if (tenant.getPlanExpireAt() != null && tenant.getPlanExpireAt().isBefore(LocalDateTime.now())) {
            return false;
        }
        return true;
    }

    @Override
    public Tenant createTrialTenant(String tenantName, String contactName, String contactPhone, String contactEmail) {
        Tenant tenant = new Tenant();
        tenant.setTenantCode(generateTrialCode());
        tenant.setTenantName(tenantName);
        tenant.setTenantType(1); // 普通商户
        tenant.setContactName(contactName);
        tenant.setContactPhone(contactPhone);
        tenant.setContactEmail(contactEmail);
        tenant.setTrialStatus("NOT_STARTED");
        tenant.setTrialPlan("BASIC");

        Tenant created = createTenant(tenant);
        activateTrial(created.getId());
        return getById(created.getId());
    }

    @Override
    public String checkTrialStatus(Long tenantId) {
        Tenant tenant = getById(tenantId);
        if (tenant == null) {
            throw new BusinessException(ErrorCode.TENANT_NOT_FOUND);
        }
        if (!"ACTIVE".equals(tenant.getTrialStatus())) {
            return tenant.getTrialStatus();
        }
        // 检查是否过期
        if (tenant.getTrialEndAt() != null && tenant.getTrialEndAt().isBefore(LocalDateTime.now())) {
            expireTrial(tenantId);
            return "EXPIRED";
        }
        return "ACTIVE";
    }

    @Override
    public void activateTrial(Long tenantId) {
        Tenant tenant = getById(tenantId);
        if (tenant == null) {
            throw new BusinessException(ErrorCode.TENANT_NOT_FOUND);
        }
        if ("ACTIVE".equals(tenant.getTrialStatus())) {
            throw new BusinessException(ErrorCode.TRIAL_ACTIVE, "试用已激活，无需重复操作");
        }
        if ("CONVERTED".equals(tenant.getTrialStatus())) {
            throw new BusinessException(ErrorCode.TRIAL_ALREADY_EXISTS, "已是正式用户，无法再激活试用");
        }

        LocalDateTime now = LocalDateTime.now();
        tenant.setTrialStatus("ACTIVE");
        tenant.setTrialStartAt(now);
        tenant.setTrialEndAt(now.plusDays(TRIAL_DAYS));
        tenant.setTrialPlan("BASIC");
        updateTenant(tenant);

        log.info("Trial activated for tenant={}, trialEndAt={}", tenantId, tenant.getTrialEndAt());
    }

    @Override
    public void expireTrial(Long tenantId) {
        Tenant tenant = getById(tenantId);
        if (tenant == null) {
            return;
        }
        if ("EXPIRED".equals(tenant.getTrialStatus())) {
            return;
        }
        tenant.setTrialStatus("EXPIRED");
        updateTenant(tenant);
        log.info("Trial expired for tenant={}", tenantId);
    }

    @Override
    public Map<String, Object> getTrialStatusDetail(Long tenantId) {
        Tenant tenant = getById(tenantId);
        if (tenant == null) {
            throw new BusinessException(ErrorCode.TENANT_NOT_FOUND);
        }

        Map<String, Object> detail = new HashMap<>();
        detail.put("trialStatus", tenant.getTrialStatus() != null ? tenant.getTrialStatus() : "NOT_STARTED");
        detail.put("trialPlan", tenant.getTrialPlan() != null ? tenant.getTrialPlan() : "BASIC");
        detail.put("trialStartAt", tenant.getTrialStartAt());
        detail.put("trialEndAt", tenant.getTrialEndAt());

        // 计算剩余天数
        if ("ACTIVE".equals(tenant.getTrialStatus()) && tenant.getTrialEndAt() != null) {
            long daysRemaining = Duration.between(LocalDateTime.now(), tenant.getTrialEndAt()).toDays();
            detail.put("daysRemaining", Math.max(0, daysRemaining));
        } else if ("EXPIRED".equals(tenant.getTrialStatus())) {
            detail.put("daysRemaining", 0);
        } else {
            detail.put("daysRemaining", TRIAL_DAYS);
        }

        // 试用限制
        detail.put("dailySessionLimit", TRIAL_DAILY_SESSIONS);
        detail.put("dailyTokenLimit", TRIAL_DAILY_TOKENS);
        detail.put("maxProducts", TRIAL_MAX_PRODUCTS);
        detail.put("maxKnowledge", TRIAL_MAX_KNOWLEDGE);
        detail.put("trialDays", TRIAL_DAYS);

        // 当日已用量
        if ("ACTIVE".equals(tenant.getTrialStatus())) {
            try {
                int todaySessions = usageApi.getCurrentMonthAgentChats(tenantId);
                detail.put("todaySessions", todaySessions);
                detail.put("remainingSessions", Math.max(0, TRIAL_DAILY_SESSIONS - todaySessions));
            } catch (Exception e) {
                detail.put("todaySessions", 0);
                detail.put("remainingSessions", TRIAL_DAILY_SESSIONS);
            }
        }

        return detail;
    }

    /**
     * 生成试用商户编码
     */
    private String generateTrialCode() {
        return "TRIAL_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    /**
     * 生成API Key
     */
    private String generateApiKey() {
        return "ak_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 24);
    }

    // --- TrialStatusApi implementation ---

    @Override
    public String getTrialStatus(Long tenantId) {
        Tenant tenant = getById(tenantId);
        return tenant != null ? tenant.getTrialStatus() : null;
    }

    @Override
    public LocalDateTime getTrialEndAt(Long tenantId) {
        Tenant tenant = getById(tenantId);
        return tenant != null ? tenant.getTrialEndAt() : null;
    }
}
