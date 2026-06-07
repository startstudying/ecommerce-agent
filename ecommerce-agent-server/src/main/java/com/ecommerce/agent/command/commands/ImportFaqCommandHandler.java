package com.ecommerce.agent.command.commands;

import com.ecommerce.agent.command.CommandHandler;
import com.ecommerce.agent.rag.dto.KnowledgeImportResult;
import com.ecommerce.agent.rag.service.KnowledgeImportService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 导入 FAQ/知识库命令处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ImportFaqCommandHandler implements CommandHandler<ImportFaqCommand, KnowledgeImportResult> {

    private final KnowledgeImportService knowledgeImportService;

    @Override
    public KnowledgeImportResult handle(ImportFaqCommand command) {
        // 确保租户上下文正确设置
        if (command.getTenantId() != null) {
            TenantContextHolder.assertValidContext();
        }
        return knowledgeImportService.confirm(command.getRows());
    }

    @Override
    public String getCommandType() {
        return "IMPORT_FAQ";
    }
}
