package com.ecommerce.agent.retention;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据保留策略服务
 * 根据配置的保留策略清理过期数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataRetentionService {

    private final DataRetentionPolicyMapper policyMapper;
    private final JdbcTemplate jdbcTemplate;
    private final OperationLogService operationLogService;

    /**
     * 获取指定表的保留策略
     */
    public DataRetentionPolicy getPolicy(String tableName) {
        return policyMapper.selectOne(
                new LambdaQueryWrapper<DataRetentionPolicy>()
                        .eq(DataRetentionPolicy::getTableName, tableName));
    }

    /**
     * 列出所有保留策略
     */
    public List<DataRetentionPolicy> listPolicies() {
        return policyMapper.selectList(null);
    }

    /**
     * 更新策略的保留天数
     */
    public void updatePolicy(String tableName, Integer retentionDays) {
        DataRetentionPolicy policy = getPolicy(tableName);
        if (policy == null) {
            throw new IllegalArgumentException("未找到表 [" + tableName + "] 的保留策略");
        }
        policy.setRetentionDays(retentionDays);
        policyMapper.updateById(policy);
        log.info("更新数据保留策略: table={}, retentionDays={}", tableName, retentionDays);
        operationLogService.log("DATA_RETENTION", "UPDATE_POLICY",
                "更新保留策略: " + tableName + " -> " + retentionDays + "天");
    }

    /**
     * 预估指定表的影响行数（不实际删除）
     */
    public Map<String, Object> dryRun(String tableName) {
        DataRetentionPolicy policy = getPolicy(tableName);
        if (policy == null) {
            throw new IllegalArgumentException("未找到表 [" + tableName + "] 的保留策略");
        }
        if (policy.getEnabled() != 1) {
            throw new IllegalStateException("表 [" + tableName + "] 的保留策略已禁用");
        }

        String sql = buildCountSql(policy);
        Long count = jdbcTemplate.queryForObject(sql, Long.class);

        Map<String, Object> result = new HashMap<>();
        result.put("tableName", tableName);
        result.put("retentionDays", policy.getRetentionDays());
        result.put("estimatedRows", count != null ? count : 0);
        result.put("sql", sql);
        return result;
    }

    /**
     * 预估所有启用策略的影响
     */
    public List<Map<String, Object>> dryRunAll() {
        List<DataRetentionPolicy> policies = listPolicies();
        List<Map<String, Object>> results = new ArrayList<>();
        for (DataRetentionPolicy policy : policies) {
            if (policy.getEnabled() != 1) {
                continue;
            }
            try {
                results.add(dryRun(policy.getTableName()));
            } catch (Exception e) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("tableName", policy.getTableName());
                errorResult.put("error", e.getMessage());
                results.add(errorResult);
            }
        }
        return results;
    }

    /**
     * 执行指定表的数据清理
     */
    public Map<String, Object> cleanup(String tableName) {
        DataRetentionPolicy policy = getPolicy(tableName);
        if (policy == null) {
            throw new IllegalArgumentException("未找到表 [" + tableName + "] 的保留策略");
        }
        if (policy.getEnabled() != 1) {
            throw new IllegalStateException("表 [" + tableName + "] 的保留策略已禁用");
        }

        int totalDeleted = 0;
        int batchSize = policy.getBatchSize() != null ? policy.getBatchSize() : 1000;

        log.info("开始数据清理: table={}, retentionDays={}, batchSize={}",
                tableName, policy.getRetentionDays(), batchSize);

        while (true) {
            String deleteSql = buildDeleteSql(policy, batchSize);
            int deleted = jdbcTemplate.update(deleteSql);
            totalDeleted += deleted;

            if (deleted > 0) {
                log.info("数据清理批次完成: table={}, deleted={}, totalDeleted={}",
                        tableName, deleted, totalDeleted);
            }

            if (deleted < batchSize) {
                break;
            }
        }

        log.info("数据清理完成: table={}, totalDeleted={}", tableName, totalDeleted);
        operationLogService.log("DATA_RETENTION", "CLEANUP",
                "清理表 " + tableName + " 共删除 " + totalDeleted + " 行");

        Map<String, Object> result = new HashMap<>();
        result.put("tableName", tableName);
        result.put("totalDeleted", totalDeleted);
        result.put("retentionDays", policy.getRetentionDays());
        return result;
    }

    /**
     * 执行所有启用策略的数据清理
     */
    public List<Map<String, Object>> cleanupAll() {
        List<DataRetentionPolicy> policies = listPolicies();
        List<Map<String, Object>> results = new ArrayList<>();
        for (DataRetentionPolicy policy : policies) {
            if (policy.getEnabled() != 1) {
                continue;
            }
            try {
                results.add(cleanup(policy.getTableName()));
            } catch (Exception e) {
                log.error("数据清理失败: table={}", policy.getTableName(), e);
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("tableName", policy.getTableName());
                errorResult.put("error", e.getMessage());
                results.add(errorResult);
            }
        }
        return results;
    }

    /**
     * 构建 COUNT 查询 SQL
     */
    private String buildCountSql(DataRetentionPolicy policy) {
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT COUNT(*) FROM `").append(sanitizeTableName(policy.getTableName())).append("`");
        sb.append(" WHERE `").append(sanitizeColumnName(policy.getDateColumn())).append("`");
        sb.append(" < DATE_SUB(NOW(), INTERVAL ").append(policy.getRetentionDays()).append(" DAY)");

        if (policy.getStatusColumn() != null && policy.getStatusValue() != null) {
            sb.append(" AND `").append(sanitizeColumnName(policy.getStatusColumn())).append("`");
            sb.append(" = '").append(sanitizeValue(policy.getStatusValue())).append("'");
        }

        return sb.toString();
    }

    /**
     * 构建 DELETE 查询 SQL（带 LIMIT）
     */
    private String buildDeleteSql(DataRetentionPolicy policy, int batchSize) {
        StringBuilder sb = new StringBuilder();
        sb.append("DELETE FROM `").append(sanitizeTableName(policy.getTableName())).append("`");
        sb.append(" WHERE `").append(sanitizeColumnName(policy.getDateColumn())).append("`");
        sb.append(" < DATE_SUB(NOW(), INTERVAL ").append(policy.getRetentionDays()).append(" DAY)");

        if (policy.getStatusColumn() != null && policy.getStatusValue() != null) {
            sb.append(" AND `").append(sanitizeColumnName(policy.getStatusColumn())).append("`");
            sb.append(" = '").append(sanitizeValue(policy.getStatusValue())).append("'");
        }

        sb.append(" LIMIT ").append(batchSize);

        return sb.toString();
    }

    /**
     * 表名白名单校验，防止 SQL 注入
     */
    private String sanitizeTableName(String tableName) {
        if (!tableName.matches("^[a-zA-Z0-9_]+$")) {
            throw new IllegalArgumentException("非法表名: " + tableName);
        }
        return tableName;
    }

    /**
     * 列名白名单校验，防止 SQL 注入
     */
    private String sanitizeColumnName(String columnName) {
        if (!columnName.matches("^[a-zA-Z0-9_]+$")) {
            throw new IllegalArgumentException("非法列名: " + columnName);
        }
        return columnName;
    }

    /**
     * 值校验，防止 SQL 注入
     */
    private String sanitizeValue(String value) {
        return value.replace("'", "''");
    }
}
