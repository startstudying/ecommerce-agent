package com.ecommerce.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ecommerce.agent.common.RedisKeyConstants;
import com.ecommerce.agent.entity.AgentMemory;
import com.ecommerce.agent.entity.AgentMessage;
import com.ecommerce.agent.entity.AgentSession;
import com.ecommerce.agent.mapper.AgentMemoryMapper;
import com.ecommerce.agent.mapper.AgentMessageMapper;
import com.ecommerce.agent.mapper.AgentSessionMapper;
import com.ecommerce.agent.service.AgentMemoryService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Agent记忆服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentMemoryServiceImpl implements AgentMemoryService {

    private final AgentSessionMapper sessionMapper;
    private final AgentMessageMapper messageMapper;
    private final AgentMemoryMapper memoryMapper;
    private final StringRedisTemplate redisTemplate;

    @Override
    public List<AgentMessage> getRecentMessages(Long sessionId, int limit) {
        LambdaQueryWrapper<AgentMessage> wrapper = new LambdaQueryWrapper<AgentMessage>()
                .eq(AgentMessage::getSessionId, sessionId)
                .orderByDesc(AgentMessage::getCreatedAt)
                .last("LIMIT " + limit);
        applyTenantFilter(wrapper);
        return messageMapper.selectList(wrapper);
    }

    @Override
    public void saveMessage(AgentMessage message) {
        message.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(message);
    }

    @Override
    public List<AgentMemory> getUserMemories(Long userId, String memoryType) {
        LambdaQueryWrapper<AgentMemory> wrapper = new LambdaQueryWrapper<AgentMemory>();
        wrapper.eq(AgentMemory::getUserId, userId);
        if (memoryType != null && !memoryType.isEmpty()) {
            wrapper.eq(AgentMemory::getMemoryType, memoryType);
        }
        wrapper.orderByDesc(AgentMemory::getCreatedAt);
        applyTenantFilterToMemory(wrapper);
        return memoryMapper.selectList(wrapper);
    }

    @Override
    public void saveMemory(AgentMemory memory) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        memory.setTenantId(tenantId);
        memory.setShopId(shopId);

        // 检查是否已存在相同类型的记忆
        LambdaQueryWrapper<AgentMemory> wrapper = new LambdaQueryWrapper<AgentMemory>()
                .eq(AgentMemory::getUserId, memory.getUserId())
                .eq(AgentMemory::getMemoryType, memory.getMemoryType())
                .eq(AgentMemory::getMemoryKey, memory.getMemoryKey());
        applyTenantFilterToMemory(wrapper);
        AgentMemory existMemory = memoryMapper.selectOne(wrapper);

        memory.setUpdatedAt(LocalDateTime.now());
        if (existMemory != null) {
            memory.setId(existMemory.getId());
            memoryMapper.updateById(memory);
        } else {
            memory.setCreatedAt(LocalDateTime.now());
            memoryMapper.insert(memory);
        }
    }

    @Override
    public String summarizeConversation(Long sessionId) {
        // TODO: 调用LLM进行对话摘要
        // 目前简单返回最近对话的统计
        LambdaQueryWrapper<AgentMessage> wrapper = new LambdaQueryWrapper<AgentMessage>()
                .eq(AgentMessage::getSessionId, sessionId);
        applyTenantFilter(wrapper);
        long count = messageMapper.selectCount(wrapper);
        return String.format("会话包含 %d 条消息", count);
    }

    @Override
    public Long getOrCreateSession(Long userId, String title) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        // 查找活跃会话
        LambdaQueryWrapper<AgentSession> wrapper = new LambdaQueryWrapper<AgentSession>()
                .eq(AgentSession::getUserId, userId)
                .eq(AgentSession::getStatus, "ACTIVE")
                .orderByDesc(AgentSession::getCreatedAt);
        applyTenantFilterToSession(wrapper);
        List<AgentSession> activeSessions = sessionMapper.selectList(wrapper);

        if (!activeSessions.isEmpty()) {
            return activeSessions.get(0).getId();
        }

        // 创建新会话
        AgentSession session = new AgentSession();
        session.setTenantId(tenantId);
        session.setShopId(shopId);
        session.setSessionNo(UUID.randomUUID().toString().replace("-", ""));
        session.setUserId(userId);
        session.setTitle(title != null ? title : "新会话");
        session.setStatus("ACTIVE");
        session.setSource("WEB");
        session.setCreatedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());
        sessionMapper.insert(session);

        return session.getId();
    }

    @Override
    public void updateSessionTitle(Long sessionId, String title) {
        AgentSession session = new AgentSession();
        session.setId(sessionId);
        session.setTitle(title);
        session.setUpdatedAt(LocalDateTime.now());
        sessionMapper.updateById(session);
    }

    /**
     * 应用租户过滤条件到查询wrapper
     */
    private void applyTenantFilter(LambdaQueryWrapper<AgentMessage> wrapper) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId != null) {
            wrapper.eq(AgentMessage::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(AgentMessage::getShopId, shopId);
        }
    }

    private void applyTenantFilterToMemory(LambdaQueryWrapper<AgentMemory> wrapper) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId != null) {
            wrapper.eq(AgentMemory::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(AgentMemory::getShopId, shopId);
        }
    }

    private void applyTenantFilterToSession(LambdaQueryWrapper<AgentSession> wrapper) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId != null) {
            wrapper.eq(AgentSession::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(AgentSession::getShopId, shopId);
        }
    }
}
