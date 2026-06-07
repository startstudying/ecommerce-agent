-- ============================================================
-- 业务表添加多租户字段
-- 所有业务表需要添加 tenant_id 和 shop_id 字段
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 第一部分：用户相关表
-- ============================================================

-- 用户表添加租户字段
ALTER TABLE `user`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD COLUMN `source` VARCHAR(32) DEFAULT 'PLATFORM' COMMENT '来源：PLATFORM-平台注册，TENANT-租户导入' AFTER `avatar_url`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_user` (`tenant_id`, `shop_id`, `status`);

-- 用户地址表
ALTER TABLE `user_address`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- ============================================================
-- 第二部分：商品相关表
-- ============================================================

-- 商品分类表 - 分类需要按租户/店铺隔离
ALTER TABLE `product_category`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_level` (`tenant_id`, `shop_id`, `category_level`);

-- 商品表 - 已有 merchant_id，改为 tenant_id 和 shop_id
ALTER TABLE `product`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_status` (`tenant_id`, `shop_id`, `status`),
ADD INDEX `idx_tenant_recommend` (`tenant_id`, `shop_id`, `is_recommend`, `status`);

-- 迁移数据：将 merchant_id 映射到 shop_id
-- UPDATE product SET shop_id = merchant_id WHERE merchant_id IS NOT NULL;

-- SKU表
ALTER TABLE `product_sku`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- 商品评价表
ALTER TABLE `product_review`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- 库存表
ALTER TABLE `inventory`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- ============================================================
-- 第三部分：交易相关表
-- ============================================================

-- 购物车表
ALTER TABLE `cart`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- 购物车商品项表
ALTER TABLE `cart_item`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- 优惠券表
ALTER TABLE `coupon`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_status` (`tenant_id`, `shop_id`, `status`);

-- 用户优惠券表
ALTER TABLE `coupon_user`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- 订单草稿表
ALTER TABLE `order_draft`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_status` (`tenant_id`, `shop_id`, `status`),
ADD INDEX `idx_tenant_user` (`tenant_id`, `shop_id`, `user_id`);

-- 订单草稿明细表
ALTER TABLE `order_draft_item`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- 正式订单表
ALTER TABLE `sales_order`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_status` (`tenant_id`, `shop_id`, `order_status`),
ADD INDEX `idx_tenant_payment` (`tenant_id`, `shop_id`, `payment_status`),
ADD INDEX `idx_tenant_time` (`tenant_id`, `shop_id`, `created_at`);

-- 订单明细表
ALTER TABLE `sales_order_item`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- 支付记录表
ALTER TABLE `payment`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_status` (`tenant_id`, `shop_id`, `payment_status`);

-- ============================================================
-- 第四部分：履约售后相关表
-- ============================================================

-- 物流表
ALTER TABLE `logistics`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- 物流轨迹表
ALTER TABLE `logistics_trace`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- 售后表
ALTER TABLE `after_sale`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_status` (`tenant_id`, `shop_id`, `status`);

-- 售后记录表
ALTER TABLE `after_sale_record`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- ============================================================
-- 第五部分：Agent相关表
-- ============================================================

-- Agent会话表
ALTER TABLE `agent_session`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_user` (`tenant_id`, `shop_id`, `user_id`),
ADD INDEX `idx_tenant_status` (`tenant_id`, `shop_id`, `status`);

-- Agent消息表
ALTER TABLE `agent_message`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_session` (`tenant_id`, `shop_id`, `session_id`);

-- Agent长期记忆表
ALTER TABLE `agent_memory`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_user` (`tenant_id`, `shop_id`, `user_id`);

-- Agent工具调用日志表
ALTER TABLE `agent_tool_log`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_tool` (`tenant_id`, `shop_id`, `tool_name`),
ADD INDEX `idx_tenant_created` (`tenant_id`, `shop_id`, `created_at`);

-- Agent审计日志表
ALTER TABLE `agent_audit_log`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_type` (`tenant_id`, `shop_id`, `audit_type`);

-- Token消耗日志表 - 已经有这个表，添加租户字段
ALTER TABLE `token_usage_log`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_billing` (`tenant_id`, `shop_id`, `billing_date`),
ADD INDEX `idx_tenant_model` (`tenant_id`, `shop_id`, `model`);

-- ============================================================
-- 第六部分：其他表
-- ============================================================

-- 操作日志表
ALTER TABLE `operation_log`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`);

-- 风险事件表
ALTER TABLE `risk_event`
ADD COLUMN `tenant_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '租户ID' AFTER `id`,
ADD COLUMN `shop_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '店铺ID' AFTER `tenant_id`,
ADD INDEX `idx_tenant_id` (`tenant_id`),
ADD INDEX `idx_shop_id` (`shop_id`),
ADD INDEX `idx_tenant_level` (`tenant_id`, `shop_id`, `risk_level`),
ADD INDEX `idx_tenant_status` (`tenant_id`, `shop_id`, `status`);

-- ============================================================
-- 第七部分：回填现有数据的多租户字段
-- ============================================================

-- 用户相关表
UPDATE `user` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `user_address` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;

-- 商品相关表
UPDATE `product_category` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `product` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `product_sku` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `product_review` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `inventory` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;

-- 交易相关表
UPDATE `cart` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `cart_item` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `coupon` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `coupon_user` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `order_draft` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `order_draft_item` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `sales_order` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `sales_order_item` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `payment` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;

-- 履约售后相关表
UPDATE `logistics` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `logistics_trace` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `after_sale` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `after_sale_record` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;

-- Agent相关表
UPDATE `agent_session` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `agent_message` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `agent_memory` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `agent_tool_log` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `agent_audit_log` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `token_usage_log` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;

-- 其他表
UPDATE `operation_log` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;
UPDATE `risk_event` SET `tenant_id` = 1, `shop_id` = 1 WHERE `tenant_id` IS NULL;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 添加外键约束（可选，根据性能考虑）
-- ============================================================

-- 注意：生产环境大表添加外键需要谨慎，建议先确认数据一致性
-- 这里仅添加示例，实际部署时根据情况调整

-- ALTER TABLE `product` ADD CONSTRAINT `fk_product_tenant`
-- FOREIGN KEY (`tenant_id`) REFERENCES `tenant` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE;

-- ALTER TABLE `product` ADD CONSTRAINT `fk_product_shop`
-- FOREIGN KEY (`shop_id`) REFERENCES `shop` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE;
