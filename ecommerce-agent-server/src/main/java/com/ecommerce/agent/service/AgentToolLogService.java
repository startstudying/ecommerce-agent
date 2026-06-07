package com.ecommerce.agent.service;

import com.ecommerce.agent.entity.AgentToolLog;

import java.util.List;

/**
 * Agent工具调用日志服务
 */
public interface AgentToolLogService {

    /**
     * 保存工具调用日志
     */
    void save(AgentToolLog log);

    /**
     * 记录工具调用
     */
    void logToolCall(AgentToolLog log);

    /**
     * 获取会话工具日志
     */
    List<AgentToolLog> getSessionToolLogs(Long sessionId);

    /**
     * 获取用户工具日志
     */
    List<AgentToolLog> getUserToolLogs(Long userId, int limit);
}
