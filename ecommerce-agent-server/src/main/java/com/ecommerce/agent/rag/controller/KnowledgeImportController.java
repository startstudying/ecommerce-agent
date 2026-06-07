package com.ecommerce.agent.rag.controller;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.common.idempotent.Idempotent;
import com.ecommerce.agent.rag.dto.KnowledgeImportRow;
import com.ecommerce.agent.rag.dto.KnowledgeImportResult;
import com.ecommerce.agent.rag.service.KnowledgeImportService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

/**
 * 知识库 CSV 导入 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/knowledge/import")
@RequiredArgsConstructor
public class KnowledgeImportController {

    private final KnowledgeImportService knowledgeImportService;

    /**
     * 上传 CSV 预览：解析文件，返回行数据和校验结果
     */
    @PostMapping("/preview")
    public Result<KnowledgeImportResult> preview(@RequestBody MultipartFile file) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            return Result.fail("租户信息未设置");
        }
        KnowledgeImportResult result = knowledgeImportService.preview(file);
        return Result.ok(result);
    }

    /**
     * 确认导入：将预览校验通过的行写入数据库
     */
    @Idempotent(expireSeconds = 30, message = "请勿重复提交导入")
    @PostMapping("/confirm")
    public Result<KnowledgeImportResult> confirm(@RequestBody List<KnowledgeImportRow> rows) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            return Result.fail("租户信息未设置");
        }
        if (rows == null || rows.isEmpty()) {
            return Result.fail("导入数据不能为空");
        }
        KnowledgeImportResult result = knowledgeImportService.confirm(rows);
        return Result.ok(result);
    }

    /**
     * 下载错误报告 CSV
     */
    @PostMapping("/error-report")
    public void downloadErrorReport(@RequestBody KnowledgeImportResult importResult, HttpServletResponse response) {
        try {
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=knowledge_import_errors.csv");
            response.setCharacterEncoding("UTF-8");

            // BOM for Excel
            response.getOutputStream().write(0xEF);
            response.getOutputStream().write(0xBB);
            response.getOutputStream().write(0xBF);

            PrintWriter writer = response.getWriter();
            writer.println("行号,问题,回答,分类,错误信息");

            if (importResult.getRows() != null) {
                for (KnowledgeImportRow row : importResult.getRows()) {
                    if (row.getErrors() != null && !row.getErrors().isEmpty()) {
                        String errors = String.join("; ", row.getErrors());
                        writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\"%n",
                                row.getRowNumber(),
                                escapeCsv(row.getQuestion()),
                                escapeCsv(row.getAnswer()),
                                escapeCsv(row.getCategory()),
                                escapeCsv(errors));
                    }
                }
            }
            writer.flush();
        } catch (Exception e) {
            log.error("Failed to generate knowledge import error report", e);
        }
    }

    /**
     * 获取导入历史
     */
    @GetMapping("/history")
    public Result<List<Map<String, Object>>> getImportHistory() {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            return Result.fail("租户信息未设置");
        }
        List<Map<String, Object>> history = knowledgeImportService.getImportHistory(tenantId, shopId);
        return Result.ok(history);
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
}
