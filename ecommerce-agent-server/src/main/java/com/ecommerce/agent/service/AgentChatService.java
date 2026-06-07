package com.ecommerce.agent.service;

import com.ecommerce.agent.dto.response.AgentChatResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

/**
 * Agent聊天服务接口
 */
public interface AgentChatService {

    /**
     * 同步聊天
     */
    AgentChatResponse chat(Long userId, String sessionId, String message);

    /**
     * 流式聊天（SSE）
     */
    SseEmitter chatStream(Long userId, String sessionId, String message);

    /**
     * 创建会话
     */
    String createSession(Long userId, String title);

    /**
     * 获取用户会话列表
     */
    List<Map<String, Object>> getUserSessions(Long userId);

    /**
     * 获取会话消息
     */
    List<Map<String, Object>> getSessionMessages(Long userId, String sessionId, int limit);

    /**
     * 删除会话
     */
    void deleteSession(Long userId, String sessionId);

    /**
     * 确认高风险操作
     */
    Object confirmAction(Long userId, String actionType, String actionId);
}
