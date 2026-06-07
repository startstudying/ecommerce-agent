package com.ecommerce.agent.merchant.controller;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.common.idempotent.Idempotent;
import com.ecommerce.agent.merchant.dto.ProductImportRow;
import com.ecommerce.agent.merchant.dto.ProductImportResult;
import com.ecommerce.agent.merchant.dto.ProductImportHistory;
import com.ecommerce.agent.merchant.service.ProductImportService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.List;

/**
 * 商品 CSV 导入 Controller
 */
@Slf4j
@RestController
@RequestMapping("/merchant/products/import")
@RequiredArgsConstructor
public class ProductImportController {

    private final ProductImportService productImportService;

    /**
     * 上传 CSV 预览：解析文件，返回行数据和校验结果
     */
    @PostMapping("/preview")
    public Result<ProductImportResult> preview(@RequestBody MultipartFile file) {
        ProductImportResult result = productImportService.preview(file);
        return Result.ok(result);
    }

    /**
     * 确认导入：将预览校验通过的行写入数据库
     */
    @Idempotent(expireSeconds = 30, message = "请勿重复提交导入")
    @PostMapping("/confirm")
    public Result<ProductImportResult> confirm(@RequestBody List<ProductImportRow> rows) {
        ProductImportResult result = productImportService.confirm(rows);
        return Result.ok(result);
    }

    /**
     * 下载错误报告 CSV
     */
    @PostMapping("/error-report")
    public void downloadErrorReport(@RequestBody ProductImportResult importResult, HttpServletResponse response) {
        try {
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=import_errors.csv");
            response.setCharacterEncoding("UTF-8");

            // BOM for Excel
            response.getOutputStream().write(0xEF);
            response.getOutputStream().write(0xBB);
            response.getOutputStream().write(0xBF);

            PrintWriter writer = response.getWriter();
            writer.println("行号,商品名称,价格,库存,错误信息");

            if (importResult.getRows() != null) {
                for (ProductImportRow row : importResult.getRows()) {
                    if (row.getErrors() != null && !row.getErrors().isEmpty()) {
                        String errors = String.join("; ", row.getErrors());
                        writer.printf("%d,%s,%s,%s,\"%s\"%n",
                                row.getRowNumber(),
                                escapeCsv(row.getProductName()),
                                row.getPrice() != null ? row.getPrice().toString() : "",
                                row.getStock() != null ? row.getStock().toString() : "",
                                escapeCsv(errors));
                    }
                }
            }
            writer.flush();
        } catch (Exception e) {
            log.error("Failed to generate error report", e);
        }
    }

    /**
     * 获取导入历史
     */
    @GetMapping("/history")
    public Result<List<ProductImportHistory>> getImportHistory() {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            return Result.fail("租户信息未设置");
        }
        List<ProductImportHistory> history = productImportService.getImportHistory(tenantId, shopId);
        return Result.ok(history);
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
}
