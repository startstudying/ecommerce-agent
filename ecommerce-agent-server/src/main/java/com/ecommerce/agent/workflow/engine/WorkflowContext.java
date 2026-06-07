package com.ecommerce.agent.workflow.engine;

import com.ecommerce.agent.common.dto.agent.AgentResult;
import com.ecommerce.agent.common.dto.agent.RouterResult;
import com.ecommerce.agent.workflow.entity.WorkflowStepLog;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 工作流执行上下文，贯穿整个执行过程。
 */
@Data
public class WorkflowContext {

    private String requestId;
    private Long tenantId;
    private Long shopId;
    private Long userId;
    private Long sessionId;
    private String userInput;

    /** 扩展元数据，用于在 Agent 间传递额外信息 */
    private Map<String, Object> metadata = new HashMap<>();

    /** 工作流步骤记录（轻量级 WorkflowStep） */
    private List<WorkflowStep> steps = new ArrayList<>();

    private RouterResult routerResult;
    private AgentResult agentResult;
    private String finalReply;

    /** 工作流开始时间戳（毫秒），用于超时判断 */
    private long startTime;

    /** 工具调用计数 */
    private int toolCallCount;

    /** 最大工具调用次数，默认 5 */
    private int maxToolCalls = 5;

    /** 总超时时间（毫秒），默认 60000 */
    private long timeoutMs = 60000;

    /** 持久化步骤日志（对应数据库 workflow_step_log 表） */
    private List<WorkflowStepLog> stepLogs = new ArrayList<>();

    public WorkflowContext() {
        this.requestId = UUID.randomUUID().toString();
        this.startTime = System.currentTimeMillis();
    }

    public WorkflowContext(String requestId, long startTime) {
        this.requestId = requestId;
        this.startTime = startTime;
    }

    public void incrementToolCallCount() {
        this.toolCallCount++;
    }

    public boolean hasExceededToolLimit() {
        return this.toolCallCount >= this.maxToolCalls;
    }

    public long getElapsedMs() {
        return System.currentTimeMillis() - this.startTime;
    }

    /**
     * 判断是否已超时
     */
    public boolean isTimedOut() {
        return getElapsedMs() > this.timeoutMs;
    }

    /**
     * 向元数据中放入一个键值对
     */
    public void putMetadata(String key, Object value) {
        this.metadata.put(key, value);
    }

    /**
     * 从元数据中获取值
     */
    @SuppressWarnings("unchecked")
    public <T> T getMetadata(String key) {
        return (T) this.metadata.get(key);
    }

    /**
     * 添加一个工作流步骤记录
     */
    public void addStep(WorkflowStep step) {
        this.steps.add(step);
    }

    public void addStepLog(WorkflowStepLog stepLog) {
        this.stepLogs.add(stepLog);
    }
}
