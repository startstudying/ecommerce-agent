package com.ecommerce.agent.event;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.entity.DomainEventOutbox;
import com.ecommerce.agent.mapper.DomainEventOutboxMapper;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Outbox 管理 API
 * 提供死信事件管理、事件回放、统计信息
 */
@RestController
@RequestMapping("/api/admin/outbox")
@RequiredArgsConstructor
public class OutboxController {

    private final OutboxDeadLetterHandler deadLetterHandler;
    private final OutboxReplayService replayService;
    private final DomainEventOutboxMapper outboxMapper;

    /**
     * 列出死信事件
     */
    @GetMapping("/dead-letters")
    public Result<List<DomainEventOutbox>> listDeadLetters(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }
        Long tenantId = TenantContextHolder.getTenantId();
        List<DomainEventOutbox> list = deadLetterHandler.listDeadLetters(tenantId, page, size);
        return Result.ok(list);
    }

    /**
     * 重试死信事件
     */
    @PostMapping("/dead-letters/{id}/retry")
    public Result<Boolean> retryDeadLetter(@PathVariable Long id) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }
        boolean success = deadLetterHandler.retryDeadLetter(id);
        return success ? Result.ok(true) : Result.error("事件不存在或非死信状态");
    }

    /**
     * 批量回放事件
     */
    @PostMapping("/replay")
    public Result<Integer> replay(@RequestBody ReplayRequest request) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }

        int count;
        if (request.getEventId() != null) {
            boolean success = replayService.replayEvent(request.getEventId());
            count = success ? 1 : 0;
        } else if (request.getEventType() != null && request.getFrom() != null && request.getTo() != null) {
            count = replayService.replayByTypeAndDateRange(request.getEventType(), request.getFrom(), request.getTo());
        } else {
            Long tenantId = TenantContextHolder.getTenantId();
            count = replayService.replayAllDeadLetters(tenantId);
        }
        return Result.ok(count);
    }

    /**
     * 事件统计信息
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("pending", countByStatus(0));
        stats.put("processed", countByStatus(1));
        stats.put("failed", countByStatus(2));
        stats.put("deadLetter", countByStatus(3));
        return Result.ok(stats);
    }

    private long countByStatus(int status) {
        LambdaQueryWrapper<DomainEventOutbox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DomainEventOutbox::getStatus, status);
        return outboxMapper.selectCount(wrapper);
    }

    /**
     * 回放请求体
     */
    public static class ReplayRequest {
        private Long eventId;
        private String eventType;
        private LocalDateTime from;
        private LocalDateTime to;

        public Long getEventId() { return eventId; }
        public void setEventId(Long eventId) { this.eventId = eventId; }
        public String getEventType() { return eventType; }
        public void setEventType(String eventType) { this.eventType = eventType; }
        public LocalDateTime getFrom() { return from; }
        public void setFrom(LocalDateTime from) { this.from = from; }
        public LocalDateTime getTo() { return to; }
        public void setTo(LocalDateTime to) { this.to = to; }
    }
}
