-- v4.3 Outbox Hardening
-- Adds dead letter support, retry scheduling, schema versioning, and consumer audit log

ALTER TABLE domain_event_outbox
  ADD COLUMN event_schema_version INT DEFAULT 1 COMMENT '事件 schema 版本',
  ADD COLUMN dead_letter_reason VARCHAR(500) COMMENT '死信原因',
  ADD COLUMN next_retry_at DATETIME COMMENT '下次重试时间',
  ADD INDEX idx_status_retry (status, next_retry_at),
  ADD INDEX idx_event_type (event_type);

CREATE TABLE IF NOT EXISTS event_consumer_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  event_id BIGINT NOT NULL,
  event_type VARCHAR(100) NOT NULL,
  handler_name VARCHAR(100) NOT NULL,
  success TINYINT NOT NULL DEFAULT 0,
  error_message VARCHAR(500),
  latency_ms INT DEFAULT 0,
  consumed_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_event_id (event_id),
  INDEX idx_consumed_at (consumed_at)
) COMMENT '事件消费审计日志';
