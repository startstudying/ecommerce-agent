package com.ecommerce.agent.command.commands;

import com.ecommerce.agent.command.CommandHandler;
import com.ecommerce.agent.merchant.dto.ProductImportResult;
import com.ecommerce.agent.merchant.service.ProductImportService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 导入商品命令处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ImportProductsCommandHandler implements CommandHandler<ImportProductsCommand, ProductImportResult> {

    private final ProductImportService productImportService;

    @Override
    public ProductImportResult handle(ImportProductsCommand command) {
        // 确保租户上下文正确设置
        if (command.getTenantId() != null) {
            TenantContextHolder.assertValidContext();
        }
        return productImportService.confirm(command.getRows());
    }

    @Override
    public String getCommandType() {
        return "IMPORT_PRODUCTS";
    }
}
