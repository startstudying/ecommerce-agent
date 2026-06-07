package com.ecommerce.agent.arch;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 架构违规记录
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Violation {

    /**
     * 规则名称
     */
    private String rule;

    /**
     * 严重程度: CRITICAL, HIGH, MEDIUM
     */
    private String severity;

    /**
     * 违规来源类（全限定名）
     */
    private String sourceClass;

    /**
     * 违规目标类（全限定名）
     */
    private String targetClass;

    /**
     * 违规描述
     */
    private String description;
}
