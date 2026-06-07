package com.ecommerce.agent.merchant.dto;

import lombok.Data;

import java.util.List;

/**
 * 商品 CSV 导入结果 DTO
 */
@Data
public class ProductImportResult {

    /** 总行数 */
    private int totalRows;

    /** 校验通过行数 */
    private int validRows;

    /** 校验失败行数 */
    private int invalidRows;

    /** 成功导入行数 */
    private int importedCount;

    /** 预览/导入行数据 */
    private List<ProductImportRow> rows;

    /** 是否有错误 */
    public boolean hasErrors() {
        return invalidRows > 0;
    }
}
