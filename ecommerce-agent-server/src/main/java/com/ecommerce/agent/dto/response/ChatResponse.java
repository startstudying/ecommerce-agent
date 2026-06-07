package com.ecommerce.agent.dto.response;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 聊天响应DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ChatResponse extends BaseResponse {

    private static final long serialVersionUID = 1L;

    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * AI回复内容
     */
    private String reply;

    /**
     * 意图类型
     */
    private String intent;

    /**
     * 推荐商品列表（JSON格式）
     */
    private String recommendations;
}
