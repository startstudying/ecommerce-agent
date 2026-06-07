package com.ecommerce.agent.ai.gateway.eval.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalDataset;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalResult;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalRun;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalSample;
import com.ecommerce.agent.ai.gateway.eval.service.EvalDatasetService;
import com.ecommerce.agent.ai.gateway.eval.service.EvalExecutorService;
import com.ecommerce.agent.ai.gateway.eval.service.EvalRunService;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * EvalOps 评估系统 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/evals")
@RequiredArgsConstructor
public class EvalController {

    private final EvalDatasetService datasetService;
    private final EvalRunService runService;
    private final EvalExecutorService executorService;

    /**
     * 获取数据集列表
     */
    @GetMapping("/datasets")
    public Result<List<EvalDataset>> listDatasets() {
        Long tenantId = TenantContextHolder.getTenantId();
        return Result.ok(datasetService.listDatasets(tenantId));
    }

    /**
     * 获取数据集详情
     */
    @GetMapping("/datasets/{code}")
    public Result<EvalDataset> getDataset(@PathVariable String code) {
        Long tenantId = TenantContextHolder.getTenantId();
        EvalDataset dataset = datasetService.getByCode(tenantId, code);
        if (dataset == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "数据集不存在: " + code);
        }
        return Result.ok(dataset);
    }

    /**
     * 创建数据集
     */
    @PostMapping("/datasets")
    @SaCheckRole("merchant")
    public Result<Void> createDataset(@Valid @RequestBody EvalDataset dataset) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        dataset.setTenantId(tenantId);
        dataset.setShopId(shopId);
        if (dataset.getStatus() == null) {
            dataset.setStatus("ACTIVE");
        }
        datasetService.saveDataset(dataset);
        return Result.ok(null);
    }

    /**
     * 添加评估样本
     */
    @PostMapping("/datasets/{code}/samples")
    @SaCheckRole("merchant")
    public Result<Void> addSample(@PathVariable String code, @Valid @RequestBody EvalSample sample) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        EvalDataset dataset = datasetService.getByCode(tenantId, code);
        if (dataset == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "数据集不存在: " + code);
        }
        sample.setTenantId(tenantId);
        sample.setShopId(shopId);
        sample.setDatasetId(dataset.getId());
        datasetService.addSample(sample);
        return Result.ok(null);
    }

    /**
     * 获取评估运行列表（分页）
     */
    @GetMapping("/runs")
    public Result<IPage<EvalRun>> listRuns(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long tenantId = TenantContextHolder.getTenantId();
        return Result.ok(runService.listRuns(tenantId, page, size));
    }

    /**
     * 获取评估运行详情
     */
    @GetMapping("/runs/{code}")
    public Result<EvalRun> getRun(@PathVariable String code) {
        Long tenantId = TenantContextHolder.getTenantId();
        EvalRun run = runService.getByCode(tenantId, code);
        if (run == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评估运行不存在: " + code);
        }
        return Result.ok(run);
    }

    /**
     * 创建并启动评估
     */
    @PostMapping("/runs")
    @SaCheckRole("merchant")
    public Result<Void> createAndStartRun(@Valid @RequestBody CreateRunRequest request) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        // 验证数据集存在
        EvalDataset dataset = datasetService.getByCode(tenantId, request.getDatasetCode());
        if (dataset == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "数据集不存在: " + request.getDatasetCode());
        }

        // 创建评估运行
        EvalRun run = new EvalRun();
        run.setTenantId(tenantId);
        run.setShopId(shopId);
        run.setRunCode("RUN-" + UUID.randomUUID().toString().substring(0, 8));
        run.setRunName(request.getRunName());
        run.setDatasetId(dataset.getId());
        run.setTargetType(request.getTargetType());
        run.setTargetCode(request.getTargetCode());
        run.setModelCode(request.getModelCode());
        run.setPromptCode(request.getPromptCode());
        run.setStatus("PENDING");
        runService.createRun(run);

        // 异步执行评估（传递租户上下文到异步线程）
        executorService.executeRunAsync(run.getId(), tenantId, shopId);

        log.info("Created and started eval run: code={}, tenantId={}", run.getRunCode(), tenantId);
        return Result.ok(null);
    }

    /**
     * 获取评估结果详情
     */
    @GetMapping("/runs/{code}/results")
    public Result<List<EvalResult>> listResults(@PathVariable String code) {
        Long tenantId = TenantContextHolder.getTenantId();
        EvalRun run = runService.getByCode(tenantId, code);
        if (run == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评估运行不存在: " + code);
        }
        return Result.ok(runService.listResults(run.getId()));
    }

    /**
     * 创建评估运行请求体
     */
    @Data
    public static class CreateRunRequest {
        private String runName;
        @NotBlank(message = "数据集编码不能为空")
        private String datasetCode;
        /** 目标类型：MODEL, PROMPT, SKILL */
        @NotBlank(message = "目标类型不能为空")
        private String targetType;
        /** 目标编码 */
        @NotBlank(message = "目标编码不能为空")
        private String targetCode;
        /** 使用的模型 */
        private String modelCode;
        /** 使用的提示词 */
        private String promptCode;
    }
}
