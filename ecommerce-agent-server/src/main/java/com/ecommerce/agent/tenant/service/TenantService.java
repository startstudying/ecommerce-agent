package com.ecommerce.agent.tenant.service;

import com.ecommerce.agent.tenant.entity.Tenant;
import com.ecommerce.agent.tenant.usage.api.TrialStatusApi;

import java.util.Map;

/**
 * 租户服务接口
 */
public interface TenantService extends TrialStatusApi {

    /**
     * 根据ID获取租户
     */
    Tenant getById(Long id);

    /**
     * 根据编码获取租户
     */
    Tenant getByCode(String code);

    /**
     * 根据域名获取租户
     */
    Tenant getByDomain(String domain);

    /**
     * 创建租户
     */
    Tenant createTenant(Tenant tenant);

    /**
     * 更新租户
     */
    void updateTenant(Tenant tenant);

    /**
     * 检查租户是否有效
     */
    boolean isTenantValid(Long tenantId);

    /**
     * 创建试用商户
     * @param tenantName 商户名称
     * @param contactName 联系人
     * @param contactPhone 联系电话
     * @param contactEmail 联系邮箱
     * @return 新创建的试用租户
     */
    Tenant createTrialTenant(String tenantName, String contactName, String contactPhone, String contactEmail);

    /**
     * 检查试用状态，若过期则自动标记
     * @param tenantId 租户ID
     * @return 当前试用状态
     */
    String checkTrialStatus(Long tenantId);

    /**
     * 激活试用（设置7天试用期）
     * @param tenantId 租户ID
     */
    void activateTrial(Long tenantId);

    /**
     * 标记试用过期
     * @param tenantId 租户ID
     */
    void expireTrial(Long tenantId);

    /**
     * 获取试用状态详情（含剩余额度和到期倒计时）
     * @param tenantId 租户ID
     * @return 试用状态详情 Map
     */
    Map<String, Object> getTrialStatusDetail(Long tenantId);
}
