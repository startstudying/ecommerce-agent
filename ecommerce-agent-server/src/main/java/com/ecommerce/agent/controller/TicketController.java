package com.ecommerce.agent.controller;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.common.idempotent.Idempotent;
import com.ecommerce.agent.entity.CustomerServiceTicket;
import com.ecommerce.agent.entity.TicketMessage;
import com.ecommerce.agent.service.TicketService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 人工接管工单控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    /**
     * 工单列表（支持状态筛选、分页）
     */
    @GetMapping
    public Result<Map<String, Object>> listTickets(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        Map<String, Object> data = ticketService.listTickets(status, page, pageSize);
        return Result.ok(data);
    }

    /**
     * 工单详情（含消息列表）
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getTicketDetail(@PathVariable Long id) {
        Map<String, Object> data = ticketService.getTicketDetail(id);
        return Result.ok(data);
    }

    /**
     * 创建工单
     */
    @PostMapping
    public Result<CustomerServiceTicket> createTicket(@RequestBody CustomerServiceTicket ticket) {
        Long userId = TenantContextHolder.getUserId();
        if (ticket.getUserId() == null) {
            ticket.setUserId(userId);
        }
        CustomerServiceTicket created = ticketService.createTicket(ticket);
        return Result.ok(created);
    }

    /**
     * 更新工单状态
     */
    @Idempotent(expireSeconds = 30, message = "请勿重复提交工单状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateTicketStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null) {
            return Result.fail("状态不能为空");
        }
        ticketService.updateTicketStatus(id, status);
        return Result.ok();
    }

    /**
     * 回复工单
     */
    @PostMapping("/{id}/messages")
    public Result<TicketMessage> replyToTicket(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String content = body.get("content");
        if (content == null || content.isBlank()) {
            return Result.fail("回复内容不能为空");
        }
        Long userId = TenantContextHolder.getUserId();
        String senderName = body.getOrDefault("senderName", "客服");
        TicketMessage message = ticketService.replyToTicket(id, content, userId, senderName);
        return Result.ok(message);
    }

    /**
     * 工单统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getTicketStats() {
        Map<String, Object> stats = ticketService.getTicketStats();
        return Result.ok(stats);
    }
}
