package com.ecommerce.agent.dto.vo;

import com.ecommerce.agent.entity.SystemAlert;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统告警 VO — 对外展示，隐藏内部字段
 */
@Data
public class SystemAlertVO {

    private Long id;
    private String alertType;
    private String level;
    private String title;
    private String content;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime handledAt;

    private String handledBy;

    public static SystemAlertVO from(SystemAlert e) {
        SystemAlertVO vo = new SystemAlertVO();
        vo.setId(e.getId());
        vo.setAlertType(e.getAlertType());
        vo.setLevel(e.getLevel());
        vo.setTitle(e.getTitle());
        vo.setContent(e.getContent());
        vo.setStatus(e.getStatus());
        vo.setCreatedAt(e.getCreatedAt());
        vo.setHandledAt(e.getHandledAt());
        vo.setHandledBy(e.getHandledBy());
        return vo;
    }
}
