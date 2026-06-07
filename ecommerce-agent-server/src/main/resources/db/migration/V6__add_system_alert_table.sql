-- 系统告警表
CREATE TABLE IF NOT EXISTS `system_alert` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `alert_type` VARCHAR(32) NOT NULL COMMENT '告警类型: MODEL_FAILURE/TOOL_FAILURE/RISK_EVENT/TOKEN_ANOMALY/DB_ERROR/REDIS_ERROR',
    `level` VARCHAR(16) NOT NULL COMMENT '告警级别: INFO/WARNING/CRITICAL',
    `title` VARCHAR(255) NOT NULL COMMENT '告警标题',
    `content` TEXT COMMENT '告警详情',
    `status` VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/RESOLVED/IGNORED',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `handled_at` DATETIME DEFAULT NULL COMMENT '处理时间',
    `handled_by` VARCHAR(64) DEFAULT NULL COMMENT '处理人',
    PRIMARY KEY (`id`),
    KEY `idx_alert_type` (`alert_type`),
    KEY `idx_level` (`level`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统告警表';
