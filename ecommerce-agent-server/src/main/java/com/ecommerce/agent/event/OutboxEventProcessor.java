package com.ecommerce.agent.event;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.entity.DomainEventOutbox;
import com.ecommerce.agent.mapper.DomainEventOutboxMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Outbox 事件处理器
 * 定时轮询待处理事件，通过注册的 handler 实际派发事件
 * 支持指数退避重试和死信机制
 */
@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class OutboxEventProcessor {

    private static final int BASE_BACKOFF_SECONDS = 30;

    private final DomainEventOutboxMapper outboxMapper;
    private final OutboxEventRegistry eventRegistry;
    private final EventConsumerLogService consumerLogService;

    @Value("${outbox.max-retries:5}")
    private int maxRetries;

    /**
     * 每 30 秒处理一次待处理事件
     */
    @Scheduled(fixedDelay = 30000)
    public void processPendingEvents() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<DomainEventOutbox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DomainEventOutbox::getStatus, 0)
               .and(w -> w.isNull(DomainEventOutbox::getNextRetryAt)
                         .or()
                         .le(DomainEventOutbox::getNextRetryAt, now))
               .orderByAsc(DomainEventOutbox::getCreatedAt)
               .last("LIMIT 50");

        List<DomainEventOutbox> events = outboxMapper.selectList(wrapper);
        if (events.isEmpty()) {
            return;
        }

        log.info("Processing {} pending outbox events", events.size());

        for (DomainEventOutbox event : events) {
            processEvent(event);
        }
    }

    /**
     * 每 5 分钟重试一次因暂时失败而等待重试的事件
     */
    @Scheduled(fixedDelay = 300000)
    public void retryFailedEvents() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<DomainEventOutbox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DomainEventOutbox::getStatus, 0)
               .le(DomainEventOutbox::getNextRetryAt, now)
               .lt(DomainEventOutbox::getRetryCount, maxRetries)
               .orderByAsc(DomainEventOutbox::getNextRetryAt)
               .last("LIMIT 20");

        List<DomainEventOutbox> events = outboxMapper.selectList(wrapper);
        if (events.isEmpty()) {
            return;
        }

        log.info("Retrying {} failed outbox events", events.size());

        for (DomainEventOutbox event : events) {
            processEvent(event);
        }
    }

    /**
     * 每小时清理已处理超过 7 天的事件
     */
    @Scheduled(fixedDelay = 3600000)
    public void cleanProcessedEvents() {
        LocalDateTime threshold = LocalDateTime.now().minusDays(7);
        LambdaQueryWrapper<DomainEventOutbox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DomainEventOutbox::getStatus, 1)
               .lt(DomainEventOutbox::getProcessedAt, threshold);

        List<DomainEventOutbox> events = outboxMapper.selectList(wrapper);
        if (events.isEmpty()) {
            return;
        }

        List<Long> ids = events.stream().map(DomainEventOutbox::getId).toList();
        outboxMapper.deleteBatchIds(ids);
        log.info("Cleaned {} processed outbox events older than 7 days", ids.size());
    }

    /**
     * 处理单个事件：查找 handler 并派发
     */
    private void processEvent(DomainEventOutbox event) {
        String eventType = event.getEventType();
        OutboxEventHandler handler = eventRegistry.getHandler(eventType);

        if (handler == null) {
            // 无注册处理器，标记为死信
            markAsDeadLetter(event, "No handler registered for event type: " + eventType);
            return;
        }

        long startTime = System.currentTimeMillis();
        try {
            handler.handle(event.getPayload());

            long latencyMs = System.currentTimeMillis() - startTime;
            consumerLogService.log(event.getId(), eventType, handler.getClass().getSimpleName(),
                    true, null, latencyMs);

            // 成功：标记为已处理
            DomainEventOutbox update = new DomainEventOutbox();
            update.setId(event.getId());
            update.setStatus(1); // PROCESSED
            update.setProcessedAt(LocalDateTime.now());
            outboxMapper.updateById(update);

            log.info("Outbox event processed: id={}, type={}, latency={}ms", event.getId(), eventType, latencyMs);
        } catch (Exception e) {
            long latencyMs = System.currentTimeMillis() - startTime;
            String errorMsg = e.getMessage() != null
                    ? e.getMessage().substring(0, Math.min(e.getMessage().length(), 500))
                    : "unknown error";

            consumerLogService.log(event.getId(), eventType, handler.getClass().getSimpleName(),
                    false, errorMsg, latencyMs);

            int newRetryCount = event.getRetryCount() + 1;

            if (newRetryCount >= maxRetries) {
                markAsDeadLetter(event, "Max retries (" + maxRetries + ") exceeded: " + errorMsg);
            } else {
                // 指数退避：nextRetryAt = now + 30s * 2^retryCount
                int backoffSeconds = BASE_BACKOFF_SECONDS * (1 << newRetryCount);
                LocalDateTime nextRetryAt = LocalDateTime.now().plusSeconds(backoffSeconds);

                DomainEventOutbox update = new DomainEventOutbox();
                update.setId(event.getId());
                update.setRetryCount(newRetryCount);
                update.setErrorMessage(errorMsg);
                update.setNextRetryAt(nextRetryAt);
                outboxMapper.updateById(update);

                log.warn("Outbox event failed, will retry at {}: id={}, type={}, retryCount={}",
                        nextRetryAt, event.getId(), eventType, newRetryCount);
            }
        }
    }

    /**
     * 标记事件为死信
     */
    private void markAsDeadLetter(DomainEventOutbox event, String reason) {
        DomainEventOutbox update = new DomainEventOutbox();
        update.setId(event.getId());
        update.setStatus(3); // DEAD_LETTER
        update.setProcessedAt(LocalDateTime.now());
        update.setDeadLetterReason(reason.substring(0, Math.min(reason.length(), 500)));
        outboxMapper.updateById(update);

        log.warn("Outbox event moved to dead letter: id={}, type={}, reason={}", event.getId(), event.getEventType(), reason);
    }
}
