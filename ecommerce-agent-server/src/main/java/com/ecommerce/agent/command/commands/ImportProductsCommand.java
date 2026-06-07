package com.ecommerce.agent.command.commands;

import com.ecommerce.agent.command.Command;
import com.ecommerce.agent.merchant.dto.ProductImportResult;
import com.ecommerce.agent.merchant.dto.ProductImportRow;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 导入商品命令
 */
@Data
@Builder
public class ImportProductsCommand implements Command<ProductImportResult> {

    private String idempotencyKey;

    private Long tenantId;

    private Long shopId;

    private List<ProductImportRow> rows;

    @Override
    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    @Override
    public String getCommandType() {
        return "IMPORT_PRODUCTS";
    }
}
