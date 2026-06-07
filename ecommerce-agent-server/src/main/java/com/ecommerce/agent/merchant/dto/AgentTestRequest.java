package com.ecommerce.agent.merchant.dto;

import lombok.Data;

/**
 * Agent 测试台请求 DTO
 */
@Data
public class AgentTestRequest {

    /**
     * 测试问题
     */
    private String message;
}
