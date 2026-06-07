package com.ecommerce.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.entity.CustomerServiceTicket;
import com.ecommerce.agent.entity.TicketMessage;
import com.ecommerce.agent.mapper.CustomerServiceTicketMapper;
import com.ecommerce.agent.mapper.TicketMessageMapper;
import com.ecommerce.agent.service.TicketService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 人工接管工单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final CustomerServiceTicketMapper ticketMapper;
    private final TicketMessageMapper messageMapper;

    @Override
    public Map<String, Object> listTickets(Integer status, int page, int pageSize) {
        LambdaQueryWrapper<CustomerServiceTicket> wrapper = new LambdaQueryWrapper<>();
        applyTenantFilter(wrapper);

        if (status != null) {
            wrapper.eq(CustomerServiceTicket::getStatus, status);
        }
        wrapper.orderByDesc(CustomerServiceTicket::getCreatedAt);

        Page<CustomerServiceTicket> pageResult = ticketMapper.selectPage(
                new Page<>(page, pageSize), wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public Map<String, Object> getTicketDetail(Long ticketId) {
        CustomerServiceTicket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "工单不存在");
        }
        verifyTenantAccess(ticket.getTenantId(), ticket.getShopId());

        // 查询关联消息
        LambdaQueryWrapper<TicketMessage> msgWrapper = new LambdaQueryWrapper<TicketMessage>()
                .eq(TicketMessage::getTicketId, ticketId)
                .orderByAsc(TicketMessage::getCreatedAt);
        List<TicketMessage> messages = messageMapper.selectList(msgWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("ticket", ticket);
        result.put("messages", messages);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerServiceTicket createTicket(CustomerServiceTicket ticket) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        ticket.setTenantId(tenantId);
        ticket.setShopId(shopId);
        ticket.setTicketNo("TK" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase());

        if (ticket.getStatus() == null) {
            ticket.setStatus(1); // 默认待处理
        }
        if (ticket.getSource() == null) {
            ticket.setSource("AGENT");
        }
        if (ticket.getTicketType() == null) {
            ticket.setTicketType(1); // 默认咨询
        }
        if (ticket.getPriority() == null) {
            ticket.setPriority(2); // 默认中
        }

        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());

        ticketMapper.insert(ticket);

        // 自动添加系统消息记录工单创建
        TicketMessage sysMsg = new TicketMessage();
        sysMsg.setTicketId(ticket.getId());
        sysMsg.setSenderType(3); // 系统
        sysMsg.setSenderName("系统");
        sysMsg.setContent("工单已创建");
        sysMsg.setContentType("TEXT");
        sysMsg.setIsRead(1);
        sysMsg.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(sysMsg);

        log.info("Ticket created: ticketNo={}, type={}, priority={}",
                ticket.getTicketNo(), ticket.getTicketType(), ticket.getPriority());

        return ticket;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTicketStatus(Long ticketId, Integer status) {
        CustomerServiceTicket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "工单不存在");
        }
        verifyTenantAccess(ticket.getTenantId(), ticket.getShopId());

        LocalDateTime now = LocalDateTime.now();
        ticket.setStatus(status);
        ticket.setUpdatedAt(now);

        // 根据状态更新对应时间字段
        switch (status) {
            case 2 -> ticket.setStartedAt(now);   // 处理中
            case 4 -> ticket.setResolvedAt(now);   // 已解决
            case 5 -> ticket.setClosedAt(now);     // 已关闭
        }

        ticketMapper.updateById(ticket);

        // 添加系统消息
        String statusDesc = switch (status) {
            case 1 -> "待处理";
            case 2 -> "处理中";
            case 3 -> "待回复";
            case 4 -> "已解决";
            case 5 -> "已关闭";
            default -> "未知";
        };

        TicketMessage sysMsg = new TicketMessage();
        sysMsg.setTicketId(ticketId);
        sysMsg.setSenderType(3); // 系统
        sysMsg.setSenderName("系统");
        sysMsg.setContent("工单状态变更为：" + statusDesc);
        sysMsg.setContentType("TEXT");
        sysMsg.setIsRead(1);
        sysMsg.setCreatedAt(now);
        messageMapper.insert(sysMsg);

        log.info("Ticket status updated: ticketId={}, status={}", ticketId, statusDesc);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TicketMessage replyToTicket(Long ticketId, String content, Long senderId, String senderName) {
        CustomerServiceTicket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "工单不存在");
        }
        verifyTenantAccess(ticket.getTenantId(), ticket.getShopId());

        // 创建消息
        TicketMessage message = new TicketMessage();
        message.setTicketId(ticketId);
        message.setSenderType(2); // 客服
        message.setSenderId(senderId);
        message.setSenderName(senderName);
        message.setContent(content);
        message.setContentType("TEXT");
        message.setIsRead(0);
        message.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(message);

        // 如果工单是待处理状态，自动改为处理中
        if (ticket.getStatus() == 1) {
            ticket.setStatus(2);
            ticket.setStartedAt(LocalDateTime.now());
        }
        // 回复后状态改为待回复（等待用户确认）
        if (ticket.getStatus() == 2) {
            ticket.setStatus(3);
        }
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);

        log.info("Ticket replied: ticketId={}, senderName={}", ticketId, senderName);
        return message;
    }

    /**
     * 应用租户过滤条件
     */
    private void applyTenantFilter(LambdaQueryWrapper<CustomerServiceTicket> wrapper) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId != null) {
            wrapper.eq(CustomerServiceTicket::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(CustomerServiceTicket::getShopId, shopId);
        }
    }

    @Override
    public Map<String, Object> getTicketStats() {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        LambdaQueryWrapper<CustomerServiceTicket> baseWrapper = new LambdaQueryWrapper<>();
        if (!TenantContextHolder.isPlatformAdmin()) {
            if (tenantId != null) {
                baseWrapper.eq(CustomerServiceTicket::getTenantId, tenantId);
            }
            if (shopId != null) {
                baseWrapper.eq(CustomerServiceTicket::getShopId, shopId);
            }
        }

        // 总数
        long total = ticketMapper.selectCount(baseWrapper);

        // 各状态数量
        Map<String, Long> statusCounts = new HashMap<>();
        for (int s = 1; s <= 5; s++) {
            LambdaQueryWrapper<CustomerServiceTicket> sw = new LambdaQueryWrapper<>();
            if (!TenantContextHolder.isPlatformAdmin()) {
                if (tenantId != null) sw.eq(CustomerServiceTicket::getTenantId, tenantId);
                if (shopId != null) sw.eq(CustomerServiceTicket::getShopId, shopId);
            }
            sw.eq(CustomerServiceTicket::getStatus, s);
            statusCounts.put(String.valueOf(s), ticketMapper.selectCount(sw));
        }

        // 今日新增
        LambdaQueryWrapper<CustomerServiceTicket> todayWrapper = new LambdaQueryWrapper<>();
        if (!TenantContextHolder.isPlatformAdmin()) {
            if (tenantId != null) todayWrapper.eq(CustomerServiceTicket::getTenantId, tenantId);
            if (shopId != null) todayWrapper.eq(CustomerServiceTicket::getShopId, shopId);
        }
        todayWrapper.ge(CustomerServiceTicket::getCreatedAt, java.time.LocalDate.now().atStartOfDay());
        long todayCount = ticketMapper.selectCount(todayWrapper);

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("statusCounts", statusCounts);
        stats.put("todayCount", todayCount);
        return stats;
    }

    /**
     * 验证租户访问权限
     */
    private void verifyTenantAccess(Long entityTenantId, Long entityShopId) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null) {
            return;
        }
        if (entityTenantId != null && !tenantId.equals(entityTenantId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该租户数据");
        }
        if (shopId != null && entityShopId != null && !shopId.equals(entityShopId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该店铺数据");
        }
    }
}
