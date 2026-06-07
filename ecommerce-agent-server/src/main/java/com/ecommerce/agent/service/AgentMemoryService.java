package com.ecommerce.agent.service;

import com.ecommerce.agent.entity.AgentMemory;
import com.ecommerce.agent.entity.AgentMessage;

import java.util.List;

/**
 * Agent记忆服务接口
 */
public interface AgentMemoryService {

    /**
     * 获取会话最近消息
     */
    List<AgentMessage> getRecentMessages(Long sessionId, int limit);

    /**
     * 保存消息
     */
    void saveMessage(AgentMessage message);

    /**
     * 获取用户长期记忆
     */
    List<AgentMemory> getUserMemories(Long userId, String memoryType);

    /**
     * 保存用户记忆
     */
    void saveMemory(AgentMemory memory);

    /**
     * 对话摘要（长对话压缩）
     */
    String summarizeConversation(Long sessionId);

    /**
     * 获取或创建会话
     */
    Long getOrCreateSession(Long userId, String title);

    /**
     * 保存会话标题
     */
    void updateSessionTitle(Long sessionId, String title);
}
