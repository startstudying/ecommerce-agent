-- v4.3 数据保留策略表
CREATE TABLE IF NOT EXISTS data_retention_policy (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  table_name VARCHAR(100) NOT NULL UNIQUE,
  retention_days INT NOT NULL,
  date_column VARCHAR(50) NOT NULL DEFAULT 'created_at',
  status_column VARCHAR(50),
  status_value VARCHAR(50),
  enabled TINYINT NOT NULL DEFAULT 1,
  batch_size INT NOT NULL DEFAULT 1000,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据保留策略配置';

INSERT INTO data_retention_policy (table_name, retention_days, date_column, enabled) VALUES
('ai_request_trace', 30, 'created_at', 1),
('ai_model_call_log', 30, 'created_at', 1),
('ai_tool_call_log', 30, 'created_at', 1),
('ai_trace_step', 30, 'created_at', 1),
('guardrail_check_log', 30, 'created_at', 1),
('workflow_run_log', 30, 'created_at', 1),
('workflow_step_log', 30, 'created_at', 1),
('operation_log', 90, 'created_at', 1),
('token_usage_log', 60, 'created_at', 1),
('agent_tool_log', 60, 'created_at', 1),
('event_consumer_log', 14, 'consumed_at', 1),
('ai_cost_daily_summary', 180, 'summary_date', 1),
('ai_quality_feedback', 90, 'created_at', 1),
('risk_event', 365, 'created_at', 1),
('domain_event_outbox', 7, 'created_at', 1)
ON DUPLICATE KEY UPDATE retention_days = VALUES(retention_days);

-- 风险事件长期保留（覆盖默认）
UPDATE data_retention_policy SET retention_days = 365 WHERE table_name = 'risk_event';
