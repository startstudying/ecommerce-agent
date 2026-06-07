package com.ecommerce.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.entity.AgentToolLog;
import com.ecommerce.agent.mapper.AgentToolLogMapper;
import com.ecommerce.agent.service.AgentToolLogService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 工具调用日志服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentToolLogServiceImpl implements AgentToolLogService {

    private final AgentToolLogMapper toolLogMapper;

    @Override
    public void save(AgentToolLog toolLog) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        toolLog.setTenantId(tenantId);
        toolLog.setShopId(shopId);
        toolLogMapper.insert(toolLog);
    }

    @Override
    public void logToolCall(AgentToolLog toolLog) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        toolLog.setTenantId(tenantId);
        toolLog.setShopId(shopId);
        toolLogMapper.insert(toolLog);
    }

    @Override
    public List<AgentToolLog> getSessionToolLogs(Long sessionId) {
        LambdaQueryWrapper<AgentToolLog> wrapper = new LambdaQueryWrapper<AgentToolLog>()
                .eq(AgentToolLog::getSessionId, sessionId)
                .orderByDesc(AgentToolLog::getCreatedAt);
        applyTenantFilter(wrapper);
        return toolLogMapper.selectList(wrapper);
    }

    @Override
    public List<AgentToolLog> getUserToolLogs(Long userId, int limit) {
        LambdaQueryWrapper<AgentToolLog> wrapper = new LambdaQueryWrapper<AgentToolLog>()
                .eq(AgentToolLog::getUserId, userId)
                .orderByDesc(AgentToolLog::getCreatedAt)
                .last("LIMIT " + limit);
        applyTenantFilter(wrapper);
        return toolLogMapper.selectList(wrapper);
    }

    /**
     * 应用租户过滤条件到查询wrapper
     */
    private void applyTenantFilter(LambdaQueryWrapper<AgentToolLog> wrapper) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId != null) {
            wrapper.eq(AgentToolLog::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(AgentToolLog::getShopId, shopId);
        }
    }
}
