package com.ecommerce.agent.rag.dto;

import lombok.Data;
import java.util.List;

/**
 * 知识库 CSV 导入行 DTO
 */
@Data
public class KnowledgeImportRow {

    /** 行号（1-based，用于错误定位） */
    private int rowNumber;

    /** 问题 */
    private String question;

    /** 回答 */
    private String answer;

    /** 分类名称 */
    private String category;

    /** 校验错误列表 */
    private List<String> errors;

    /** 是否校验通过 */
    public boolean isValid() {
        return errors == null || errors.isEmpty();
    }
}
