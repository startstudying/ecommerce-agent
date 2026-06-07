package com.ecommerce.agent.tenant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.agent.tenant.entity.TenantUser;
import com.ecommerce.agent.tenant.mapper.TenantUserMapper;
import com.ecommerce.agent.tenant.service.TenantUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 租户用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TenantUserServiceImpl extends ServiceImpl<TenantUserMapper, TenantUser> implements TenantUserService {

    @Override
    public TenantUser getDefaultTenantUser(Long userId) {
        return baseMapper.selectDefaultByUserId(userId);
    }

    @Override
    public void addStaff(Long tenantId, Long userId, String role) {
        // 检查是否已存在
        TenantUser existing = baseMapper.selectByUserAndTenant(userId, tenantId);
        if (existing != null) {
            log.warn("User {} is already staff of tenant {}", userId, tenantId);
            return;
        }

        TenantUser tenantUser = new TenantUser();
        tenantUser.setTenantId(tenantId);
        tenantUser.setUserId(userId);
        tenantUser.setRole(role);
        tenantUser.setStatus(1);

        save(tenantUser);
        log.info("Added staff: userId={}, tenantId={}, role={}", userId, tenantId, role);
    }

    @Override
    public void removeStaff(Long tenantId, Long userId) {
        TenantUser tenantUser = baseMapper.selectByUserAndTenant(userId, tenantId);
        if (tenantUser != null) {
            tenantUser.setStatus(0);
            updateById(tenantUser);
            log.info("Removed staff: userId={}, tenantId={}", userId, tenantId);
        }
    }

    @Override
    public List<TenantUser> getStaffList(Long tenantId) {
        return baseMapper.selectByTenantId(tenantId);
    }

    @Override
    public int countStaff(Long tenantId) {
        return baseMapper.countByTenantId(tenantId);
    }

    @Override
    public boolean hasTenantAccess(Long userId, Long tenantId) {
        TenantUser tenantUser = baseMapper.selectByUserAndTenant(userId, tenantId);
        return tenantUser != null && tenantUser.getStatus() == 1;
    }

    @Override
    public String getUserRole(Long userId, Long tenantId) {
        TenantUser tenantUser = baseMapper.selectByUserAndTenant(userId, tenantId);
        return tenantUser != null ? tenantUser.getRole() : null;
    }

    @Override
    public boolean hasShopAccess(Long userId, Long tenantId, Long shopId) {
        TenantUser tenantUser = baseMapper.selectByUserAndTenantAndShop(userId, tenantId, shopId);
        return tenantUser != null && tenantUser.getStatus() == 1;
    }
}
