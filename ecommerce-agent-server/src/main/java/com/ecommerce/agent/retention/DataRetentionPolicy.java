package com.ecommerce.agent.retention;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据保留策略实体
 * 配置各表的数据保留天数和清理规则
 */
@Data
@TableName("data_retention_policy")
public class DataRetentionPolicy {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 表名 */
    private String tableName;

    /** 保留天数 */
    private Integer retentionDays;

    /** 日期列名 (如 created_at) */
    private String dateColumn;

    /** 状态列名 (可选，如 status) */
    private String statusColumn;

    /** 只清理特定状态 (可选) */
    private String statusValue;

    /** 0-禁用 1-启用 */
    private Integer enabled;

    /** 每批删除行数，默认 1000 */
    private Integer batchSize;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
