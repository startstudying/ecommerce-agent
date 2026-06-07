package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("ai_trace_step")
public class AiTraceStep {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String traceId;
    private Integer stepIndex;
    private String stepType;
    private String stepName;
    private String inputJson;
    private String outputJson;
    private Boolean success;
    private String errorMessage;
    private Long costMs;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
