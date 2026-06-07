package com.ecommerce.agent.ai.gateway.trace;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.ai.gateway.trace.api.ToolCallLogQueryApi;
import com.ecommerce.agent.entity.AgentToolLog;
import com.ecommerce.agent.mapper.AgentToolLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 工具调用日志只读查询服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ToolCallLogQueryService implements ToolCallLogQueryApi {

    private final AgentToolLogMapper toolLogMapper;

    /**
     * 查询会话中第一条有效工具调用
     */
    public AgentToolLog findFirstToolBySessionId(Long sessionId) {
        return toolLogMapper.selectOne(
                new LambdaQueryWrapper<AgentToolLog>()
                        .eq(AgentToolLog::getSessionId, sessionId)
                        .isNotNull(AgentToolLog::getToolName)
                        .orderByAsc(AgentToolLog::getId)
                        .last("LIMIT 1")
        );
    }

    /**
     * 统计指定租户（可选店铺）的工具调用总数
     */
    public Long countByTenantId(Long tenantId, Long shopId) {
        return toolLogMapper.selectCount(
                new LambdaQueryWrapper<AgentToolLog>()
                        .eq(AgentToolLog::getTenantId, tenantId)
                        .eq(shopId != null, AgentToolLog::getShopId, shopId)
        );
    }

    /**
     * 统计指定租户+店铺的失败工具调用数
     */
    public Long countFailedByTenantId(Long tenantId, Long shopId) {
        return toolLogMapper.selectCount(
                new LambdaQueryWrapper<AgentToolLog>()
                        .eq(AgentToolLog::getTenantId, tenantId)
                        .eq(shopId != null, AgentToolLog::getShopId, shopId)
                        .eq(AgentToolLog::getSuccess, false)
        );
    }
}
