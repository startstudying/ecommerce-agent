package com.ecommerce.agent.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 聊天请求DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ChatRequest extends BaseRequest {

    private static final long serialVersionUID = 1L;

    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * 用户消息
     */
    @NotBlank(message = "消息内容不能为空")
    private String message;

    /**
     * 上下文信息
     */
    private String context;
}
