package com.ecommerce.agent.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Outbox 事件处理器注册表
 * 自动收集所有 OutboxEventHandler 实现，按 eventType 索引
 */
@Slf4j
@Component
public class OutboxEventRegistry {

    private final Map<String, OutboxEventHandler> handlerMap;

    public OutboxEventRegistry(List<OutboxEventHandler> handlers) {
        this.handlerMap = handlers.stream()
                .collect(Collectors.toMap(OutboxEventHandler::getEventType, Function.identity()));
        log.info("Registered {} outbox event handlers: {}", handlerMap.size(), handlerMap.keySet());
    }

    /**
     * 根据事件类型获取处理器
     *
     * @return 对应的 handler，未注册则返回 null
     */
    public OutboxEventHandler getHandler(String eventType) {
        return handlerMap.get(eventType);
    }
}
