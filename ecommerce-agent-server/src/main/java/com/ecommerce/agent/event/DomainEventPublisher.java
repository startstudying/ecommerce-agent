package com.ecommerce.agent.event;

import com.ecommerce.agent.entity.DomainEventOutbox;
import com.ecommerce.agent.mapper.DomainEventOutboxMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * 领域事件发布器
 * 同时通过 Spring ApplicationEvent（同步进程内）和 Outbox 表（异步可靠）发布事件
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DomainEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;
    private final DomainEventOutboxMapper outboxMapper;
    private final ObjectMapper objectMapper;

    /**
     * 发布领域事件
     * 1. 写入 outbox 表（保证可靠投递）
     * 2. 发布 Spring 应用事件（同步进程内通知）
     */
    public void publish(DomainEvent event) {
        // 写入 outbox 表
        try {
            DomainEventOutbox outbox = new DomainEventOutbox();
            outbox.setEventType(event.getEventType());
            outbox.setAggregateType(event.getAggregateType());
            outbox.setAggregateId(event.getAggregateId());
            outbox.setPayload(objectMapper.writeValueAsString(event.getPayload()));
            outbox.setStatus(0); // 待处理
            outbox.setRetryCount(0);
            outbox.setMaxRetries(3);
            outbox.setTenantId(event.getTenantId());
            outbox.setShopId(event.getShopId());
            outbox.setEventSchemaVersion(event.getSchemaVersion());
            outboxMapper.insert(outbox);
            log.info("Event written to outbox: type={}, aggregateId={}, schemaVersion={}",
                    event.getEventType(), event.getAggregateId(), event.getSchemaVersion());
        } catch (Exception e) {
            log.error("Failed to write event to outbox: type={}", event.getEventType(), e);
        }

        // 同步发布 Spring 应用事件
        try {
            applicationEventPublisher.publishEvent(event);
            log.info("Spring event published: type={}", event.getEventType());
        } catch (Exception e) {
            log.error("Failed to publish Spring event: type={}", event.getEventType(), e);
        }
    }
}
