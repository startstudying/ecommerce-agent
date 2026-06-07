package com.ecommerce.agent.ai.gateway.eval.service;

import com.alibaba.fastjson2.JSON;
import com.ecommerce.agent.ai.gateway.AiRequestContext;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalResult;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalRun;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalSample;
import com.ecommerce.agent.ai.gateway.model.ModelCallResult;
import com.ecommerce.agent.ai.gateway.model.ModelGateway;
import com.ecommerce.agent.ai.gateway.prompt.entity.PromptTemplate;
import com.ecommerce.agent.ai.gateway.prompt.service.PromptTemplateService;
import com.ecommerce.agent.tenant.context.TenantContext;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 评估执行服务
 * 核心评估执行逻辑：遍历样本 → 调用 AI → 评分 → 保存结果
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvalExecutorService {

    private final EvalRunService runService;
    private final EvalDatasetService datasetService;
    private final ModelGateway modelGateway;
    private final PromptTemplateService promptTemplateService;
    private final EvalScoringService scoringService;
    private final IntentEvalService intentEvalService;
    private final ToolEvalService toolEvalService;
    private final RagEvalService ragEvalService;

    /**
     * 异步执行评估运行（携带租户上下文）
     */
    @Async("taskExecutor")
    public void executeRunAsync(Long runId, Long tenantId, Long shopId) {
        try {
            TenantContextHolder.setContext(TenantContext.of(tenantId, shopId, (Long) null));
            executeRun(runId);
        } finally {
            TenantContextHolder.clear();
        }
    }

    /**
     * 执行评估运行（同步，需在有租户上下文的线程中调用）
     */
    public void executeRun(Long runId) {
        EvalRun run = runService.getById(runId);
        if (run == null) {
            log.error("Eval run not found: id={}", runId);
            return;
        }

        log.info("Starting eval run execution: id={}, code={}, targetType={}", runId, run.getRunCode(), run.getTargetType());

        try {
            // 1. 更新状态为 RUNNING
            runService.startRun(runId);

            // 2. 获取数据集和样本
            List<EvalSample> samples = datasetService.listSamples(run.getDatasetId());
            if (samples.isEmpty()) {
                runService.failRun(runId, "数据集中没有评估样本");
                return;
            }

            // 更新 totalSamples
            updateRunField(runId, "totalSamples", samples.size());

            // 3. 遍历样本执行评估
            int completedCount = 0;
            int failedCount = 0;
            BigDecimal totalScore = BigDecimal.ZERO;
            long totalLatency = 0;
            int totalTokens = 0;

            for (EvalSample sample : samples) {
                try {
                    EvalResult result = evaluateSample(run, sample);
                    runService.saveResult(result);

                    if ("COMPLETED".equals(result.getStatus())) {
                        completedCount++;
                        totalScore = totalScore.add(result.getScore());
                        totalLatency += result.getLatencyMs();
                        totalTokens += result.getTokensUsed();
                    } else {
                        failedCount++;
                    }

                    // 更新进度
                    updateProgress(runId, completedCount, failedCount);

                } catch (Exception e) {
                    log.error("Failed to evaluate sample: runId={}, sampleId={}", runId, sample.getId(), e);
                    failedCount++;
                    saveFailedResult(run, sample, e.getMessage());
                    updateProgress(runId, completedCount, failedCount);
                }
            }

            // 4. 计算统计信息并完成
            BigDecimal avgScore = completedCount > 0
                    ? totalScore.divide(BigDecimal.valueOf(completedCount), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            Long avgLatency = completedCount > 0
                    ? totalLatency / completedCount
                    : 0L;

            runService.completeRun(runId, avgScore, avgLatency, totalTokens);
            log.info("Eval run completed: id={}, completed={}, failed={}, avgScore={}", runId, completedCount, failedCount, avgScore);

        } catch (Exception e) {
            log.error("Eval run execution failed: id={}", runId, e);
            runService.failRun(runId, e.getMessage());
        }
    }

    /**
     * 评估单个样本
     */
    public EvalResult evaluateSample(EvalRun run, EvalSample sample) {
        long startTime = System.currentTimeMillis();

        EvalResult result = new EvalResult();
        result.setTenantId(run.getTenantId());
        result.setShopId(run.getShopId());
        result.setRunId(run.getId());
        result.setSampleId(sample.getId());
        result.setJudgeModel(run.getModelCode());
        result.setCreatedAt(LocalDateTime.now());

        // 1. 构建请求并调用 AI 获取实际输出
        String actualOutput = callModel(run, sample, result);
        result.setActualOutput(actualOutput);

        long latencyMs = System.currentTimeMillis() - startTime;
        result.setLatencyMs(latencyMs);

        // 2. 从 Trace 中提取实际值
        result.setActualIntent(intentEvalService.extractActualIntent(result.getTraceId()));
        result.setActualTool(toolEvalService.extractActualTool(result.getTraceId()));
        result.setActualDocIds(ragEvalService.extractActualDocIds(result.getTraceId()));

        // 3. 评分：当样本包含多维度期望字段时使用新评分，否则回退到旧逻辑
        boolean hasMultiDimensionalExpected = sample.getExpectedIntent() != null
                || sample.getExpectedTool() != null
                || sample.getExpectedDocIds() != null
                || (sample.getExpectedAnswerKeywords() != null && !sample.getExpectedAnswerKeywords().isEmpty());

        if (hasMultiDimensionalExpected) {
            // 新多维度评分（意图+工具+文档+关键词，满分100）
            scoringService.score(result, sample);
            result.setJudgeReason("多维度评分：意图+工具+文档+关键词");
        } else if (sample.getExpectedOutput() != null && !sample.getExpectedOutput().isEmpty()) {
            // 回退：基于期望输出的相似度匹配
            BigDecimal score = autoScore(actualOutput, sample.getExpectedOutput());
            result.setScore(score);
            result.setPassed(score.compareTo(new BigDecimal("80")) >= 0 ? 1 : 0);
            result.setJudgeReason("自动评分：基于期望输出的相似度匹配");
            Map<String, Object> scoreDetail = new HashMap<>();
            scoreDetail.put("score", result.getScore());
            scoreDetail.put("hasExpectedOutput", true);
            scoreDetail.put("outputLength", actualOutput != null ? actualOutput.length() : 0);
            result.setScoreDetail(JSON.toJSONString(scoreDetail));
        } else {
            // 回退：基础评分
            BigDecimal score = basicScore(actualOutput);
            result.setScore(score);
            result.setPassed(0);
            result.setJudgeReason("基础评分：检查输出有效性和完整性");
            Map<String, Object> scoreDetail = new HashMap<>();
            scoreDetail.put("score", result.getScore());
            scoreDetail.put("hasExpectedOutput", false);
            scoreDetail.put("outputLength", actualOutput != null ? actualOutput.length() : 0);
            result.setScoreDetail(JSON.toJSONString(scoreDetail));
        }

        // 4. 估算 token 使用量（简化估算：约 4 个字符 = 1 个 token）
        int tokensUsed = estimateTokens(sample.getInputText()) + estimateTokens(actualOutput);
        result.setTokensUsed(tokensUsed);

        result.setStatus("COMPLETED");
        return result;
    }

    /**
     * 调用模型获取实际输出
     */
    private String callModel(EvalRun run, EvalSample sample, EvalResult result) {
        AiRequestContext ctx = new AiRequestContext();
        String traceId = "eval-" + UUID.randomUUID().toString().substring(0, 8);
        ctx.setTraceId(traceId);
        result.setTraceId(traceId);
        ctx.setTenantId(run.getTenantId());
        ctx.setScene("EVAL");
        ctx.setChannel("SYSTEM");

        String prompt = buildPrompt(run, sample);
        ctx.setUserMessage(prompt);

        ModelCallResult callResult = modelGateway.call(ctx, prompt);
        if (callResult.isSuccess()) {
            return callResult.getReply();
        } else {
            throw new RuntimeException("模型调用失败: " + callResult.getErrorMessage());
        }
    }

    /**
     * 构建评估 prompt
     */
    private String buildPrompt(EvalRun run, EvalSample sample) {
        StringBuilder sb = new StringBuilder();

        if (run.getPromptCode() != null && !run.getPromptCode().isEmpty()) {
            PromptTemplate template = promptTemplateService.getByCode(run.getTenantId(), run.getPromptCode());
            if (template != null) {
                sb.append("提示词模板: ").append(template.getTemplateName()).append("\n\n");
            }
        }

        if (sample.getContextJson() != null && !sample.getContextJson().isEmpty()) {
            sb.append("上下文信息:\n").append(sample.getContextJson()).append("\n\n");
        }

        sb.append("输入:\n").append(sample.getInputText());

        return sb.toString();
    }

    /**
     * 自动评分：基于实际输出与期望输出的关键词匹配相似度
     */
    private BigDecimal autoScore(String actualOutput, String expectedOutput) {
        if (actualOutput == null || actualOutput.isEmpty()) {
            return BigDecimal.ZERO;
        }
        if (expectedOutput.equals(actualOutput)) {
            return new BigDecimal("100.00");
        }

        String[] expectedWords = expectedOutput.toLowerCase().split("\\s+");
        String actualLower = actualOutput.toLowerCase();

        int matchCount = 0;
        for (String word : expectedWords) {
            if (word.length() > 1 && actualLower.contains(word)) {
                matchCount++;
            }
        }

        if (expectedWords.length == 0) {
            return new BigDecimal("50.00");
        }

        double similarity = (double) matchCount / expectedWords.length;
        return BigDecimal.valueOf(Math.min(100, similarity * 100))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 基础评分：检查输出有效性
     */
    private BigDecimal basicScore(String actualOutput) {
        if (actualOutput == null || actualOutput.isEmpty()) {
            return BigDecimal.ZERO;
        }
        if (actualOutput.length() > 10) {
            return new BigDecimal("60.00");
        }
        return new BigDecimal("30.00");
    }

    /**
     * 简化 token 估算（约 4 个字符 = 1 个 token）
     */
    private int estimateTokens(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        return Math.max(1, text.length() / 4);
    }

    /**
     * 更新运行记录的单个字段
     */
    private void updateRunField(Long runId, String fieldName, Object value) {
        EvalRun update = new EvalRun();
        update.setId(runId);
        update.setUpdatedAt(LocalDateTime.now());
        switch (fieldName) {
            case "totalSamples":
                update.setTotalSamples((Integer) value);
                break;
            default:
                break;
        }
        runService.updateById(update);
    }

    /**
     * 更新评估进度
     */
    private void updateProgress(Long runId, int completed, int failed) {
        EvalRun update = new EvalRun();
        update.setId(runId);
        update.setCompletedSamples(completed);
        update.setFailedSamples(failed);
        update.setUpdatedAt(LocalDateTime.now());
        runService.updateById(update);
    }

    /**
     * 保存失败的评估结果
     */
    private void saveFailedResult(EvalRun run, EvalSample sample, String errorMessage) {
        EvalResult result = new EvalResult();
        result.setTenantId(run.getTenantId());
        result.setShopId(run.getShopId());
        result.setRunId(run.getId());
        result.setSampleId(sample.getId());
        result.setStatus("FAILED");
        result.setErrorMessage(errorMessage);
        result.setScore(BigDecimal.ZERO);
        result.setCreatedAt(LocalDateTime.now());
        runService.saveResult(result);
    }
}
