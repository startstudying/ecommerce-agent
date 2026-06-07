package com.ecommerce.agent.agent;

import com.ecommerce.agent.common.RedisKeyConstants;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 会话记忆服务
 */
@Slf4j
@Service
public class MemoryService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 会话消息保留数量
     */
    private static final int MAX_HISTORY_SIZE = 20;

    /**
     * 会话过期时间（小时）
     */
    private static final int SESSION_EXPIRE_HOURS = 24;

    /**
     * 添加消息到会话历史
     *
     * @param sessionId 会话ID
     * @param role      角色（user/assistant）
     * @param content   消息内容
     */
    public void addMessage(String sessionId, String role, String content) {
        String key = RedisKeyConstants.format(RedisKeyConstants.AGENT_SESSION_RECENT, sessionId);
        String message = role + ": " + content;

        try {
            // 使用列表存储消息历史
            redisTemplate.opsForList().leftPush(key, message);
            // 限制列表长度
            redisTemplate.opsForList().trim(key, 0, MAX_HISTORY_SIZE - 1);
            // 设置过期时间
            redisTemplate.expire(key, SESSION_EXPIRE_HOURS, TimeUnit.HOURS);
        } catch (Exception e) {
            log.error("添加会话消息失败, sessionId={}", sessionId, e);
        }
    }

    /**
     * 获取会话历史消息
     *
     * @param sessionId 会话ID
     * @param limit     获取数量
     * @return 消息列表
     */
    public List<Object> getMessages(String sessionId, int limit) {
        String key = RedisKeyConstants.format(RedisKeyConstants.AGENT_SESSION_RECENT, sessionId);
        try {
            return redisTemplate.opsForList().range(key, 0, limit - 1);
        } catch (Exception e) {
            log.error("获取会话消息失败, sessionId={}", sessionId, e);
            return List.of();
        }
    }

    /**
     * 获取会话历史消息（默认数量）
     *
     * @param sessionId 会话ID
     * @return 消息列表
     */
    public List<Object> getMessages(String sessionId) {
        return getMessages(sessionId, 10);
    }

    /**
     * 清除会话历史
     *
     * @param sessionId 会话ID
     */
    public void clearMessages(String sessionId) {
        String key = RedisKeyConstants.format(RedisKeyConstants.AGENT_SESSION_RECENT, sessionId);
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.error("清除会话消息失败, sessionId={}", sessionId, e);
        }
    }

    /**
     * 保存会话上下文
     *
     * @param sessionId 会话ID
     * @param context   上下文数据
     */
    public void saveContext(String sessionId, Object context) {
        String key = RedisKeyConstants.format(RedisKeyConstants.AGENT_SESSION_CONTEXT, sessionId);
        try {
            redisTemplate.opsForValue().set(key, context, SESSION_EXPIRE_HOURS, TimeUnit.HOURS);
        } catch (Exception e) {
            log.error("保存会话上下文失败, sessionId={}", sessionId, e);
        }
    }

    /**
     * 获取会话上下文
     *
     * @param sessionId 会话ID
     * @return 上下文数据
     */
    public Object getContext(String sessionId) {
        String key = RedisKeyConstants.format(RedisKeyConstants.AGENT_SESSION_CONTEXT, sessionId);
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("获取会话上下文失败, sessionId={}", sessionId, e);
            return null;
        }
    }

    /**
     * 将会话添加到用户会话列表
     *
     * @param userId    用户ID
     * @param sessionId 会话ID
     */
    public void addUserSession(Long userId, String sessionId) {
        String key = RedisKeyConstants.format(RedisKeyConstants.AGENT_USER_SESSIONS, userId);
        try {
            redisTemplate.opsForSet().add(key, sessionId);
            redisTemplate.expire(key, SESSION_EXPIRE_HOURS, TimeUnit.HOURS);
        } catch (Exception e) {
            log.error("添加用户会话失败, userId={}, sessionId={}", userId, sessionId, e);
        }
    }
}
