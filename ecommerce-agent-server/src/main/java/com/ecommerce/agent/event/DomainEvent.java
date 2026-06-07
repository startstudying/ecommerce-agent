package com.ecommerce.agent.event;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 领域事件基类
 */
@Data
public abstract class DomainEvent {

    private String eventType;
    private String aggregateType;
    private String aggregateId;
    private Long tenantId;
    private Long shopId;
    private LocalDateTime occurredAt = LocalDateTime.now();

    /**
     * 事件 schema 版本号，从 1 开始。
     * 当 payload 结构发生破坏性变更时递增。
     */
    private int schemaVersion = 1;

    /**
     * 获取事件数据，子类实现
     */
    public abstract Object getPayload();
}
