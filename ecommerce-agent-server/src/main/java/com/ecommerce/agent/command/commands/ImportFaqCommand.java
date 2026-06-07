package com.ecommerce.agent.command.commands;

import com.ecommerce.agent.command.Command;
import com.ecommerce.agent.rag.dto.KnowledgeImportResult;
import com.ecommerce.agent.rag.dto.KnowledgeImportRow;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 导入 FAQ/知识库命令
 */
@Data
@Builder
public class ImportFaqCommand implements Command<KnowledgeImportResult> {

    private String idempotencyKey;

    private Long tenantId;

    private Long shopId;

    private List<KnowledgeImportRow> rows;

    @Override
    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    @Override
    public String getCommandType() {
        return "IMPORT_FAQ";
    }
}
