package com.ecommerce.agent.service;

import com.ecommerce.agent.entity.CustomerServiceTicket;
import com.ecommerce.agent.entity.TicketMessage;

import java.util.List;
import java.util.Map;

/**
 * 人工接管工单服务接口
 */
public interface TicketService {

    /**
     * 获取工单列表（支持状态筛选、分页）
     *
     * @param status   工单状态（可选）
     * @param page     页码
     * @param pageSize 每页大小
     * @return 工单列表及总数
     */
    Map<String, Object> listTickets(Integer status, int page, int pageSize);

    /**
     * 获取工单详情（含消息列表）
     *
     * @param ticketId 工单ID
     * @return 工单详情（包含 messages 字段）
     */
    Map<String, Object> getTicketDetail(Long ticketId);

    /**
     * 创建工单
     *
     * @param ticket 工单信息
     * @return 创建后的工单
     */
    CustomerServiceTicket createTicket(CustomerServiceTicket ticket);

    /**
     * 更新工单状态
     *
     * @param ticketId 工单ID
     * @param status   新状态
     */
    void updateTicketStatus(Long ticketId, Integer status);

    /**
     * 回复工单
     *
     * @param ticketId   工单ID
     * @param content    回复内容
     * @param senderId   发送者ID
     * @param senderName 发送者名称
     * @return 创建的消息
     */
    TicketMessage replyToTicket(Long ticketId, String content, Long senderId, String senderName);

    /**
     * 获取工单统计
     *
     * @return 统计数据（各状态数量、总数等）
     */
    Map<String, Object> getTicketStats();
}
