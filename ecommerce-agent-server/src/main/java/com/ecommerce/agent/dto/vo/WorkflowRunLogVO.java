package com.ecommerce.agent.dto.vo;

import com.ecommerce.agent.workflow.entity.WorkflowRunLog;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Workflow 运行日志 VO — 对外展示，隐藏内部字段
 */
@Data
public class WorkflowRunLogVO {

    private Long id;
    private Long sessionId;
    private String workflowType;
    private String userInput;
    private String routerResult;
    private String finalResult;
    private Integer success;
    private String errorMessage;
    private Long totalCostMs;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    public static WorkflowRunLogVO from(WorkflowRunLog e) {
        WorkflowRunLogVO vo = new WorkflowRunLogVO();
        vo.setId(e.getId());
        vo.setSessionId(e.getSessionId());
        vo.setWorkflowType(e.getWorkflowType());
        vo.setUserInput(e.getUserInput());
        vo.setRouterResult(e.getRouterResult());
        vo.setFinalResult(e.getFinalResult());
        vo.setSuccess(e.getSuccess());
        vo.setErrorMessage(e.getErrorMessage());
        vo.setTotalCostMs(e.getTotalCostMs());
        vo.setCreatedAt(e.getCreatedAt());
        return vo;
    }
}
