package com.ecommerce.agent.a2a.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.a2a.entity.A2aArtifact;
import com.ecommerce.agent.a2a.entity.A2aMessage;
import com.ecommerce.agent.a2a.entity.A2aTask;
import com.ecommerce.agent.a2a.mapper.A2aArtifactMapper;
import com.ecommerce.agent.a2a.mapper.A2aMessageMapper;
import com.ecommerce.agent.a2a.mapper.A2aTaskMapper;
import com.ecommerce.agent.a2a.model.A2aTaskStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class A2aTaskService {

    private final A2aTaskMapper taskMapper;
    private final A2aMessageMapper messageMapper;
    private final A2aArtifactMapper artifactMapper;

    /**
     * 创建新任务。
     */
    public A2aTask createTask(Long tenantId, Long shopId, Long userId,
                              String clientName, String skillId, Object input) {
        A2aTask task = new A2aTask();
        task.setTaskId(UUID.randomUUID().toString().replace("-", ""));
        task.setTenantId(tenantId);
        task.setShopId(shopId);
        task.setUserId(userId);
        task.setClientName(clientName);
        task.setSkillId(skillId);
        task.setStatus(A2aTaskStatus.SUBMITTED.name());
        task.setInputJson(input != null ? JSON.toJSONString(input) : null);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.insert(task);

        // 保存初始消息
        saveMessage(task.getTaskId(), "user", JSON.toJSONString(input), null);

        log.info("A2A task created: taskId={}, skillId={}, tenantId={}", task.getTaskId(), skillId, tenantId);
        return task;
    }

    /**
     * 更新任务状态。
     */
    public void updateStatus(String taskId, A2aTaskStatus status) {
        A2aTask task = getByTaskId(taskId);
        if (task != null) {
            task.setStatus(status.name());
            task.setUpdatedAt(LocalDateTime.now());
            taskMapper.updateById(task);
        }
    }

    /**
     * 更新任务结果。
     */
    public void updateResult(String taskId, Object result) {
        A2aTask task = getByTaskId(taskId);
        if (task != null) {
            task.setResultJson(result != null ? JSON.toJSONString(result) : null);
            task.setStatus(A2aTaskStatus.COMPLETED.name());
            task.setUpdatedAt(LocalDateTime.now());
            taskMapper.updateById(task);
        }
    }

    /**
     * 更新任务失败。
     */
    public void updateFailed(String taskId, String errorMessage) {
        A2aTask task = getByTaskId(taskId);
        if (task != null) {
            task.setErrorMessage(errorMessage);
            task.setStatus(A2aTaskStatus.FAILED.name());
            task.setUpdatedAt(LocalDateTime.now());
            taskMapper.updateById(task);
        }
    }

    /**
     * 取消任务。
     */
    public boolean cancelTask(String taskId) {
        A2aTask task = getByTaskId(taskId);
        if (task == null) {
            return false;
        }
        if (A2aTaskStatus.COMPLETED.name().equals(task.getStatus())
                || A2aTaskStatus.FAILED.name().equals(task.getStatus())) {
            return false;
        }
        task.setStatus(A2aTaskStatus.CANCELLED.name());
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        return true;
    }

    /**
     * 根据 taskId 查询任务（含租户隔离）。
     */
    public A2aTask getByTaskId(String taskId) {
        return taskMapper.selectOne(
                new LambdaQueryWrapper<A2aTask>().eq(A2aTask::getTaskId, taskId)
        );
    }

    /**
     * 查询任务（带租户隔离）。
     */
    public A2aTask getByTaskIdWithTenant(String taskId, Long tenantId) {
        return taskMapper.selectOne(
                new LambdaQueryWrapper<A2aTask>()
                        .eq(A2aTask::getTaskId, taskId)
                        .eq(A2aTask::getTenantId, tenantId)
        );
    }

    /**
     * 查询租户下的任务列表。
     */
    public List<A2aTask> listTasks(Long tenantId, String skillId, String status, int page, int size) {
        LambdaQueryWrapper<A2aTask> wrapper = new LambdaQueryWrapper<A2aTask>()
                .eq(A2aTask::getTenantId, tenantId)
                .eq(skillId != null, A2aTask::getSkillId, skillId)
                .eq(status != null, A2aTask::getStatus, status)
                .orderByDesc(A2aTask::getCreatedAt)
                .last("LIMIT " + size + " OFFSET " + (page - 1) * size);
        return taskMapper.selectList(wrapper);
    }

    /**
     * 保存消息。
     */
    public void saveMessage(String taskId, String role, String content, String metadata) {
        A2aMessage msg = new A2aMessage();
        msg.setTaskId(taskId);
        msg.setRole(role);
        msg.setContent(content);
        msg.setMetadata(metadata);
        msg.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(msg);
    }

    /**
     * 保存产物。
     */
    public void saveArtifact(String taskId, String artifactType, String title,
                             String content, Object contentJson) {
        A2aArtifact artifact = new A2aArtifact();
        artifact.setTaskId(taskId);
        artifact.setArtifactType(artifactType);
        artifact.setTitle(title);
        artifact.setContent(content);
        artifact.setContentJson(contentJson != null ? JSON.toJSONString(contentJson) : null);
        artifact.setCreatedAt(LocalDateTime.now());
        artifactMapper.insert(artifact);
    }

    /**
     * 查询任务的产物列表。
     */
    public List<A2aArtifact> getArtifacts(String taskId) {
        return artifactMapper.selectList(
                new LambdaQueryWrapper<A2aArtifact>().eq(A2aArtifact::getTaskId, taskId)
        );
    }

    /**
     * 构建任务结果 Map（用于 JSON-RPC 响应）。
     */
    public Map<String, Object> buildTaskResult(A2aTask task) {
        Map<String, Object> result = new HashMap<>();
        result.put("id", task.getTaskId());
        result.put("status", task.getStatus());
        result.put("skillId", task.getSkillId());
        result.put("createdAt", task.getCreatedAt() != null ? task.getCreatedAt().toString() : null);
        result.put("updatedAt", task.getUpdatedAt() != null ? task.getUpdatedAt().toString() : null);

        if (task.getResultJson() != null) {
            try {
                result.put("result", JSON.parse(task.getResultJson()));
            } catch (Exception e) {
                result.put("result", task.getResultJson());
            }
        }

        if (task.getErrorMessage() != null) {
            result.put("errorMessage", task.getErrorMessage());
        }

        // 附加 artifacts
        List<A2aArtifact> artifacts = getArtifacts(task.getTaskId());
        if (!artifacts.isEmpty()) {
            result.put("artifacts", artifacts.stream().map(a -> {
                Map<String, Object> art = new HashMap<>();
                art.put("type", a.getArtifactType());
                art.put("title", a.getTitle());
                if (a.getContentJson() != null) {
                    try {
                        art.put("content", JSON.parse(a.getContentJson()));
                    } catch (Exception e) {
                        art.put("content", a.getContent());
                    }
                } else {
                    art.put("content", a.getContent());
                }
                return art;
            }).toList());
        }

        return result;
    }
}
