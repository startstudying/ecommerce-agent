package com.ecommerce.agent.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流轨迹响应DTO
 */
@Data
public class LogisticsTraceResponse {

    private String content;

    private LocalDateTime time;

    private String operator;
}
