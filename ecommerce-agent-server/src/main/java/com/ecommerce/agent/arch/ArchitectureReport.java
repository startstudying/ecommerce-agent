package com.ecommerce.agent.arch;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 架构检查报告
 */
@Data
public class ArchitectureReport {

    /**
     * 扫描时间
     */
    private LocalDateTime scanTime;

    /**
     * 扫描的类总数
     */
    private int totalClassesScanned;

    /**
     * 所有违规列表
     */
    private List<Violation> violations;

    /**
     * 按规则统计违规数
     */
    private Map<String, Integer> violationsByRule;

    /**
     * 按严重程度统计违规数
     */
    private Map<String, Integer> violationsBySeverity;

    /**
     * 是否存在 CRITICAL 级别违规
     */
    public boolean hasCritical() {
        return violationsBySeverity != null
                && violationsBySeverity.getOrDefault("CRITICAL", 0) > 0;
    }

    /**
     * 是否存在 HIGH 级别违规
     */
    public boolean hasHigh() {
        return violationsBySeverity != null
                && violationsBySeverity.getOrDefault("HIGH", 0) > 0;
    }

    /**
     * 从违规列表构建统计信息
     */
    public void buildStatistics() {
        violationsByRule = new HashMap<>();
        violationsBySeverity = new HashMap<>();
        if (violations == null) {
            return;
        }
        for (Violation v : violations) {
            violationsByRule.merge(v.getRule(), 1, Integer::sum);
            violationsBySeverity.merge(v.getSeverity(), 1, Integer::sum);
        }
    }
}
