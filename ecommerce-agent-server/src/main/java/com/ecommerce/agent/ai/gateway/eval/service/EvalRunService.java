package com.ecommerce.agent.ai.gateway.eval.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalResult;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalRun;
import com.ecommerce.agent.ai.gateway.eval.mapper.EvalResultMapper;
import com.ecommerce.agent.ai.gateway.eval.mapper.EvalRunMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评估运行服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvalRunService {

    private final EvalRunMapper runMapper;
    private final EvalResultMapper resultMapper;

    /**
     * 根据ID获取评估运行
     */
    public EvalRun getById(Long id) {
        return runMapper.selectById(id);
    }

    /**
     * 根据ID更新评估运行
     */
    public boolean updateById(EvalRun run) {
        return runMapper.updateById(run) > 0;
    }

    /**
     * 获取租户的评估运行列表（分页）
     */
    public IPage<EvalRun> listRuns(Long tenantId, int page, int size) {
        return runMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<EvalRun>()
                        .eq(EvalRun::getTenantId, tenantId)
                        .orderByDesc(EvalRun::getCreatedAt)
        );
    }

    /**
     * 根据 runCode 获取评估运行
     */
    public EvalRun getByCode(Long tenantId, String runCode) {
        return runMapper.selectOne(
                new LambdaQueryWrapper<EvalRun>()
                        .eq(EvalRun::getTenantId, tenantId)
                        .eq(EvalRun::getRunCode, runCode)
                        .last("LIMIT 1")
        );
    }

    /**
     * 创建评估运行
     */
    public void createRun(EvalRun run) {
        if (run.getCreatedAt() == null) {
            run.setCreatedAt(LocalDateTime.now());
        }
        run.setUpdatedAt(LocalDateTime.now());
        runMapper.insert(run);
        log.info("Created eval run: code={}, tenantId={}, datasetId={}", run.getRunCode(), run.getTenantId(), run.getDatasetId());
    }

    /**
     * 更新运行状态为 RUNNING
     */
    public void startRun(Long runId) {
        EvalRun run = new EvalRun();
        run.setId(runId);
        run.setStatus("RUNNING");
        run.setStartedAt(LocalDateTime.now());
        run.setUpdatedAt(LocalDateTime.now());
        runMapper.updateById(run);
        log.info("Started eval run: id={}", runId);
    }

    /**
     * 完成运行，更新统计信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeRun(Long runId, BigDecimal avgScore, Long avgLatency, int totalTokens) {
        EvalRun run = new EvalRun();
        run.setId(runId);
        run.setStatus("COMPLETED");
        run.setAvgScore(avgScore);
        run.setAvgLatencyMs(avgLatency);
        run.setTotalTokens(totalTokens);
        run.setFinishedAt(LocalDateTime.now());
        run.setUpdatedAt(LocalDateTime.now());
        runMapper.updateById(run);
        log.info("Completed eval run: id={}, avgScore={}, avgLatencyMs={}, totalTokens={}", runId, avgScore, avgLatency, totalTokens);
    }

    /**
     * 标记运行失败
     */
    public void failRun(Long runId, String errorMessage) {
        EvalRun run = new EvalRun();
        run.setId(runId);
        run.setStatus("FAILED");
        run.setErrorMessage(errorMessage);
        run.setFinishedAt(LocalDateTime.now());
        run.setUpdatedAt(LocalDateTime.now());
        runMapper.updateById(run);
        log.error("Failed eval run: id={}, error={}", runId, errorMessage);
    }

    /**
     * 获取运行的所有评估结果
     */
    public List<EvalResult> listResults(Long runId) {
        return resultMapper.selectList(
                new LambdaQueryWrapper<EvalResult>()
                        .eq(EvalResult::getRunId, runId)
                        .orderByAsc(EvalResult::getId)
        );
    }

    /**
     * 保存评估结果
     */
    public void saveResult(EvalResult result) {
        if (result.getCreatedAt() == null) {
            result.setCreatedAt(LocalDateTime.now());
        }
        resultMapper.insert(result);
    }
}
