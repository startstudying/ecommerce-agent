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
 * 死信事件管理
 * 提供死信事件的查询、重试、删除功能
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxDeadLetterHandler {

    private final DomainEventOutboxMapper outboxMapper;

    /**
     * 列出所有死信事件（status=3）
     */
    public List<DomainEventOutbox> listDeadLetters(Long tenantId, int page, int size) {
        LambdaQueryWrapper<DomainEventOutbox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DomainEventOutbox::getStatus, 3);
        if (tenantId != null) {
            wrapper.eq(DomainEventOutbox::getTenantId, tenantId);
        }
        wrapper.orderByDesc(DomainEventOutbox::getCreatedAt);
        wrapper.last("LIMIT " + size + " OFFSET " + (page - 1) * size);
        return outboxMapper.selectList(wrapper);
    }

    /**
     * 获取死信事件详情
     */
    public DomainEventOutbox getDeadLetter(Long id) {
        DomainEventOutbox event = outboxMapper.selectById(id);
        if (event == null || event.getStatus() != 3) {
            return null;
        }
        return event;
    }

    /**
     * 重试死信事件：重置状态为待处理，清空重试计数
     */
    public boolean retryDeadLetter(Long id) {
        DomainEventOutbox event = outboxMapper.selectById(id);
        if (event == null || event.getStatus() != 3) {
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

        log.info("Dead letter event reset for retry: id={}, type={}", id, event.getEventType());
        return true;
    }

    /**
     * 删除死信事件
     */
    public boolean deleteDeadLetter(Long id) {
        DomainEventOutbox event = outboxMapper.selectById(id);
        if (event == null || event.getStatus() != 3) {
            return false;
        }
        outboxMapper.deleteById(id);
        log.info("Dead letter event deleted: id={}, type={}", id, event.getEventType());
        return true;
    }
}
