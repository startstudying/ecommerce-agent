package com.ecommerce.agent.workflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("workflow_step_log")
public class WorkflowStepLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long workflowRunId;

    private Integer stepIndex;

    private String agentName;

    private String stepType;

    private String inputJson;

    private String outputJson;

    private Integer success;

    private String errorMessage;

    private Long costMs;

    private LocalDateTime createdAt;
}
