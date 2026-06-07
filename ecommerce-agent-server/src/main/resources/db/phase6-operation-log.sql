-- Phase 6: 高风险操作命令模式 - operation_log 索引增强
-- 为命令模式的审计日志查询优化索引

-- 按模块+操作类型查询（CommandBus 审计日志）
ALTER TABLE `operation_log` ADD INDEX IF NOT EXISTS `idx_operation_type_created` (`operation_type`, `created_at`);

-- 按创建时间查询（定时清理、报表统计）
ALTER TABLE `operation_log` ADD INDEX IF NOT EXISTS `idx_created_at` (`created_at`);

-- 按用户+时间维度查询
ALTER TABLE `operation_log` ADD INDEX IF NOT EXISTS `idx_user_operation` (`user_id`, `operation_type`, `created_at`);
