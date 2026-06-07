package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ai_request_trace")
public class AiRequestTrace {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String traceId;
    private Long tenantId;
    private Long shopId;
    private Long userId;
    private String sessionId;
    private String scene;
    private String channel;
    private String userInput;
    private String finalOutput;
    private Boolean success;
    private String errorMessage;
    private Integer totalTokens;
    private BigDecimal totalCost;
    private Long latencyMs;
    private String riskLevel;
    private String executionPath;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
