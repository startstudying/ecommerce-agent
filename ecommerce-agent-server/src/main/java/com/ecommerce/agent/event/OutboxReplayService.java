package com.ecommerce.agent.event;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.entity.DomainEventOutbox;
import com.ecommerce.agent.mapper.DomainEventOutboxMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 事件回放服务
 * 支持单事件回放、租户死信批量回放、按类型和时间范围回放
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxReplayService {

    private final DomainEventOutboxMapper outboxMapper;

    /**
     * 回放单个事件（重置为待处理状态）
     */
    public boolean replayEvent(Long id) {
        DomainEventOutbox event = outboxMapper.selectById(id);
        if (event == null) {
            return false;
        }

        DomainEventOutbox update = new DomainEventOutbox();
        update.setId(id);
        update.setStatus(0); // PENDING
        update.setRetryCount(0);
        update.setErrorMessage(null);
        update.setDeadLetterReason(null);
        update.setNextRetryAt(LocalDateTime.now());
        outboxMapper.updateById(update);

        log.info("Event replayed: id={}, type={}", id, event.getEventType());
        return true;
    }

    /**
     * 回放指定租户的所有死信事件
     *
     * @return 回放的事件数量
     */
    public int replayAllDeadLetters(Long tenantId) {
        LambdaQueryWrapper<DomainEventOutbox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DomainEventOutbox::getStatus, 3);
        if (tenantId != null) {
            wrapper.eq(DomainEventOutbox::getTenantId, tenantId);
        }

        List<DomainEventOutbox> events = outboxMapper.selectList(wrapper);
        int count = 0;
        for (DomainEventOutbox event : events) {
            DomainEventOutbox update = new DomainEventOutbox();
            update.setId(event.getId());
            update.setStatus(0);
            update.setRetryCount(0);
            update.setErrorMessage(null);
            update.setDeadLetterReason(null);
            update.setNextRetryAt(LocalDateTime.now());
            outboxMapper.updateById(update);
            count++;
        }

        log.info("Replayed {} dead letter events for tenant={}", count, tenantId);
        return count;
    }

    /**
     * 按事件类型和时间范围回放
     *
     * @return 回放的事件数量
     */
    public int replayByTypeAndDateRange(String eventType, LocalDateTime from, LocalDateTime to) {
        LambdaQueryWrapper<DomainEventOutbox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DomainEventOutbox::getEventType, eventType)
               .ge(DomainEventOutbox::getCreatedAt, from)
               .le(DomainEventOutbox::getCreatedAt, to)
               .in(DomainEventOutbox::getStatus, 2, 3); // FAILED or DEAD_LETTER

        List<DomainEventOutbox> events = outboxMapper.selectList(wrapper);
        int count = 0;
        for (DomainEventOutbox event : events) {
            DomainEventOutbox update = new DomainEventOutbox();
            update.setId(event.getId());
            update.setStatus(0);
            update.setRetryCount(0);
            update.setErrorMessage(null);
            update.setDeadLetterReason(null);
            update.setNextRetryAt(LocalDateTime.now());
            outboxMapper.updateById(update);
            count++;
        }

        log.info("Replayed {} events of type={} between {} and {}", count, eventType, from, to);
        return count;
    }
}
