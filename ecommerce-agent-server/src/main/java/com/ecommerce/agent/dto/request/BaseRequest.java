package com.ecommerce.agent.dto.request;

import lombok.Data;

import java.io.Serializable;

/**
 * 基础请求DTO
 */
@Data
public class BaseRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 请求追踪ID
     */
    private String traceId;
}
