-- ============================================================
-- 商业化 SaaS 多租户扩展表
-- Database: ecommerce_agent
-- MySQL Version: 8.0+
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 第一部分：多租户核心表
-- ============================================================

-- 租户/商户表
DROP TABLE IF EXISTS `tenant`;
CREATE TABLE `tenant` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_code` VARCHAR(64) NOT NULL COMMENT '租户编码（唯一标识）',
    `tenant_name` VARCHAR(128) NOT NULL COMMENT '租户名称',
    `tenant_type` TINYINT NOT NULL DEFAULT 1 COMMENT '租户类型：1-企业，2-个人',
    `contact_name` VARCHAR(64) DEFAULT NULL COMMENT '联系人姓名',
    `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系人电话',
    `contact_email` VARCHAR(128) DEFAULT NULL COMMENT '联系人邮箱',
    `business_license` VARCHAR(255) DEFAULT NULL COMMENT '营业执照号',
    `legal_person` VARCHAR(64) DEFAULT NULL COMMENT '法人姓名',
    `logo_url` VARCHAR(500) DEFAULT NULL COMMENT '企业Logo',
    `domain` VARCHAR(128) DEFAULT NULL COMMENT '自定义域名',
    `api_key` VARCHAR(128) DEFAULT NULL COMMENT 'API密钥（加密存储）',
    `api_secret` VARCHAR(255) DEFAULT NULL COMMENT 'API密钥密文',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用，2-审核中，3-已过期',
    `is_platform` TINYINT NOT NULL DEFAULT 0 COMMENT '是否平台租户：0-否，1-是',
    `current_plan_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '当前套餐ID',
    `plan_expire_at` DATETIME DEFAULT NULL COMMENT '套餐到期时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_code` (`tenant_code`),
    UNIQUE KEY `uk_domain` (`domain`),
    UNIQUE KEY `uk_api_key` (`api_key`),
    KEY `idx_status` (`status`),
    KEY `idx_plan_expire` (`plan_expire_at`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户/商户表';

-- 租户员工表
DROP TABLE IF EXISTS `tenant_user`;
CREATE TABLE `tenant_user` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `nickname_in_tenant` VARCHAR(64) DEFAULT NULL COMMENT '租户内昵称',
    `role` VARCHAR(32) NOT NULL DEFAULT 'STAFF' COMMENT '角色：OWNER-所有者，ADMIN-管理员，STAFF-员工',
    `permissions` JSON DEFAULT NULL COMMENT '权限列表',
    `is_default_shop` TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认店铺员工：0-否，1-是',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `joined_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_user` (`tenant_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_tenant_user_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `tenant` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_tenant_user_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户员工表';

-- 店铺表
DROP TABLE IF EXISTS `shop`;
CREATE TABLE `shop` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_code` VARCHAR(64) NOT NULL COMMENT '店铺编码',
    `shop_name` VARCHAR(128) NOT NULL COMMENT '店铺名称',
    `shop_type` TINYINT NOT NULL DEFAULT 1 COMMENT '店铺类型：1-自营，2-入驻',
    `logo_url` VARCHAR(500) DEFAULT NULL COMMENT '店铺Logo',
    `banner_url` VARCHAR(500) DEFAULT NULL COMMENT '店铺横幅',
    `description` TEXT DEFAULT NULL COMMENT '店铺描述',
    `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '客服电话',
    `contact_email` VARCHAR(128) DEFAULT NULL COMMENT '客服邮箱',
    `business_hours` VARCHAR(128) DEFAULT NULL COMMENT '营业时间',
    `address` VARCHAR(500) DEFAULT NULL COMMENT '店铺地址',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-关闭，1-营业中，2-装修中',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
    `is_main` TINYINT NOT NULL DEFAULT 0 COMMENT '是否主店铺：0-否，1-是',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_shop_code` (`shop_code`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_status` (`status`),
    KEY `idx_is_main` (`is_main`),
    CONSTRAINT `fk_shop_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `tenant` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='店铺表';

-- 店铺配置表
DROP TABLE IF EXISTS `shop_config`;
CREATE TABLE `shop_config` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `shop_id` BIGINT UNSIGNED NOT NULL COMMENT '店铺ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    -- Agent 配置
    `agent_enabled` TINYINT NOT NULL DEFAULT 1 COMMENT 'Agent是否启用：0-禁用，1-启用',
    `agent_welcome_message` VARCHAR(500) DEFAULT '你好！我是您的智能购物助手，有什么可以帮您的吗？' COMMENT '欢迎语',
    `agent_style` VARCHAR(32) DEFAULT 'FRIENDLY' COMMENT 'Agent风格：FRIENDLY-友好，PROFESSIONAL-专业，CONCISE-简洁',
    `agent_system_prompt` TEXT DEFAULT NULL COMMENT '自定义Agent系统Prompt',
    `auto_create_draft` TINYINT NOT NULL DEFAULT 0 COMMENT '是否自动创建订单草稿：0-否，1-是',
    `auto_recommend_product` TINYINT NOT NULL DEFAULT 1 COMMENT '是否自动推荐商品：0-否，1-是',
    `enable_after_sale` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用售后：0-否，1-是',
    -- 业务政策
    `return_policy` TEXT DEFAULT NULL COMMENT '退货政策',
    `exchange_policy` TEXT DEFAULT NULL COMMENT '换货政策',
    `shipping_policy` TEXT DEFAULT NULL COMMENT '发货政策',
    `default_shipping_time` VARCHAR(64) DEFAULT '48小时内发货' COMMENT '默认发货时效',
    `default_return_days` INT DEFAULT 7 COMMENT '默认退货天数',
    -- 人工客服配置
    `manual_service_enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '人工客服是否启用：0-否，1-是',
    `manual_service_wechat` VARCHAR(64) DEFAULT NULL COMMENT '客服微信号',
    `manual_service_phone` VARCHAR(20) DEFAULT NULL COMMENT '客服电话',
    `manual_service_hours` VARCHAR(128) DEFAULT '9:00-18:00' COMMENT '人工服务时间',
    `escalation_threshold` TINYINT DEFAULT 3 COMMENT '转人工阈值（连续失败次数）',
    `escalation_amount` DECIMAL(12,2) DEFAULT 500.00 COMMENT '大额订单转人工金额阈值',
    -- 外观配置
    `primary_color` VARCHAR(16) DEFAULT '#1677ff' COMMENT '主题色',
    `chat_background` VARCHAR(500) DEFAULT NULL COMMENT '聊天背景图',
    `custom_css` TEXT DEFAULT NULL COMMENT '自定义CSS',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_shop_id` (`shop_id`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_agent_enabled` (`agent_enabled`),
    CONSTRAINT `fk_shop_config_shop` FOREIGN KEY (`shop_id`) REFERENCES `shop` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_shop_config_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `tenant` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='店铺配置表';

-- ============================================================
-- 第二部分：套餐计费系统
-- ============================================================

-- 套餐表
DROP TABLE IF EXISTS `package_plan`;
CREATE TABLE `package_plan` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `plan_code` VARCHAR(64) NOT NULL COMMENT '套餐编码',
    `plan_name` VARCHAR(128) NOT NULL COMMENT '套餐名称',
    `plan_type` TINYINT NOT NULL DEFAULT 1 COMMENT '套餐类型：1-基础版，2-专业版，3-企业版',
    `description` TEXT DEFAULT NULL COMMENT '套餐描述',
    `price_monthly` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '月付价格',
    `price_yearly` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '年付价格',
    `billing_cycle` VARCHAR(16) DEFAULT 'MONTHLY' COMMENT '计费周期：MONTHLY-月付，YEARLY-年付',
    -- 额度限制
    `max_agent_chats` INT NOT NULL DEFAULT 1000 COMMENT '每月Agent对话次数',
    `max_tokens` BIGINT NOT NULL DEFAULT 1000000 COMMENT '每月Token数',
    `max_shops` INT NOT NULL DEFAULT 1 COMMENT '最大店铺数',
    `max_staff` INT NOT NULL DEFAULT 3 COMMENT '最大员工数',
    `max_products` INT NOT NULL DEFAULT 100 COMMENT '最大商品数',
    `max_storage_gb` INT DEFAULT 10 COMMENT '存储空间(GB)',
    -- 功能开关
    `features` JSON DEFAULT NULL COMMENT '功能列表（JSON）',
    `allowed_tools` JSON DEFAULT NULL COMMENT '允许使用的工具',
    `support_level` VARCHAR(32) DEFAULT 'COMMUNITY' COMMENT '支持级别：COMMUNITY-社区，STANDARD-标准，PRIORITY-优先，ENTERPRISE-企业专属',
    -- 状态
    `is_public` TINYINT NOT NULL DEFAULT 1 COMMENT '是否公开：0-内部，1-公开',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_plan_code` (`plan_code`),
    KEY `idx_plan_type` (`plan_type`),
    KEY `idx_is_public` (`is_public`),
    KEY `idx_status` (`status`),
    KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='套餐表';

-- 订阅表
DROP TABLE IF EXISTS `subscription`;
CREATE TABLE `subscription` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `plan_id` BIGINT UNSIGNED NOT NULL COMMENT '套餐ID',
    `subscription_no` VARCHAR(64) NOT NULL COMMENT '订阅编号',
    `billing_cycle` VARCHAR(16) NOT NULL DEFAULT 'MONTHLY' COMMENT '计费周期：MONTHLY-月付，YEARLY-年付',
    `amount` DECIMAL(12,2) NOT NULL COMMENT '订阅金额',
    `currency` VARCHAR(8) DEFAULT 'CNY' COMMENT '货币',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-生效中，2-已过期，3-已取消，4-暂停',
    `start_date` DATE NOT NULL COMMENT '开始日期',
    `end_date` DATE NOT NULL COMMENT '结束日期',
    `auto_renew` TINYINT NOT NULL DEFAULT 1 COMMENT '是否自动续费：0-否，1-是',
    `cancelled_at` DATETIME DEFAULT NULL COMMENT '取消时间',
    `cancel_reason` VARCHAR(255) DEFAULT NULL COMMENT '取消原因',
    `last_billing_at` DATETIME DEFAULT NULL COMMENT '上次计费时间',
    `next_billing_at` DATETIME NOT NULL COMMENT '下次计费时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_subscription_no` (`subscription_no`),
    UNIQUE KEY `uk_tenant_active` (`tenant_id`, `status`),
    KEY `idx_plan_id` (`plan_id`),
    KEY `idx_status` (`status`),
    KEY `idx_end_date` (`end_date`),
    KEY `idx_next_billing` (`next_billing_at`),
    CONSTRAINT `fk_subscription_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `tenant` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_subscription_plan` FOREIGN KEY (`plan_id`) REFERENCES `package_plan` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订阅表';

-- 用量记录表
DROP TABLE IF EXISTS `usage_record`;
CREATE TABLE `usage_record` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '店铺ID',
    `usage_type` VARCHAR(32) NOT NULL COMMENT '用量类型：AGENT_CHAT-对话，TOKEN-Token消耗，TOOL_CALL-工具调用，ORDER_DRAFT-订单草稿，STORAGE-存储',
    `usage_count` INT NOT NULL DEFAULT 1 COMMENT '用量计数',
    `usage_amount` DECIMAL(12,4) DEFAULT 0.0000 COMMENT '用量金额（可选）',
    `period` VARCHAR(16) NOT NULL COMMENT '统计周期：2024-01',
    `related_session_id` VARCHAR(64) DEFAULT NULL COMMENT '关联会话ID',
    `related_user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联用户ID',
    `metadata` JSON DEFAULT NULL COMMENT '元数据',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_shop_id` (`shop_id`),
    KEY `idx_usage_type` (`usage_type`),
    KEY `idx_period` (`period`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_tenant_period_type` (`tenant_id`, `period`, `usage_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用量记录表';

-- 计费订单表
DROP TABLE IF EXISTS `billing_order`;
CREATE TABLE `billing_order` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `subscription_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联订阅ID',
    `order_type` TINYINT NOT NULL DEFAULT 1 COMMENT '订单类型：1-套餐订阅，2-增值服务，3-超额用量',
    `amount` DECIMAL(12,2) NOT NULL COMMENT '订单金额',
    `discount_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '优惠金额',
    `payable_amount` DECIMAL(12,2) NOT NULL COMMENT '应付金额',
    `paid_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '实付金额',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待支付，1-已支付，2-已取消，3-已退款',
    `payment_method` VARCHAR(32) DEFAULT NULL COMMENT '支付方式',
    `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `payment_no` VARCHAR(128) DEFAULT NULL COMMENT '第三方支付单号',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '订单描述',
    `period_start` DATE DEFAULT NULL COMMENT '计费周期开始',
    `period_end` DATE DEFAULT NULL COMMENT '计费周期结束',
    `invoice_status` TINYINT DEFAULT 0 COMMENT '发票状态：0-未开票，1-已申请，2-已开票',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_subscription_id` (`subscription_id`),
    KEY `idx_status` (`status`),
    KEY `idx_payment_time` (`payment_time`),
    CONSTRAINT `fk_billing_order_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `tenant` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_billing_order_subscription` FOREIGN KEY (`subscription_id`) REFERENCES `subscription` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='计费订单表';

-- ============================================================
-- 第三部分：知识库系统
-- ============================================================

-- 知识库分类表
DROP TABLE IF EXISTS `knowledge_category`;
CREATE TABLE `knowledge_category` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT UNSIGNED NOT NULL COMMENT '店铺ID',
    `parent_id` BIGINT UNSIGNED DEFAULT 0 COMMENT '父分类ID',
    `category_name` VARCHAR(128) NOT NULL COMMENT '分类名称',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_shop_id` (`shop_id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识库分类表';

-- 知识库条目表
DROP TABLE IF EXISTS `knowledge_item`;
CREATE TABLE `knowledge_item` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT UNSIGNED NOT NULL COMMENT '店铺ID',
    `category_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '分类ID',
    `item_type` TINYINT NOT NULL DEFAULT 1 COMMENT '条目类型：1-FAQ，2-政策，3-话术，4-商品知识',
    `title` VARCHAR(255) NOT NULL COMMENT '标题',
    `question` TEXT DEFAULT NULL COMMENT '问题（FAQ类型）',
    `answer` TEXT NOT NULL COMMENT '答案/内容',
    `keywords` VARCHAR(500) DEFAULT NULL COMMENT '关键词',
    `hit_count` INT NOT NULL DEFAULT 0 COMMENT '命中次数',
    `priority` INT NOT NULL DEFAULT 0 COMMENT '优先级',
    `effective_time` DATETIME DEFAULT NULL COMMENT '生效时间',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用，2-草稿',
    `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人',
    `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_shop_id` (`shop_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_item_type` (`item_type`),
    KEY `idx_status` (`status`),
    KEY `idx_keywords` (`keywords`),
    FULLTEXT KEY `ft_title_answer` (`title`, `answer`),
    CONSTRAINT `fk_knowledge_item_category` FOREIGN KEY (`category_id`) REFERENCES `knowledge_category` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识库条目表';

-- ============================================================
-- 第四部分：人工客服系统
-- ============================================================

-- 客服工单表
DROP TABLE IF EXISTS `customer_service_ticket`;
CREATE TABLE `customer_service_ticket` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `ticket_no` VARCHAR(64) NOT NULL COMMENT '工单编号',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT UNSIGNED NOT NULL COMMENT '店铺ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `session_id` VARCHAR(64) DEFAULT NULL COMMENT '关联会话ID',
    `source` VARCHAR(32) NOT NULL DEFAULT 'AGENT' COMMENT '来源：USER-用户要求，AGENT-AI转人工，SYSTEM-系统触发，RISK-风控触发',
    `ticket_type` TINYINT NOT NULL DEFAULT 1 COMMENT '工单类型：1-咨询，2-投诉，3-售后，4-其他',
    `priority` TINYINT NOT NULL DEFAULT 2 COMMENT '优先级：1-低，2-中，3-高，4-紧急',
    `subject` VARCHAR(255) NOT NULL COMMENT '主题',
    `description` TEXT DEFAULT NULL COMMENT '描述',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-待处理，2-处理中，3-待回复，4-已解决，5-已关闭',
    `assigned_to` BIGINT UNSIGNED DEFAULT NULL COMMENT '分配给的客服ID',
    `assigned_at` DATETIME DEFAULT NULL COMMENT '分配时间',
    `started_at` DATETIME DEFAULT NULL COMMENT '开始处理时间',
    `resolved_at` DATETIME DEFAULT NULL COMMENT '解决时间',
    `closed_at` DATETIME DEFAULT NULL COMMENT '关闭时间',
    `satisfaction` TINYINT DEFAULT NULL COMMENT '满意度：1-5星',
    `satisfaction_comment` TEXT DEFAULT NULL COMMENT '满意度评价',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ticket_no` (`ticket_no`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_shop_id` (`shop_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_status` (`status`),
    KEY `idx_assigned_to` (`assigned_to`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客服工单表';

-- 工单消息表
DROP TABLE IF EXISTS `ticket_message`;
CREATE TABLE `ticket_message` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `ticket_id` BIGINT UNSIGNED NOT NULL COMMENT '工单ID',
    `sender_type` TINYINT NOT NULL COMMENT '发送者类型：1-用户，2-客服，3-系统',
    `sender_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '发送者ID',
    `sender_name` VARCHAR(64) DEFAULT NULL COMMENT '发送者名称',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `content_type` VARCHAR(32) DEFAULT 'TEXT' COMMENT '内容类型：TEXT-文本，IMAGE-图片，FILE-文件',
    `attachments` JSON DEFAULT NULL COMMENT '附件',
    `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0-否，1-是',
    `read_at` DATETIME DEFAULT NULL COMMENT '阅读时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_ticket_id` (`ticket_id`),
    KEY `idx_sender_type` (`sender_type`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_ticket_message_ticket` FOREIGN KEY (`ticket_id`) REFERENCES `customer_service_ticket` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单消息表';

-- ============================================================
-- 第五部分：平台运营表
-- ============================================================

-- 平台公告表
DROP TABLE IF EXISTS `platform_notice`;
CREATE TABLE `platform_notice` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(255) NOT NULL COMMENT '标题',
    `content` TEXT NOT NULL COMMENT '内容',
    `notice_type` TINYINT NOT NULL DEFAULT 1 COMMENT '公告类型：1-系统公告，2-功能更新，3-维护通知，4-活动通知',
    `target` VARCHAR(32) DEFAULT 'ALL' COMMENT '目标受众：ALL-全部，TENANT-租户，ADMIN-管理员',
    `is_top` TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-草稿，1-已发布，2-已下线',
    `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_notice_type` (`notice_type`),
    KEY `idx_target` (`target`),
    KEY `idx_status` (`status`),
    KEY `idx_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='平台公告表';

-- 平台系统配置表
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `config_key` VARCHAR(128) NOT NULL COMMENT '配置键',
    `config_value` TEXT NOT NULL COMMENT '配置值',
    `value_type` VARCHAR(32) DEFAULT 'STRING' COMMENT '值类型：STRING，JSON，NUMBER，BOOLEAN',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '配置说明',
    `category` VARCHAR(64) DEFAULT 'GENERAL' COMMENT '配置分类',
    `is_editable` TINYINT NOT NULL DEFAULT 1 COMMENT '是否可编辑：0-否，1-是',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='平台系统配置表';

-- ============================================================
-- 第七部分：RAG知识库文档系统
-- ============================================================

-- 知识库文档表
DROP TABLE IF EXISTS `kb_document`;
CREATE TABLE `kb_document` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT UNSIGNED NOT NULL COMMENT '店铺ID',
    `kb_id` BIGINT UNSIGNED NOT NULL COMMENT '知识库ID',
    `doc_name` VARCHAR(255) NOT NULL COMMENT '文档名称',
    `file_type` VARCHAR(32) COMMENT '文件类型',
    `file_size` BIGINT COMMENT '文件大小(字节)',
    `storage_path` VARCHAR(512) COMMENT '存储路径',
    `status` VARCHAR(32) NOT NULL DEFAULT 'UPLOADED' COMMENT '状态：UPLOADED-已上传,PARSING-解析中,INDEXING-索引中,ACTIVE-可检索,FAILED-失败,DISABLED-已停用,DELETED-已删除',
    `version` INT NOT NULL DEFAULT 1 COMMENT '版本号',
    `chunk_count` INT NOT NULL DEFAULT 0 COMMENT '分块数量',
    `error_message` TEXT COMMENT '错误信息',
    `uploaded_by` BIGINT UNSIGNED COMMENT '上传人ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_tenant_shop` (`tenant_id`, `shop_id`),
    KEY `idx_kb_id` (`kb_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识库文档表';

-- 知识库索引任务表
DROP TABLE IF EXISTS `kb_index_task`;
CREATE TABLE `kb_index_task` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT UNSIGNED NOT NULL COMMENT '店铺ID',
    `doc_id` BIGINT UNSIGNED NOT NULL COMMENT '文档ID',
    `task_type` VARCHAR(32) NOT NULL COMMENT '任务类型：CREATE_INDEX-创建索引,REINDEX-重新索引,DELETE_INDEX-删除索引',
    `status` VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING-待处理,RUNNING-运行中,SUCCESS-成功,FAILED-失败',
    `retry_count` INT NOT NULL DEFAULT 0 COMMENT '重试次数',
    `error_message` TEXT COMMENT '错误信息',
    `started_at` DATETIME COMMENT '开始时间',
    `finished_at` DATETIME COMMENT '完成时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_doc_id` (`doc_id`),
    KEY `idx_status` (`status`),
    KEY `idx_tenant_shop` (`tenant_id`, `shop_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识库索引任务表';

-- 文档分块表
DROP TABLE IF EXISTS `kb_doc_chunk`;
CREATE TABLE `kb_doc_chunk` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT UNSIGNED NOT NULL COMMENT '店铺ID',
    `kb_id` BIGINT UNSIGNED NOT NULL COMMENT '知识库ID',
    `doc_id` BIGINT UNSIGNED NOT NULL COMMENT '文档ID',
    `chunk_index` INT NOT NULL COMMENT '分块序号',
    `content` TEXT NOT NULL COMMENT '分块内容',
    `content_hash` VARCHAR(64) COMMENT '内容哈希',
    `token_count` INT DEFAULT 0 COMMENT 'Token数量',
    `page_no` INT COMMENT '页码',
    `section_title` VARCHAR(255) COMMENT '章节标题',
    `vector_id` VARCHAR(128) COMMENT '向量ID',
    `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-有效,DELETED-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_doc_id` (`doc_id`),
    KEY `idx_kb_id` (`kb_id`),
    KEY `idx_tenant_shop` (`tenant_id`, `shop_id`),
    KEY `idx_vector_id` (`vector_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档分块表';

-- ============================================================
-- 第六部分：审计日志表
-- ============================================================

-- 租户操作日志表
DROP TABLE IF EXISTS `tenant_operation_log`;
CREATE TABLE `tenant_operation_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '店铺ID',
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '操作用户ID',
    `username` VARCHAR(64) DEFAULT NULL COMMENT '用户名',
    `operation_type` VARCHAR(64) NOT NULL COMMENT '操作类型',
    `operation_module` VARCHAR(64) DEFAULT NULL COMMENT '操作模块',
    `operation_desc` VARCHAR(255) NOT NULL COMMENT '操作描述',
    `request_method` VARCHAR(16) DEFAULT NULL COMMENT '请求方法',
    `request_url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
    `request_params` JSON DEFAULT NULL COMMENT '请求参数',
    `old_data` JSON DEFAULT NULL COMMENT '变更前数据',
    `new_data` JSON DEFAULT NULL COMMENT '变更后数据',
    `ip_address` VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT 'User-Agent',
    `execution_time_ms` INT DEFAULT NULL COMMENT '执行耗时（毫秒）',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-成功，2-失败',
    `error_msg` TEXT DEFAULT NULL COMMENT '错误信息',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_shop_id` (`shop_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_operation_type` (`operation_type`),
    KEY `idx_operation_module` (`operation_module`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户操作日志表';

-- 平台管理员操作日志表
DROP TABLE IF EXISTS `admin_operation_log`;
CREATE TABLE `admin_operation_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `admin_id` BIGINT UNSIGNED NOT NULL COMMENT '管理员ID',
    `admin_name` VARCHAR(64) NOT NULL COMMENT '管理员名称',
    `operation_type` VARCHAR(64) NOT NULL COMMENT '操作类型',
    `target_type` VARCHAR(64) DEFAULT NULL COMMENT '目标类型：TENANT-租户，USER-用户，CONFIG-配置',
    `target_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '目标ID',
    `operation_desc` VARCHAR(255) NOT NULL COMMENT '操作描述',
    `old_data` JSON DEFAULT NULL COMMENT '变更前数据',
    `new_data` JSON DEFAULT NULL COMMENT '变更后数据',
    `ip_address` VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT 'User-Agent',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-成功，2-失败',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_admin_id` (`admin_id`),
    KEY `idx_target_type` (`target_type`),
    KEY `idx_target_id` (`target_id`),
    KEY `idx_operation_type` (`operation_type`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='平台管理员操作日志表';

-- 数据导出日志表
DROP TABLE IF EXISTS `data_export_log`;
CREATE TABLE `data_export_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '操作用户ID',
    `export_type` VARCHAR(64) NOT NULL COMMENT '导出类型：ORDER-订单，PRODUCT-商品，USER-用户',
    `export_count` INT NOT NULL DEFAULT 0 COMMENT '导出数量',
    `file_name` VARCHAR(255) DEFAULT NULL COMMENT '文件名',
    `file_url` VARCHAR(500) DEFAULT NULL COMMENT '文件URL',
    `ip_address` VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-成功，2-失败',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_export_type` (`export_type`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='数据导出日志表';

-- AI Skill版本表
DROP TABLE IF EXISTS `ai_skill_version`;
CREATE TABLE `ai_skill_version` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `skill_id` BIGINT UNSIGNED NOT NULL COMMENT 'Skill定义ID',
    `version` VARCHAR(32) NOT NULL COMMENT '版本号',
    `prompt_template` TEXT COMMENT 'Prompt模板',
    `system_prompt` TEXT COMMENT '系统提示词',
    `model_name` VARCHAR(128) COMMENT '使用的模型名称',
    `temperature` DECIMAL(3,2) DEFAULT 0.30 COMMENT '温度参数',
    `max_tokens` INT DEFAULT 1200 COMMENT '最大Token数',
    `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：DRAFT/ACTIVE/DISABLED',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_skill_id` (`skill_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Skill版本表';

-- ============================================================
-- Workflow日志表
-- ============================================================

-- 工作流运行日志表
DROP TABLE IF EXISTS `workflow_run_log`;
CREATE TABLE `workflow_run_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '店铺ID',
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '用户ID',
    `session_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '会话ID',
    `workflow_type` VARCHAR(64) DEFAULT NULL COMMENT '工作流类型',
    `user_input` TEXT COMMENT '用户输入',
    `router_result` JSON COMMENT 'RouterAgent路由结果',
    `final_result` JSON COMMENT '最终结果',
    `success` TINYINT NOT NULL DEFAULT 1 COMMENT '是否成功：0-失败，1-成功',
    `error_message` TEXT COMMENT '错误信息',
    `total_cost_ms` BIGINT DEFAULT 0 COMMENT '总耗时（毫秒）',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_tenant_time` (`tenant_id`, `created_at`),
    INDEX `idx_session_id` (`session_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_workflow_type` (`workflow_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工作流运行日志表';

-- 工作流步骤日志表
DROP TABLE IF EXISTS `workflow_step_log`;
CREATE TABLE `workflow_step_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `workflow_run_id` BIGINT UNSIGNED NOT NULL COMMENT '工作流运行ID',
    `step_index` INT NOT NULL COMMENT '步骤序号',
    `agent_name` VARCHAR(128) NOT NULL COMMENT 'Agent名称',
    `step_type` VARCHAR(64) DEFAULT NULL COMMENT '步骤类型：ROUTER/AGENT_EXEC/TOOL_CALL/SKILL_CALL',
    `input_json` JSON COMMENT '输入参数',
    `output_json` JSON COMMENT '输出结果',
    `success` TINYINT NOT NULL DEFAULT 1 COMMENT '是否成功：0-失败，1-成功',
    `error_message` TEXT COMMENT '错误信息',
    `cost_ms` BIGINT DEFAULT 0 COMMENT '耗时（毫秒）',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_workflow_run_id` (`workflow_run_id`),
    INDEX `idx_agent_name` (`agent_name`),
    INDEX `idx_step_type` (`step_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工作流步骤日志表';

-- ============================================================
-- A2A Server 表
-- ============================================================

CREATE TABLE IF NOT EXISTS `a2a_task` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `task_id` VARCHAR(128) NOT NULL COMMENT 'A2A 任务唯一 ID',
    `tenant_id` BIGINT NOT NULL COMMENT '租户 ID',
    `shop_id` BIGINT COMMENT '店铺 ID',
    `user_id` BIGINT COMMENT '用户 ID',
    `client_name` VARCHAR(128) COMMENT '调用方客户端名称',
    `skill_id` VARCHAR(128) NOT NULL COMMENT 'Skill ID',
    `status` VARCHAR(32) NOT NULL DEFAULT 'SUBMITTED' COMMENT '任务状态：SUBMITTED/WORKING/COMPLETED/FAILED/CANCELLED',
    `input_json` JSON COMMENT '输入参数',
    `result_json` JSON COMMENT '执行结果',
    `error_message` TEXT COMMENT '错误信息',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_task_id` (`task_id`),
    INDEX `idx_tenant_time` (`tenant_id`, `created_at`),
    INDEX `idx_skill_id` (`skill_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='A2A 任务表';

CREATE TABLE IF NOT EXISTS `a2a_message` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `task_id` VARCHAR(128) NOT NULL COMMENT '关联任务 ID',
    `role` VARCHAR(32) NOT NULL COMMENT '角色：user/agent/system',
    `content` TEXT COMMENT '消息内容',
    `metadata` JSON COMMENT '元数据',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_task_id` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='A2A 消息表';

CREATE TABLE IF NOT EXISTS `a2a_artifact` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `task_id` VARCHAR(128) NOT NULL COMMENT '关联任务 ID',
    `artifact_type` VARCHAR(64) COMMENT '产物类型：text/json/file',
    `title` VARCHAR(255) COMMENT '产物标题',
    `content` TEXT COMMENT '文本内容',
    `content_json` JSON COMMENT 'JSON 内容',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_task_id` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='A2A 产物表';

-- ============================================================
-- AI Gateway Trace 表
-- ============================================================

CREATE TABLE IF NOT EXISTS `ai_request_trace` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `trace_id` VARCHAR(128) NOT NULL COMMENT '链路追踪ID',
    `tenant_id` BIGINT NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT COMMENT '店铺ID',
    `user_id` BIGINT COMMENT '用户ID',
    `session_id` VARCHAR(128) COMMENT '会话ID',
    `scene` VARCHAR(64) COMMENT '场景',
    `channel` VARCHAR(32) COMMENT '渠道',
    `user_input` TEXT COMMENT '用户输入',
    `final_output` TEXT COMMENT '最终输出',
    `success` TINYINT DEFAULT 1 COMMENT '是否成功：0-失败，1-成功',
    `error_message` TEXT COMMENT '错误信息',
    `total_tokens` INT DEFAULT 0 COMMENT '总Token数',
    `total_cost` DECIMAL(10,4) DEFAULT 0 COMMENT '总费用',
    `latency_ms` BIGINT DEFAULT 0 COMMENT '总耗时(毫秒)',
    `risk_level` VARCHAR(32) COMMENT '风险等级',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_trace_id` (`trace_id`),
    INDEX `idx_tenant_time` (`tenant_id`, `created_at`),
    INDEX `idx_scene` (`scene`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI请求链路追踪表';

CREATE TABLE IF NOT EXISTS `ai_trace_step` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `trace_id` VARCHAR(128) NOT NULL COMMENT '关联链路追踪ID',
    `step_index` INT NOT NULL COMMENT '步骤序号',
    `step_type` VARCHAR(64) COMMENT '步骤类型',
    `step_name` VARCHAR(128) COMMENT '步骤名称',
    `input_json` JSON COMMENT '输入参数',
    `output_json` JSON COMMENT '输出结果',
    `success` TINYINT DEFAULT 1 COMMENT '是否成功：0-失败，1-成功',
    `error_message` TEXT COMMENT '错误信息',
    `cost_ms` BIGINT DEFAULT 0 COMMENT '耗时(毫秒)',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_trace_id` (`trace_id`),
    INDEX `idx_step_type` (`step_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI链路追踪步骤表';

-- ============================================================
-- Model Gateway 模型网关表
-- ============================================================

-- AI 模型配置
CREATE TABLE IF NOT EXISTS `ai_model_config` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `model_code` VARCHAR(64) NOT NULL,
    `model_name` VARCHAR(128) NOT NULL,
    `provider` VARCHAR(64) NOT NULL COMMENT 'openai, azure, aliyun, etc.',
    `model_id` VARCHAR(128) NOT NULL COMMENT 'gpt-4o, qwen-max, etc.',
    `api_endpoint` VARCHAR(512),
    `api_key_encrypted` VARCHAR(512),
    `temperature` DECIMAL(3,2) DEFAULT 0.7,
    `max_tokens` INT DEFAULT 2000,
    `timeout_seconds` INT DEFAULT 60,
    `rate_limit_per_minute` INT DEFAULT 60,
    `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE, DISABLED',
    `priority` INT DEFAULT 100 COMMENT 'lower = higher priority',
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    UNIQUE KEY `uk_tenant_model_code` (`tenant_id`, `model_code`),
    INDEX `idx_tenant_status` (`tenant_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- AI 模型路由规则
CREATE TABLE IF NOT EXISTS `ai_model_route_rule` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `rule_name` VARCHAR(128) NOT NULL,
    `scene` VARCHAR(64) COMMENT 'CHAT, SKILL, A2A, etc.',
    `channel` VARCHAR(64) COMMENT 'WEB, APP, API, A2A',
    `user_tag` VARCHAR(64) COMMENT 'vip, new, etc.',
    `model_code` VARCHAR(64) NOT NULL,
    `priority` INT DEFAULT 100,
    `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    INDEX `idx_tenant_scene` (`tenant_id`, `scene`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- AI 模型调用日志
CREATE TABLE IF NOT EXISTS `ai_model_call_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `shop_id` BIGINT,
    `trace_id` VARCHAR(64),
    `model_code` VARCHAR(64) NOT NULL,
    `model_id` VARCHAR(128) NOT NULL,
    `scene` VARCHAR(64),
    `input_tokens` INT DEFAULT 0,
    `output_tokens` INT DEFAULT 0,
    `total_tokens` INT DEFAULT 0,
    `latency_ms` BIGINT DEFAULT 0,
    `success` TINYINT NOT NULL DEFAULT 1,
    `error_message` TEXT,
    `created_at` DATETIME NOT NULL,
    INDEX `idx_tenant_model_time` (`tenant_id`, `model_code`, `created_at`),
    INDEX `idx_trace_id` (`trace_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Prompt Center 提示词中心表
-- ============================================================

-- 提示词模板
CREATE TABLE IF NOT EXISTS `prompt_template` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `template_code` VARCHAR(128) NOT NULL,
    `template_name` VARCHAR(128) NOT NULL,
    `description` TEXT,
    `category` VARCHAR(64) COMMENT 'SYSTEM, AGENT, SKILL, GUARDRAIL',
    `variables` JSON COMMENT '模板变量定义 [{"name":"productName","type":"string","required":true}]',
    `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE, DISABLED',
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    UNIQUE KEY `uk_tenant_code` (`tenant_id`, `template_code`),
    INDEX `idx_tenant_category` (`tenant_id`, `category`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 提示词版本
CREATE TABLE IF NOT EXISTS `prompt_version` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `template_id` BIGINT NOT NULL,
    `version` INT NOT NULL DEFAULT 1,
    `system_prompt` TEXT,
    `user_prompt_template` TEXT NOT NULL COMMENT '支持 {{variable}} 变量占位符',
    `model_code` VARCHAR(64) COMMENT '推荐使用的模型',
    `temperature` DECIMAL(3,2) DEFAULT 0.7,
    `max_tokens` INT DEFAULT 2000,
    `change_log` TEXT,
    `status` VARCHAR(32) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT, ACTIVE, DEPRECATED',
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    UNIQUE KEY `uk_template_version` (`template_id`, `version`),
    INDEX `idx_tenant_template` (`tenant_id`, `template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 提示词发布记录
CREATE TABLE IF NOT EXISTS `prompt_release` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `template_id` BIGINT NOT NULL,
    `version_id` BIGINT NOT NULL,
    `version` INT NOT NULL,
    `released_by` BIGINT,
    `release_note` TEXT,
    `created_at` DATETIME NOT NULL,
    INDEX `idx_tenant_template` (`tenant_id`, `template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Tool Runtime 工具运行时表
-- ============================================================

-- 工具定义
CREATE TABLE IF NOT EXISTS `tool_definition` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `tool_code` VARCHAR(128) NOT NULL,
    `tool_name` VARCHAR(128) NOT NULL,
    `description` TEXT,
    `category` VARCHAR(64) COMMENT 'PRODUCT, ORDER, PAYMENT, LOGISTICS, AFTER_SALE, USER, CART, RAG, SKILL',
    `tool_class` VARCHAR(256) COMMENT '工具实现类全限定名',
    `input_schema` JSON COMMENT '输入参数定义',
    `output_schema` JSON COMMENT '输出参数定义',
    `risk_level` VARCHAR(32) DEFAULT 'LOW' COMMENT 'LOW, MEDIUM, HIGH',
    `requires_confirm` TINYINT DEFAULT 0 COMMENT '是否需要用户确认',
    `max_calls_per_minute` INT DEFAULT 60,
    `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE, DISABLED',
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    UNIQUE KEY `uk_tenant_code` (`tenant_id`, `tool_code`),
    INDEX `idx_tenant_category` (`tenant_id`, `category`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Guardrail 安全护栏表
-- ============================================================

-- 护栏规则
CREATE TABLE IF NOT EXISTS `guardrail_rule` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `rule_code` VARCHAR(128) NOT NULL,
    `rule_name` VARCHAR(128) NOT NULL,
    `description` TEXT,
    `rule_type` VARCHAR(64) NOT NULL COMMENT 'INPUT_CHECK, OUTPUT_CHECK, CONTENT_FILTER, PII_DETECT, TOXICITY_CHECK',
    `check_phase` VARCHAR(32) NOT NULL DEFAULT 'PRE' COMMENT 'PRE-请求前, POST-响应后, BOTH-双向',
    `match_pattern` TEXT COMMENT '匹配模式（正则/关键词/JSON规则）',
    `action` VARCHAR(32) NOT NULL DEFAULT 'BLOCK' COMMENT 'BLOCK-阻断, WARN-警告, LOG-仅记录, REPLACE-替换',
    `replace_value` TEXT COMMENT '替换值（action=REPLACE时使用）',
    `severity` VARCHAR(32) NOT NULL DEFAULT 'HIGH' COMMENT 'LOW, MEDIUM, HIGH, CRITICAL',
    `priority` INT DEFAULT 100 COMMENT '优先级，数字越小优先级越高',
    `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE, DISABLED',
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    UNIQUE KEY `uk_tenant_code` (`tenant_id`, `rule_code`),
    INDEX `idx_tenant_type_phase` (`tenant_id`, `rule_type`, `check_phase`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 护栏检查日志
CREATE TABLE IF NOT EXISTS `guardrail_check_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `trace_id` VARCHAR(128),
    `rule_id` BIGINT NOT NULL,
    `rule_code` VARCHAR(128) NOT NULL,
    `rule_type` VARCHAR(64) NOT NULL,
    `check_phase` VARCHAR(32) NOT NULL,
    `input_text` TEXT,
    `matched_content` TEXT COMMENT '匹配到的内容',
    `action_taken` VARCHAR(32) NOT NULL COMMENT 'BLOCK, WARN, LOG, REPLACE',
    `severity` VARCHAR(32) NOT NULL,
    `blocked` TINYINT DEFAULT 0 COMMENT '是否被阻断',
    `created_at` DATETIME NOT NULL,
    INDEX `idx_tenant_trace` (`tenant_id`, `trace_id`),
    INDEX `idx_rule_id` (`rule_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- EvalOps 评估系统表
-- ============================================================

-- 评估数据集
CREATE TABLE IF NOT EXISTS `eval_dataset` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `shop_id` BIGINT NOT NULL DEFAULT 0,
    `dataset_code` VARCHAR(128) NOT NULL,
    `dataset_name` VARCHAR(128) NOT NULL,
    `description` TEXT,
    `dataset_type` VARCHAR(64) NOT NULL COMMENT 'PROMPT_TEST, MODEL_BENCHMARK, REGRESSION',
    `sample_count` INT DEFAULT 0,
    `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE, DISABLED',
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    UNIQUE KEY `uk_tenant_code` (`tenant_id`, `dataset_code`),
    INDEX `idx_tenant_shop` (`tenant_id`, `shop_id`),
    INDEX `idx_tenant_type` (`tenant_id`, `dataset_type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评估样本
CREATE TABLE IF NOT EXISTS `eval_sample` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `shop_id` BIGINT NOT NULL DEFAULT 0,
    `dataset_id` BIGINT NOT NULL,
    `sample_index` INT NOT NULL,
    `input_text` TEXT NOT NULL,
    `expected_output` TEXT COMMENT '期望输出（用于自动评分）',
    `context_json` JSON COMMENT '上下文信息（如知识库、用户画像等）',
    `metadata_json` JSON COMMENT '元数据',
    `created_at` DATETIME NOT NULL,
    INDEX `idx_dataset_id` (`dataset_id`),
    INDEX `idx_tenant_dataset` (`tenant_id`, `dataset_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评估运行
CREATE TABLE IF NOT EXISTS `eval_run` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `shop_id` BIGINT NOT NULL DEFAULT 0,
    `run_code` VARCHAR(128) NOT NULL,
    `run_name` VARCHAR(128),
    `dataset_id` BIGINT NOT NULL,
    `target_type` VARCHAR(64) NOT NULL COMMENT 'MODEL, PROMPT, SKILL',
    `target_code` VARCHAR(128) NOT NULL COMMENT '目标编码（modelCode/promptCode/skillCode）',
    `model_code` VARCHAR(64) COMMENT '使用的模型',
    `prompt_code` VARCHAR(128) COMMENT '使用的提示词',
    `total_samples` INT DEFAULT 0,
    `completed_samples` INT DEFAULT 0,
    `failed_samples` INT DEFAULT 0,
    `avg_score` DECIMAL(5,2) DEFAULT 0,
    `avg_latency_ms` BIGINT DEFAULT 0,
    `total_tokens` INT DEFAULT 0,
    `status` VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, RUNNING, COMPLETED, FAILED',
    `error_message` TEXT,
    `started_at` DATETIME,
    `finished_at` DATETIME,
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME NOT NULL,
    UNIQUE KEY `uk_tenant_run_code` (`tenant_id`, `run_code`),
    INDEX `idx_tenant_shop` (`tenant_id`, `shop_id`),
    INDEX `idx_tenant_dataset` (`tenant_id`, `dataset_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评估结果详情
CREATE TABLE IF NOT EXISTS `eval_result` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `tenant_id` BIGINT NOT NULL,
    `shop_id` BIGINT NOT NULL DEFAULT 0,
    `run_id` BIGINT NOT NULL,
    `sample_id` BIGINT NOT NULL,
    `actual_output` TEXT,
    `score` DECIMAL(5,2) DEFAULT 0 COMMENT '评分 0-100',
    `score_detail` JSON COMMENT '各维度评分详情',
    `latency_ms` BIGINT DEFAULT 0,
    `tokens_used` INT DEFAULT 0,
    `judge_model` VARCHAR(64) COMMENT '评分使用的模型',
    `judge_reason` TEXT COMMENT '评分理由',
    `status` VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, COMPLETED, FAILED',
    `error_message` TEXT,
    `created_at` DATETIME NOT NULL,
    INDEX `idx_run_id` (`run_id`),
    INDEX `idx_tenant_shop` (`tenant_id`, `shop_id`),
    INDEX `idx_tenant_run` (`tenant_id`, `run_id`),
    INDEX `idx_score` (`score`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- EvalOps 评估系统扩展 (Phase 2)
-- ============================================================

-- 扩展 eval_sample 表
ALTER TABLE eval_sample ADD COLUMN expected_intent VARCHAR(64) COMMENT '期望意图';
ALTER TABLE eval_sample ADD COLUMN expected_tool VARCHAR(128) COMMENT '期望工具';
ALTER TABLE eval_sample ADD COLUMN expected_doc_ids VARCHAR(500) COMMENT '期望文档ID，逗号分隔';
ALTER TABLE eval_sample ADD COLUMN expected_answer_keywords VARCHAR(500) COMMENT '期望关键词，逗号分隔';
ALTER TABLE eval_sample ADD COLUMN tags VARCHAR(255) COMMENT '标签';
ALTER TABLE eval_sample ADD COLUMN status VARCHAR(32) DEFAULT 'ACTIVE' COMMENT '状态';

-- 扩展 eval_result 表
ALTER TABLE eval_result ADD COLUMN trace_id VARCHAR(128) COMMENT '关联TraceID';
ALTER TABLE eval_result ADD COLUMN actual_intent VARCHAR(64) COMMENT '实际意图';
ALTER TABLE eval_result ADD COLUMN actual_tool VARCHAR(128) COMMENT '实际工具';
ALTER TABLE eval_result ADD COLUMN actual_doc_ids VARCHAR(500) COMMENT '实际文档ID';
ALTER TABLE eval_result ADD COLUMN passed TINYINT DEFAULT 0 COMMENT '是否通过';
ALTER TABLE eval_result ADD COLUMN input_tokens INT DEFAULT 0;
ALTER TABLE eval_result ADD COLUMN output_tokens INT DEFAULT 0;

-- AI 质量反馈表
CREATE TABLE IF NOT EXISTS `ai_quality_feedback` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `trace_id` VARCHAR(128) COMMENT '关联TraceID',
    `tenant_id` BIGINT NOT NULL,
    `shop_id` BIGINT,
    `user_id` BIGINT,
    `rating` TINYINT COMMENT '评分1-5',
    `feedback_type` VARCHAR(32) COMMENT 'LIKE/DISLIKE/REPORT',
    `feedback_text` TEXT COMMENT '反馈文本',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_tenant_time` (`tenant_id`, `created_at`),
    INDEX `idx_trace_id` (`trace_id`),
    INDEX `idx_rating` (`rating`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- AI 成本日报表
CREATE TABLE IF NOT EXISTS `ai_cost_daily_summary` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `stat_date` DATE NOT NULL COMMENT '统计日期',
    `tenant_id` BIGINT NOT NULL,
    `shop_id` BIGINT,
    `scene` VARCHAR(64),
    `model_code` VARCHAR(64),
    `request_count` INT DEFAULT 0,
    `success_count` INT DEFAULT 0,
    `fail_count` INT DEFAULT 0,
    `input_tokens` BIGINT DEFAULT 0,
    `output_tokens` BIGINT DEFAULT 0,
    `total_tokens` BIGINT DEFAULT 0,
    `estimated_cost` DECIMAL(10,4) DEFAULT 0,
    `avg_latency_ms` BIGINT DEFAULT 0,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_date_tenant_scene_model` (`stat_date`, `tenant_id`, `shop_id`, `scene`, `model_code`),
    INDEX `idx_stat_date` (`stat_date`),
    INDEX `idx_tenant_date` (`tenant_id`, `stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 初始化数据
-- ============================================================

-- 插入平台套餐
INSERT INTO `package_plan` (`plan_code`, `plan_name`, `plan_type`, `description`, `price_monthly`, `price_yearly`, `max_agent_chats`, `max_tokens`, `max_shops`, `max_staff`, `max_products`, `features`, `allowed_tools`, `support_level`, `sort_order`) VALUES
('BASIC', '基础版', 1, '适合初创电商店铺，包含基础的Agent对话和商品管理能力', 99.00, 999.00, 1000, 1000000, 1, 3, 100, '["agent_chat","product_search","order_query","basic_analytics"]', '["product_search","order_query","logistics_query"]', 'COMMUNITY', 1),
('PROFESSIONAL', '专业版', 2, '适合成长期电商，支持自动下单、售后处理和数据分析', 299.00, 2999.00, 10000, 10000000, 3, 10, 1000, '["agent_chat","product_search","order_query","auto_draft","after_sale","advanced_analytics","manual_service"]', '["product_search","order_query","logistics_query","cart_manage","draft_create","after_sale_apply"]', 'STANDARD', 2),
('ENTERPRISE', '企业版', 3, '适合大型电商企业，提供无限额度和私有化部署选项', 999.00, 9999.00, 100000, 100000000, 10, 50, 10000, '["all"]', '["all"]', 'ENTERPRISE', 3);

-- 插入系统配置
INSERT INTO `system_config` (`config_key`, `config_value`, `value_type`, `description`, `category`, `is_editable`) VALUES
('platform.name', '智购云AI Commerce', 'STRING', '平台名称', 'GENERAL', 1),
('platform.logo', '', 'STRING', '平台Logo URL', 'GENERAL', 1),
('platform.contact', 'support@zhigouyun.com', 'STRING', '平台联系邮箱', 'GENERAL', 1),
('platform.icp', '', 'STRING', 'ICP备案号', 'GENERAL', 1),
('agent.model.default', 'gpt-4o-mini', 'STRING', '默认Agent模型', 'AGENT', 0),
('agent.max_context', '20', 'NUMBER', 'Agent最大上下文轮数', 'AGENT', 1),
('agent.timeout', '60', 'NUMBER', 'Agent响应超时时间(秒)', 'AGENT', 1),
('billing.free_trial_days', '7', 'NUMBER', '免费试用天数', 'BILLING', 1),
('security.password_min_length', '8', 'NUMBER', '密码最小长度', 'SECURITY', 1),
('security.login_fail_limit', '5', 'NUMBER', '登录失败次数限制', 'SECURITY', 1),
('security.login_fail_lock_minutes', '30', 'NUMBER', '登录失败锁定时间(分钟)', 'SECURITY', 1);

-- ============================================================
-- 绗叓閮ㄥ垎锛欰I Skill 浣撶郴
-- ============================================================

-- AI Skill瀹氫箟琛?DROP TABLE IF EXISTS `ai_skill_definition`;
CREATE TABLE `ai_skill_definition` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '涓婚敭ID',
    `skill_code` VARCHAR(64) NOT NULL COMMENT 'Skill鍞竴缂栫爜',
    `skill_name` VARCHAR(128) NOT NULL COMMENT 'Skill鍚嶇О',
    `description` VARCHAR(512) DEFAULT NULL COMMENT 'Skill鎻忚堪',
    `category` VARCHAR(32) NOT NULL COMMENT '鍒嗙被:PRODUCT-鍟嗗搧, SERVICE-瀹㈡湇, ORDER-璁㈠崟, MARKETING-钀庨攢, ANALYSIS-鍒嗘瀽',
    `risk_level` VARCHAR(16) NOT NULL DEFAULT 'LOW' COMMENT '椋庨櫓绛夌骇:LOW-浣�, MEDIUM-涓�, HIGH-楂�',
    `system_prompt` TEXT NOT NULL COMMENT '绯荤粺鎻愮ず璇嶆ā鏉?,
    `input_schema` JSON DEFAULT NULL COMMENT '杈撳叆鍙傛暟JSON Schema',
    `output_schema` JSON DEFAULT NULL COMMENT '杈撳嚭鏍煎紡JSON Schema',
    `allowed_tools` VARCHAR(255) DEFAULT NULL COMMENT '鍏佽璋冪敤鐨勫伐鍏峰垪琛�,閫楀彿鍒嗛殧',
    `max_tokens` INT DEFAULT 2048 COMMENT '鏈€澶oken鏁�',
    `temperature` DECIMAL(3,2) DEFAULT 0.70 COMMENT '娓╁害鍙傛暟',
    `timeout_seconds` INT DEFAULT 30 COMMENT '瓒呮椂鏃堕棿(绉�)',
    `is_builtin` TINYINT NOT NULL DEFAULT 1 COMMENT '鏄惁鍐呯疆:0-鍚�,1-鏄�',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '鐘舵€�:0-绂佺敤,1-鍚敤',
    `sort_order` INT DEFAULT 0 COMMENT '鎺掑簭',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_skill_code` (`skill_code`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI Skill瀹氫箟琛?;

-- AI Skill杩愯鏃ュ織琛?DROP TABLE IF EXISTS `ai_skill_run_log`;
CREATE TABLE `ai_skill_run_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '涓婚敭ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '绉熸埛ID',
    `shop_id` BIGINT UNSIGNED NOT NULL COMMENT '搴楅摵ID',
    `skill_code` VARCHAR(64) NOT NULL COMMENT 'Skill缂栫爜',
    `request_id` VARCHAR(64) NOT NULL COMMENT '璇锋眰ID',
    `input_params` JSON DEFAULT NULL COMMENT '杈撳叆鍙傛暟JSON',
    `output_result` TEXT DEFAULT NULL COMMENT '杈撳嚭缁撴灉',
    `status` VARCHAR(16) NOT NULL DEFAULT 'SUCCESS' COMMENT '鐘舵€�:SUCCESS-鎴愬姛, FAILED-澶辫触, TIMEOUT-瓒呮椂',
    `error_message` TEXT DEFAULT NULL COMMENT '閿欒淇℃伅',
    `input_tokens` INT DEFAULT 0 COMMENT '杈撳叆Token鏁�',
    `output_tokens` INT DEFAULT 0 COMMENT '杈撳嚭Token鏁�',
    `cost_ms` BIGINT DEFAULT 0 COMMENT '鑰楁椂(姣)',
    `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '鎵ц浜篒D',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_tenant_skill` (`tenant_id`, `skill_code`),
    KEY `idx_request_id` (`request_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI Skill杩愯鏃ュ織琛?;

-- AI Skill鍙嶉琛?DROP TABLE IF EXISTS `ai_skill_feedback`;
CREATE TABLE `ai_skill_feedback` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '涓婚敭ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '绉熸埛ID',
    `shop_id` BIGINT UNSIGNED NOT NULL COMMENT '搴楅摵ID',
    `log_id` BIGINT UNSIGNED NOT NULL COMMENT '鍏宠仈杩愯鏃ュ織ID',
    `skill_code` VARCHAR(64) NOT NULL COMMENT 'Skill缂栫爜',
    `rating` TINYINT DEFAULT NULL COMMENT '璇勫垎:1-5',
    `feedback_type` VARCHAR(32) DEFAULT NULL COMMENT '鍙嶉绫诲瀷:LIKE-鐐硅禐, DISLIKE-鐐圭, REPORT-涓炬姤',
    `comment` TEXT DEFAULT NULL COMMENT '璇勮鍐呭',
    `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '鍙嶉浜篒D',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_log_id` (`log_id`),
    KEY `idx_skill_code` (`skill_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI Skill鍙嶉琛?;


-- ============================================================
-- 第八部分：商户反馈
-- ============================================================

-- 商户反馈表
DROP TABLE IF EXISTS `merchant_feedback`;
CREATE TABLE `merchant_feedback` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id` BIGINT UNSIGNED NOT NULL COMMENT '租户ID',
    `shop_id` BIGINT UNSIGNED NOT NULL COMMENT '店铺ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `feedback_type` VARCHAR(32) NOT NULL COMMENT '反馈类型：ANSWER_QUALITY/MISSING_FEATURE/PRODUCT_IMPORT/KNOWLEDGE_BASE/PRICING/OTHER',
    `rating` INT NOT NULL DEFAULT 5 COMMENT '评分：1-5',
    `content` TEXT NOT NULL COMMENT '反馈内容',
    `contact_info` VARCHAR(255) DEFAULT NULL COMMENT '联系方式',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/REVIEWED/CLOSED',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商户反馈表';
