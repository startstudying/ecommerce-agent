package com.ecommerce.agent.event;

/**
 * Outbox 事件处理器接口
 * 每个事件类型对应一个 handler 实现
 */
public interface OutboxEventHandler {

    /**
     * 获取该处理器处理的事件类型
     */
    String getEventType();

    /**
     * 处理事件
     *
     * @param payload 事件 payload（JSON 字符串）
     */
    void handle(String payload) throws Exception;
}
