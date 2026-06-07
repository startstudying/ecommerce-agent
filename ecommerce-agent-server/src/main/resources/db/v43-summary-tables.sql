-- ============================================================
-- v4.3 CQRS Summary Tables
-- 预聚合汇总表，避免仪表盘和分析页面扫描原始日志表
-- ============================================================

SET NAMES utf8mb4;

-- 商户仪表盘每日汇总
CREATE TABLE IF NOT EXISTS `merchant_dashboard_summary` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT UNSIGNED NOT NULL COMMENT '店铺ID',
    `summary_date` VARCHAR(10) NOT NULL COMMENT '统计日期 yyyy-MM-dd',
    `today_orders` INT NOT NULL DEFAULT 0 COMMENT '今日订单数',
    `today_sales` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '今日销售额',
    `agent_sessions` INT NOT NULL DEFAULT 0 COMMENT 'Agent会话数',
    `auto_replied_count` INT NOT NULL DEFAULT 0 COMMENT '自动回复数',
    `human_takeover_count` INT NOT NULL DEFAULT 0 COMMENT '人工接管数',
    `knowledge_hits` INT NOT NULL DEFAULT 0 COMMENT '知识库命中次数',
    `unresolved_questions` INT NOT NULL DEFAULT 0 COMMENT '未解决问题数',
    `after_sale_count` INT NOT NULL DEFAULT 0 COMMENT '售后工单数',
    `risk_event_count` INT NOT NULL DEFAULT 0 COMMENT '风险事件数',
    `token_usage` INT NOT NULL DEFAULT 0 COMMENT 'Token使用量',
    `satisfaction_rate` DECIMAL(5,2) NOT NULL DEFAULT 0.00 COMMENT '满意度评分',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_shop_date` (`tenant_id`, `shop_id`, `summary_date`),
    KEY `idx_tenant_date` (`tenant_id`, `summary_date`),
    KEY `idx_summary_date` (`summary_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商户仪表盘每日汇总表';

-- AI 指标每日汇总
CREATE TABLE IF NOT EXISTS `ai_metric_daily_summary` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `summary_date` VARCHAR(10) NOT NULL COMMENT '统计日期 yyyy-MM-dd',
    `total_requests` INT NOT NULL DEFAULT 0 COMMENT '总请求数',
    `fast_path_count` INT NOT NULL DEFAULT 0 COMMENT '快速路径请求数',
    `rag_path_count` INT NOT NULL DEFAULT 0 COMMENT 'RAG路径请求数',
    `tool_path_count` INT NOT NULL DEFAULT 0 COMMENT '工具路径请求数',
    `agent_path_count` INT NOT NULL DEFAULT 0 COMMENT 'Agent路径请求数',
    `total_tokens` INT NOT NULL DEFAULT 0 COMMENT '总Token消耗',
    `total_cost` DECIMAL(12,4) NOT NULL DEFAULT 0.0000 COMMENT '总费用',
    `avg_latency_ms` INT NOT NULL DEFAULT 0 COMMENT '平均延迟(毫秒)',
    `model_call_count` INT NOT NULL DEFAULT 0 COMMENT '模型调用次数',
    `model_failure_count` INT NOT NULL DEFAULT 0 COMMENT '模型调用失败次数',
    `tool_call_count` INT NOT NULL DEFAULT 0 COMMENT '工具调用次数',
    `tool_failure_count` INT NOT NULL DEFAULT 0 COMMENT '工具调用失败次数',
    `guardrail_block_count` INT NOT NULL DEFAULT 0 COMMENT '护栏拦截次数',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_date` (`tenant_id`, `summary_date`),
    KEY `idx_summary_date` (`summary_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI指标每日汇总表';

-- 工具调用每日汇总
CREATE TABLE IF NOT EXISTS `tool_call_daily_summary` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `summary_date` VARCHAR(10) NOT NULL COMMENT '统计日期 yyyy-MM-dd',
    `tool_code` VARCHAR(128) NOT NULL COMMENT '工具编码',
    `call_count` INT NOT NULL DEFAULT 0 COMMENT '调用次数',
    `success_count` INT NOT NULL DEFAULT 0 COMMENT '成功次数',
    `failure_count` INT NOT NULL DEFAULT 0 COMMENT '失败次数',
    `avg_latency_ms` INT NOT NULL DEFAULT 0 COMMENT '平均延迟(毫秒)',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_date_tool` (`tenant_id`, `summary_date`, `tool_code`),
    KEY `idx_tenant_date` (`tenant_id`, `summary_date`),
    KEY `idx_summary_date` (`summary_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工具调用每日汇总表';

-- RAG 质量每日汇总
CREATE TABLE IF NOT EXISTS `rag_quality_daily_summary` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `summary_date` VARCHAR(10) NOT NULL COMMENT '统计日期 yyyy-MM-dd',
    `total_searches` INT NOT NULL DEFAULT 0 COMMENT '总检索次数',
    `hit_count` INT NOT NULL DEFAULT 0 COMMENT '命中次数',
    `miss_count` INT NOT NULL DEFAULT 0 COMMENT '未命中次数',
    `hit_rate` DECIMAL(5,4) NOT NULL DEFAULT 0.0000 COMMENT '命中率',
    `avg_result_count` INT NOT NULL DEFAULT 0 COMMENT '平均返回结果数',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_date` (`tenant_id`, `summary_date`),
    KEY `idx_summary_date` (`summary_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='RAG质量每日汇总表';
