package com.ecommerce.agent.merchant.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商品导入历史记录 DTO
 */
@Data
public class ProductImportHistory {

    /** 导入时间 */
    private LocalDateTime importTime;

    /** 总行数 */
    private int totalRows;

    /** 成功导入数 */
    private int successCount;

    /** 失败数 */
    private int failCount;

    /** 操作人 */
    private String operator;
}
