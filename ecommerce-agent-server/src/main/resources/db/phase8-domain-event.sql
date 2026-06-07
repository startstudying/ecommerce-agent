-- Domain Event Outbox 表
CREATE TABLE IF NOT EXISTS domain_event_outbox (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL COMMENT '事件类型',
    aggregate_type VARCHAR(100) NOT NULL COMMENT '聚合类型',
    aggregate_id VARCHAR(100) NOT NULL COMMENT '聚合ID',
    payload JSON NOT NULL COMMENT '事件数据',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0-待处理 1-已处理 2-失败',
    retry_count INT NOT NULL DEFAULT 0 COMMENT '重试次数',
    max_retries INT NOT NULL DEFAULT 3 COMMENT '最大重试次数',
    tenant_id BIGINT COMMENT '租户ID',
    shop_id BIGINT COMMENT '店铺ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at DATETIME COMMENT '处理时间',
    error_message VARCHAR(500) COMMENT '错误信息',
    INDEX idx_status_created (status, created_at),
    INDEX idx_aggregate (aggregate_type, aggregate_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='领域事件发件箱';
