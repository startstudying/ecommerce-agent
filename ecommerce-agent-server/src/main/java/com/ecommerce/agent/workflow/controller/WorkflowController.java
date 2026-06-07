package com.ecommerce.agent.workflow.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.workflow.dto.WorkflowResult;
import com.ecommerce.agent.workflow.engine.WorkflowEngine;
import com.ecommerce.agent.workflow.entity.WorkflowRunLog;
import com.ecommerce.agent.workflow.entity.WorkflowStepLog;
import com.ecommerce.agent.workflow.service.WorkflowRunLogService;
import com.ecommerce.agent.workflow.service.WorkflowStepLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workflows")
@RequiredArgsConstructor
public class WorkflowController {

    private final WorkflowEngine workflowEngine;
    private final WorkflowRunLogService runLogService;
    private final WorkflowStepLogService stepLogService;

    @PostMapping("/run")
    public Result<WorkflowResult> runWorkflow(@RequestBody WorkflowRunRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        WorkflowResult result = workflowEngine.execute(
                request.getUserInput(),
                userId,
                request.getSessionId()
        );
        return Result.ok(result);
    }

    @GetMapping("/logs")
    public Result<List<WorkflowRunLog>> queryLogs(
            @RequestParam(required = false) Long sessionId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.ok(runLogService.queryLogs(null, sessionId, page, size));
    }

    @GetMapping("/logs/{runId}/steps")
    public Result<List<WorkflowStepLog>> getSteps(@PathVariable Long runId) {
        return Result.ok(stepLogService.getStepsByRunId(runId));
    }

    public static class WorkflowRunRequest {
        private String userInput;
        private Long userId;
        private Long sessionId;

        public String getUserInput() { return userInput; }
        public void setUserInput(String userInput) { this.userInput = userInput; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public Long getSessionId() { return sessionId; }
        public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    }
}
