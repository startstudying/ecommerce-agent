package com.ecommerce.agent.workflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("workflow_run_log")
public class WorkflowRunLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private Long shopId;

    private Long userId;

    private Long sessionId;

    private String workflowType;

    private String userInput;

    private String routerResult;

    private String finalResult;

    private Integer success;

    private String errorMessage;

    private Long totalCostMs;

    private LocalDateTime createdAt;
}
