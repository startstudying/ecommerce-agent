package com.ecommerce.agent.dto.vo;

import com.ecommerce.agent.entity.CustomerServiceTicket;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 人工工单 VO — 对外展示，隐藏内部字段
 */
@Data
public class CustomerServiceTicketVO {

    private Long id;
    private String ticketNo;
    private String source;
    private Integer ticketType;
    private Integer priority;
    private String subject;
    private String description;
    private Integer status;
    private Long assignedTo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime assignedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime resolvedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime closedAt;

    private Integer satisfaction;
    private String satisfactionComment;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    public static CustomerServiceTicketVO from(CustomerServiceTicket e) {
        CustomerServiceTicketVO vo = new CustomerServiceTicketVO();
        vo.setId(e.getId());
        vo.setTicketNo(e.getTicketNo());
        vo.setSource(e.getSource());
        vo.setTicketType(e.getTicketType());
        vo.setPriority(e.getPriority());
        vo.setSubject(e.getSubject());
        vo.setDescription(e.getDescription());
        vo.setStatus(e.getStatus());
        vo.setAssignedTo(e.getAssignedTo());
        vo.setAssignedAt(e.getAssignedAt());
        vo.setStartedAt(e.getStartedAt());
        vo.setResolvedAt(e.getResolvedAt());
        vo.setClosedAt(e.getClosedAt());
        vo.setSatisfaction(e.getSatisfaction());
        vo.setSatisfactionComment(e.getSatisfactionComment());
        vo.setCreatedAt(e.getCreatedAt());
        vo.setUpdatedAt(e.getUpdatedAt());
        return vo;
    }
}
