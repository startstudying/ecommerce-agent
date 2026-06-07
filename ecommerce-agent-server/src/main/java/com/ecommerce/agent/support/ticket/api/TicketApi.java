package com.ecommerce.agent.support.ticket.api;

import com.ecommerce.agent.entity.CustomerServiceTicket;
import com.ecommerce.agent.entity.TicketMessage;

import java.util.Map;

/**
 * Ticket API - cross-module contract for support ticket operations.
 *
 * <p>Exposes ticket management capabilities for cross-module consumption.
 * Implementations reside in the support module; consumers depend only on this interface.
 */
public interface TicketApi {

    /**
     * List tickets with optional status filter and pagination.
     *
     * @param status   ticket status filter (nullable for all)
     * @param page     page number (1-based)
     * @param pageSize page size
     * @return map containing "list" and "total" keys
     */
    Map<String, Object> listTickets(Integer status, int page, int pageSize);

    /**
     * Get ticket detail including message history.
     *
     * @param ticketId ticket ID
     * @return map containing ticket detail and "messages" list
     */
    Map<String, Object> getTicketDetail(Long ticketId);

    /**
     * Create a new support ticket.
     *
     * @param ticket ticket to create
     * @return created ticket with generated ID
     */
    CustomerServiceTicket createTicket(CustomerServiceTicket ticket);

    /**
     * Update ticket status.
     *
     * @param ticketId ticket ID
     * @param status   new status value
     */
    void updateTicketStatus(Long ticketId, Integer status);

    /**
     * Reply to a ticket, appending a message.
     *
     * @param ticketId   ticket ID
     * @param content    reply content
     * @param senderId   sender user ID
     * @param senderName sender display name
     * @return created message
     */
    TicketMessage replyToTicket(Long ticketId, String content, Long senderId, String senderName);

    /**
     * Get ticket statistics (counts by status, totals).
     *
     * @return map containing statistics
     */
    Map<String, Object> getTicketStats();
}
