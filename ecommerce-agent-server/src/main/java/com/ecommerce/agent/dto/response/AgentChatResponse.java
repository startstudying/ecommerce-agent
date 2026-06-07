package com.ecommerce.agent.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Agent聊天响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentChatResponse {

    private String sessionId;

    private String reply;

    private List<Map<String, Object>> cards;

    private List<Map<String, Object>> toolCalls;
}
