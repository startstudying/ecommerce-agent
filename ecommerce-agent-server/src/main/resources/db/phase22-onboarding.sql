-- ============================================================
-- Phase 22: Merchant Onboarding
-- ============================================================

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `onboarding_progress` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT UNSIGNED NOT NULL COMMENT '店铺ID',
    `step_key` VARCHAR(50) NOT NULL COMMENT '步骤标识',
    `step_name` VARCHAR(100) NOT NULL COMMENT '步骤名称',
    `completed` TINYINT NOT NULL DEFAULT 0 COMMENT '是否完成：0-未完成，1-已完成',
    `completed_at` DATETIME COMMENT '完成时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_step` (`tenant_id`, `shop_id`, `step_key`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_shop_id` (`shop_id`),
    KEY `idx_completed` (`completed`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商户引导进度';

-- 初始化默认步骤（使用 INSERT IGNORE 避免重复）
INSERT IGNORE INTO `onboarding_progress` (`tenant_id`, `shop_id`, `step_key`, `step_name`, `completed`) VALUES
(1, 1, 'shop_info', '完善店铺信息', 0),
(1, 1, 'agent_config', '配置Agent风格', 0),
(1, 1, 'shipping_policy', '设置发货政策', 0),
(1, 1, 'return_policy', '设置退货政策', 0),
(1, 1, 'add_products', '添加商品', 0),
(1, 1, 'add_faq', '添加FAQ知识库', 0),
(1, 1, 'test_agent', '测试Agent', 0);
