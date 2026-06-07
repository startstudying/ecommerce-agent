package com.ecommerce.agent.event;

import com.ecommerce.agent.entity.EventConsumerLog;
import com.ecommerce.agent.mapper.EventConsumerLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 事件消费审计日志服务
 * 记录每次事件消费尝试的详细信息
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventConsumerLogService {

    private final EventConsumerLogMapper consumerLogMapper;

    /**
     * 记录事件消费日志
     */
    public void log(Long eventId, String eventType, String handlerName,
                    boolean success, String errorMessage, long latencyMs) {
        EventConsumerLog entry = new EventConsumerLog();
        entry.setEventId(eventId);
        entry.setEventType(eventType);
        entry.setHandlerName(handlerName);
        entry.setSuccess(success ? 1 : 0);
        entry.setErrorMessage(errorMessage);
        entry.setLatencyMs((int) latencyMs);
        entry.setConsumedAt(LocalDateTime.now());
        consumerLogMapper.insert(entry);
    }
}
