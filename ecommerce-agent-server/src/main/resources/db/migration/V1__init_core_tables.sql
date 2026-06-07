-- ============================================================
-- 电商Agent系统数据库初始化脚本
-- Database: ecommerce_agent
-- MySQL Version: 8.0+
-- Charset: UTF8MB4
-- Engine: InnoDB
-- ============================================================

-- 设置数据库字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 第一部分：用户权限类表
-- ============================================================

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(64) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '加密密码',
    `nickname` VARCHAR(64) DEFAULT NULL COMMENT '昵称',
    `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar_url` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    `birth_date` DATE DEFAULT NULL COMMENT '出生日期',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `user_type` TINYINT NOT NULL DEFAULT 1 COMMENT '用户类型：1-普通用户，2-商户，3-管理员',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(64) DEFAULT NULL COMMENT '最后登录IP',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_status` (`status`),
    KEY `idx_user_type` (`user_type`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------
-- 用户地址表
-- ----------------------------
DROP TABLE IF EXISTS `user_address`;
CREATE TABLE `user_address` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `receiver_name` VARCHAR(64) NOT NULL COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
    `province` VARCHAR(64) NOT NULL COMMENT '省份',
    `city` VARCHAR(64) NOT NULL COMMENT '城市',
    `district` VARCHAR(64) NOT NULL COMMENT '区县',
    `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
    `zip_code` VARCHAR(10) DEFAULT NULL COMMENT '邮编',
    `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认地址：0-否，1-是',
    `address_tag` VARCHAR(32) DEFAULT NULL COMMENT '地址标签：家、公司、学校等',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_default` (`is_default`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_address_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户地址表';

-- ----------------------------
-- 角色表
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_code` VARCHAR(64) NOT NULL COMMENT '角色编码',
    `role_name` VARCHAR(64) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    `role_level` INT NOT NULL DEFAULT 1 COMMENT '角色等级（数字越大权限越高）',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`),
    KEY `idx_status` (`status`),
    KEY `idx_role_level` (`role_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ----------------------------
-- 用户角色关联表
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `role_id` BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_role_id` (`role_id`),
    CONSTRAINT `fk_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- ----------------------------
-- 权限表
-- ----------------------------
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `permission_code` VARCHAR(128) NOT NULL COMMENT '权限编码',
    `permission_name` VARCHAR(128) NOT NULL COMMENT '权限名称',
    `parent_id` BIGINT UNSIGNED DEFAULT 0 COMMENT '父权限ID，0为顶级',
    `permission_type` TINYINT NOT NULL DEFAULT 1 COMMENT '权限类型：1-菜单，2-按钮，3-接口',
    `path` VARCHAR(255) DEFAULT NULL COMMENT '路径/URL',
    `icon` VARCHAR(64) DEFAULT NULL COMMENT '图标',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '权限描述',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_permission_type` (`permission_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- ----------------------------
-- 角色权限关联表
-- ----------------------------
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_id` BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT UNSIGNED NOT NULL COMMENT '权限ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_permission_id` (`permission_id`),
    CONSTRAINT `fk_role_permission_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_role_permission_perm` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';


-- ============================================================
-- 第二部分：商品类表
-- ============================================================

-- ----------------------------
-- 商品分类表
-- ----------------------------
DROP TABLE IF EXISTS `product_category`;
CREATE TABLE `product_category` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `parent_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '父分类ID，0为一级分类',
    `category_code` VARCHAR(64) DEFAULT NULL COMMENT '分类编码',
    `category_name` VARCHAR(128) NOT NULL COMMENT '分类名称',
    `category_level` TINYINT NOT NULL DEFAULT 1 COMMENT '分类级别：1-一级，2-二级，3-三级',
    `icon_url` VARCHAR(500) DEFAULT NULL COMMENT '分类图标URL',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
    `is_show` TINYINT NOT NULL DEFAULT 1 COMMENT '是否显示：0-否，1-是',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '分类描述',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_category_level` (`category_level`),
    KEY `idx_is_show` (`is_show`),
    KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

-- ----------------------------
-- 商品表
-- ----------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `product_code` VARCHAR(64) DEFAULT NULL COMMENT '商品编码',
    `product_name` VARCHAR(255) NOT NULL COMMENT '商品名称',
    `subtitle` VARCHAR(500) DEFAULT NULL COMMENT '副标题/卖点',
    `category_id` BIGINT UNSIGNED NOT NULL COMMENT '分类ID',
    `brand` VARCHAR(64) DEFAULT NULL COMMENT '品牌',
    `main_image` VARCHAR(500) DEFAULT NULL COMMENT '主图URL',
    `images` JSON DEFAULT NULL COMMENT '商品图片列表（JSON数组）',
    `detail` LONGTEXT DEFAULT NULL COMMENT '商品详情（富文本/HTML）',
    `origin_price` DECIMAL(12,2) DEFAULT NULL COMMENT '原价',
    `price` DECIMAL(12,2) NOT NULL COMMENT '售价',
    `unit` VARCHAR(32) DEFAULT '件' COMMENT '计量单位',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '总库存',
    `sales_count` INT NOT NULL DEFAULT 0 COMMENT '销量',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-下架，1-上架，2-审核中',
    `is_hot` TINYINT NOT NULL DEFAULT 0 COMMENT '是否热门：0-否，1-是',
    `is_new` TINYINT NOT NULL DEFAULT 0 COMMENT '是否新品：0-否，1-是',
    `is_recommend` TINYINT NOT NULL DEFAULT 0 COMMENT '是否推荐：0-否，1-是',
    `weight` DECIMAL(10,2) DEFAULT NULL COMMENT '重量（kg）',
    `merchant_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '商户ID（多商户系统使用）',
    `seo_title` VARCHAR(255) DEFAULT NULL COMMENT 'SEO标题',
    `seo_keywords` VARCHAR(500) DEFAULT NULL COMMENT 'SEO关键词',
    `seo_description` VARCHAR(1000) DEFAULT NULL COMMENT 'SEO描述',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_code` (`product_code`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_price` (`price`),
    KEY `idx_status` (`status`),
    KEY `idx_is_hot` (`is_hot`),
    KEY `idx_is_new` (`is_new`),
    KEY `idx_is_recommend` (`is_recommend`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_created_at` (`created_at`),
    FULLTEXT KEY `ft_product_name` (`product_name`),
    CONSTRAINT `fk_product_category` FOREIGN KEY (`category_id`) REFERENCES `product_category` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- ----------------------------
-- SKU表（商品规格表）
-- ----------------------------
DROP TABLE IF EXISTS `product_sku`;
CREATE TABLE `product_sku` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `sku_code` VARCHAR(128) NOT NULL COMMENT 'SKU编码',
    `product_id` BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
    `sku_name` VARCHAR(255) NOT NULL COMMENT 'SKU名称（如：红色-XL）',
    `sku_specs` JSON NOT NULL COMMENT '规格属性（JSON格式）',
    `price` DECIMAL(12,2) NOT NULL COMMENT 'SKU价格',
    `origin_price` DECIMAL(12,2) DEFAULT NULL COMMENT 'SKU原价',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
    `stock_warning` INT DEFAULT 10 COMMENT '库存预警值',
    `sku_image` VARCHAR(500) DEFAULT NULL COMMENT 'SKU图片',
    `barcode` VARCHAR(64) DEFAULT NULL COMMENT '条形码',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `sales_count` INT NOT NULL DEFAULT 0 COMMENT '销量',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sku_code` (`sku_code`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_barcode` (`barcode`),
    KEY `idx_status` (`status`),
    KEY `idx_price` (`price`),
    CONSTRAINT `fk_sku_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='SKU表';

-- ----------------------------
-- 商品评价表
-- ----------------------------
DROP TABLE IF EXISTS `product_review`;
CREATE TABLE `product_review` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `product_id` BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT UNSIGNED DEFAULT NULL COMMENT 'SKU ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `order_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '订单ID',
    `rating` TINYINT NOT NULL DEFAULT 5 COMMENT '评分：1-5星',
    `content` TEXT DEFAULT NULL COMMENT '评价内容',
    `images` JSON DEFAULT NULL COMMENT '评价图片（JSON数组）',
    `is_anonymous` TINYINT NOT NULL DEFAULT 0 COMMENT '是否匿名：0-否，1-是',
    `is_reply` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已回复：0-否，1-是',
    `reply_content` TEXT DEFAULT NULL COMMENT '商家回复内容',
    `reply_time` DATETIME DEFAULT NULL COMMENT '商家回复时间',
    `ip_address` VARCHAR(64) DEFAULT NULL COMMENT '用户IP',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-隐藏，1-显示',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_sku_id` (`sku_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_rating` (`rating`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_review_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_review_sku` FOREIGN KEY (`sku_id`) REFERENCES `product_sku` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_review_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品评价表';

-- ----------------------------
-- 库存表（独立库存管理）
-- ----------------------------
DROP TABLE IF EXISTS `inventory`;
CREATE TABLE `inventory` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `sku_id` BIGINT UNSIGNED NOT NULL COMMENT 'SKU ID',
    `product_id` BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
    `stock_quantity` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    `available_quantity` INT NOT NULL DEFAULT 0 COMMENT '可用库存',
    `locked_quantity` INT NOT NULL DEFAULT 0 COMMENT '锁定库存（已下单未支付）',
    `warning_quantity` INT DEFAULT 10 COMMENT '预警库存',
    `warehouse_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '仓库ID',
    `version` INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sku_warehouse` (`sku_id`, `warehouse_id`),
    KEY `idx_product_id` (`product_id`),
    CONSTRAINT `fk_inventory_sku` FOREIGN KEY (`sku_id`) REFERENCES `product_sku` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_inventory_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存表';


-- ============================================================
-- 第三部分：交易类表
-- ============================================================

-- ----------------------------
-- 购物车表
-- ----------------------------
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `cart_type` TINYINT NOT NULL DEFAULT 1 COMMENT '购物车类型：1-普通购物车，2-预售购物车',
    `selected_all` TINYINT NOT NULL DEFAULT 0 COMMENT '是否全选：0-否，1-是',
    `total_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '购物车总金额',
    `total_count` INT NOT NULL DEFAULT 0 COMMENT '购物车商品总数',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_cart_type` (`user_id`, `cart_type`),
    CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- ----------------------------
-- 购物车商品项表
-- ----------------------------
DROP TABLE IF EXISTS `cart_item`;
CREATE TABLE `cart_item` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `cart_id` BIGINT UNSIGNED NOT NULL COMMENT '购物车ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `product_id` BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT UNSIGNED NOT NULL COMMENT 'SKU ID',
    `product_name` VARCHAR(255) NOT NULL COMMENT '商品名称（快照）',
    `sku_name` VARCHAR(255) NOT NULL COMMENT 'SKU名称（快照）',
    `sku_image` VARCHAR(500) DEFAULT NULL COMMENT 'SKU图片（快照）',
    `price` DECIMAL(12,2) NOT NULL COMMENT '单价（快照）',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
    `is_selected` TINYINT NOT NULL DEFAULT 1 COMMENT '是否选中：0-否，1-是',
    `is_valid` TINYINT NOT NULL DEFAULT 1 COMMENT '是否有效：0-失效（下架/无货等），1-有效',
    `invalid_reason` VARCHAR(255) DEFAULT NULL COMMENT '失效原因',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_cart_sku` (`cart_id`, `sku_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_sku_id` (`sku_id`),
    KEY `idx_is_selected` (`is_selected`),
    CONSTRAINT `fk_cart_item_cart` FOREIGN KEY (`cart_id`) REFERENCES `cart` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_cart_item_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_cart_item_sku` FOREIGN KEY (`sku_id`) REFERENCES `product_sku` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车商品项表';

-- ----------------------------
-- 优惠券表
-- ----------------------------
DROP TABLE IF EXISTS `coupon`;
CREATE TABLE `coupon` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `coupon_code` VARCHAR(64) NOT NULL COMMENT '优惠券编码',
    `coupon_name` VARCHAR(128) NOT NULL COMMENT '优惠券名称',
    `coupon_type` TINYINT NOT NULL DEFAULT 1 COMMENT '优惠券类型：1-满减券，2-折扣券，3-无门槛券',
    `discount_type` TINYINT NOT NULL DEFAULT 1 COMMENT '优惠方式：1-固定金额，2-百分比折扣',
    `discount_value` DECIMAL(10,2) NOT NULL COMMENT '优惠值（直减金额或折扣率）',
    `min_order_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '最低订单金额限制',
    `max_discount_amount` DECIMAL(12,2) DEFAULT NULL COMMENT '最大优惠金额（折扣券使用）',
    `total_quantity` INT NOT NULL DEFAULT 0 COMMENT '总发行数量，0为不限量',
    `remaining_quantity` INT NOT NULL DEFAULT 0 COMMENT '剩余数量',
    `per_user_limit` INT NOT NULL DEFAULT 1 COMMENT '每人限领数量',
    `valid_days` INT DEFAULT NULL COMMENT '领取后有效天数',
    `start_time` DATETIME DEFAULT NULL COMMENT '有效期开始时间（固定时间范围使用）',
    `end_time` DATETIME DEFAULT NULL COMMENT '有效期结束时间',
    `scope_type` TINYINT NOT NULL DEFAULT 1 COMMENT '适用范围：1-全平台，2-指定分类，3-指定商品',
    `scope_targets` JSON DEFAULT NULL COMMENT '适用范围目标ID列表',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '使用说明',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-未开始，1-进行中，2-已结束，3-已停用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_coupon_code` (`coupon_code`),
    KEY `idx_coupon_type` (`coupon_type`),
    KEY `idx_status` (`status`),
    KEY `idx_start_time` (`start_time`),
    KEY `idx_end_time` (`end_time`),
    KEY `idx_scope_type` (`scope_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

-- ----------------------------
-- 用户优惠券表（领取记录）
-- ----------------------------
DROP TABLE IF EXISTS `coupon_user`;
CREATE TABLE `coupon_user` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `coupon_id` BIGINT UNSIGNED NOT NULL COMMENT '优惠券ID',
    `coupon_code` VARCHAR(64) NOT NULL COMMENT '优惠券编码（快照）',
    `coupon_name` VARCHAR(128) NOT NULL COMMENT '优惠券名称（快照）',
    `discount_type` TINYINT NOT NULL COMMENT '优惠方式（快照）',
    `discount_value` DECIMAL(10,2) NOT NULL COMMENT '优惠值（快照）',
    `min_order_amount` DECIMAL(12,2) NOT NULL COMMENT '最低订单金额（快照）',
    `max_discount_amount` DECIMAL(12,2) DEFAULT NULL COMMENT '最大优惠金额（快照）',
    `start_time` DATETIME NOT NULL COMMENT '有效期开始时间',
    `end_time` DATETIME NOT NULL COMMENT '有效期结束时间',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-未使用，2-已使用，3-已过期，4-已作废',
    `order_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '使用订单ID',
    `used_time` DATETIME DEFAULT NULL COMMENT '使用时间',
    `source` TINYINT DEFAULT 1 COMMENT '来源：1-主动领取，2-系统发放，3-活动赠送',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_coupon_id` (`coupon_id`),
    KEY `idx_status` (`status`),
    KEY `idx_end_time` (`end_time`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_user_status_end` (`user_id`, `status`, `end_time`),
    CONSTRAINT `fk_coupon_user_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_coupon_user_coupon` FOREIGN KEY (`coupon_id`) REFERENCES `coupon` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

-- ----------------------------
-- 订单草稿表（订单确认页数据）
-- ----------------------------
DROP TABLE IF EXISTS `order_draft`;
CREATE TABLE `order_draft` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `draft_no` VARCHAR(64) NOT NULL COMMENT '草稿订单号（唯一标识）',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `address_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '收货地址ID',
    `total_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '商品总金额',
    `discount_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
    `shipping_fee` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '运费',
    `payable_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '应付金额',
    `coupon_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '使用的优惠券ID',
    `coupon_discount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '优惠券优惠金额',
    `status` VARCHAR(32) NOT NULL DEFAULT 'PENDING_CONFIRM' COMMENT '状态：PENDING_CONFIRM-待确认，CONFIRMED-已确认，EXPIRED-已过期，CANCELLED-已取消',
    `expire_at` DATETIME NOT NULL COMMENT '草稿过期时间',
    `agent_session_id` VARCHAR(64) DEFAULT NULL COMMENT 'Agent会话ID',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_draft_no` (`draft_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_expire_at` (`expire_at`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_draft_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单草稿表';

-- ----------------------------
-- 订单草稿明细表
-- ----------------------------
DROP TABLE IF EXISTS `order_draft_item`;
CREATE TABLE `order_draft_item` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `draft_id` BIGINT UNSIGNED NOT NULL COMMENT '草稿订单ID',
    `product_id` BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT UNSIGNED NOT NULL COMMENT 'SKU ID',
    `product_name` VARCHAR(255) NOT NULL COMMENT '商品名称（快照）',
    `sku_name` VARCHAR(255) NOT NULL COMMENT 'SKU名称（快照）',
    `product_image` VARCHAR(500) DEFAULT NULL COMMENT '商品图片（快照）',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
    `unit_price` DECIMAL(12,2) NOT NULL COMMENT '单价',
    `total_price` DECIMAL(12,2) NOT NULL COMMENT '总价',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_draft_id` (`draft_id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_sku_id` (`sku_id`),
    CONSTRAINT `fk_draft_item_draft` FOREIGN KEY (`draft_id`) REFERENCES `order_draft` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单草稿明细表';

-- ----------------------------
-- 正式订单表（注意：表名不用order，用sales_order）
-- ----------------------------
DROP TABLE IF EXISTS `sales_order`;
CREATE TABLE `sales_order` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号（唯一标识）',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `order_type` TINYINT NOT NULL DEFAULT 1 COMMENT '订单类型：1-普通订单，2-秒杀订单，3-预售订单',
    `order_status` TINYINT NOT NULL DEFAULT 10 COMMENT '订单状态：10-待付款，20-已付款/待发货，30-已发货/待收货，40-已完成，50-已取消，60-售后中',
    `payment_status` TINYINT NOT NULL DEFAULT 0 COMMENT '支付状态：0-未支付，1-已支付，2-部分退款，3-全额退款',
    `logistics_status` TINYINT NOT NULL DEFAULT 0 COMMENT '物流状态：0-未发货，1-部分发货，2-已发货',
    `address_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '收货地址ID',
    `receiver_name` VARCHAR(64) NOT NULL COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
    `province` VARCHAR(64) NOT NULL COMMENT '省份',
    `city` VARCHAR(64) NOT NULL COMMENT '城市',
    `district` VARCHAR(64) NOT NULL COMMENT '区县',
    `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
    `zip_code` VARCHAR(10) DEFAULT NULL COMMENT '邮编',
    `total_quantity` INT NOT NULL DEFAULT 0 COMMENT '商品总数量',
    `total_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '商品总金额',
    `discount_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
    `shipping_fee` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '运费',
    `payable_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '应付金额',
    `paid_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
    `coupon_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '使用的优惠券ID',
    `coupon_discount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '优惠券优惠金额',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
    `paid_at` DATETIME DEFAULT NULL COMMENT '支付时间',
    `shipped_at` DATETIME DEFAULT NULL COMMENT '发货时间',
    `delivered_at` DATETIME DEFAULT NULL COMMENT '送达时间',
    `completed_at` DATETIME DEFAULT NULL COMMENT '完成时间',
    `cancelled_at` DATETIME DEFAULT NULL COMMENT '取消时间',
    `cancel_reason` VARCHAR(255) DEFAULT NULL COMMENT '取消原因',
    `source` VARCHAR(32) DEFAULT 'AGENT' COMMENT '订单来源：AGENT,PC,H5,MINI_APP,APP',
    `ip_address` VARCHAR(64) DEFAULT NULL COMMENT '下单IP',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT 'User-Agent',
    `agent_session_id` VARCHAR(64) DEFAULT NULL COMMENT 'Agent会话ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_order_status` (`order_status`),
    KEY `idx_payment_status` (`payment_status`),
    KEY `idx_coupon_id` (`coupon_id`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_user_created` (`user_id`, `created_at`),
    KEY `idx_user_status` (`user_id`, `order_status`),
    CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='正式订单表';

-- ----------------------------
-- 订单明细表
-- ----------------------------
DROP TABLE IF EXISTS `sales_order_item`;
CREATE TABLE `sales_order_item` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT UNSIGNED NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号（冗余）',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID（冗余）',
    `product_id` BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT UNSIGNED NOT NULL COMMENT 'SKU ID',
    `product_name` VARCHAR(255) NOT NULL COMMENT '商品名称（快照）',
    `sku_name` VARCHAR(255) NOT NULL COMMENT 'SKU名称（快照）',
    `product_image` VARCHAR(500) DEFAULT NULL COMMENT '商品图片（快照）',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
    `unit_price` DECIMAL(12,2) NOT NULL COMMENT '单价',
    `total_price` DECIMAL(12,2) NOT NULL COMMENT '总价',
    `after_sale_status` TINYINT DEFAULT 0 COMMENT '售后状态：0-无售后，1-售后中，2-售后完成',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_sku_id` (`sku_id`),
    KEY `idx_after_sale_status` (`after_sale_status`),
    CONSTRAINT `fk_order_item_order` FOREIGN KEY (`order_id`) REFERENCES `sales_order` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_order_item_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_order_item_sku` FOREIGN KEY (`sku_id`) REFERENCES `product_sku` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- ----------------------------
-- 支付记录表
-- ----------------------------
DROP TABLE IF EXISTS `payment`;
CREATE TABLE `payment` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `payment_no` VARCHAR(64) NOT NULL COMMENT '支付单号',
    `order_id` BIGINT UNSIGNED NOT NULL COMMENT '订单ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `payment_method` VARCHAR(32) DEFAULT NULL COMMENT '支付方式：alipay,wechat,unionpay,balance',
    `payment_channel` VARCHAR(32) DEFAULT NULL COMMENT '支付渠道',
    `payment_amount` DECIMAL(12,2) NOT NULL COMMENT '支付金额',
    `payment_status` TINYINT NOT NULL DEFAULT 0 COMMENT '支付状态：0-待支付，1-已支付，2-部分退款，3-全额退款，4-支付失败，5-支付超时，6-已取消',
    `payment_url` VARCHAR(500) DEFAULT NULL COMMENT '支付链接',
    `third_party_trade_no` VARCHAR(128) DEFAULT NULL COMMENT '第三方交易号',
    `third_party_response` TEXT DEFAULT NULL COMMENT '第三方响应内容',
    `paid_at` DATETIME DEFAULT NULL COMMENT '支付完成时间',
    `expire_at` DATETIME DEFAULT NULL COMMENT '支付过期时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_payment_no` (`payment_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_payment_status` (`payment_status`),
    KEY `idx_third_party_trade_no` (`third_party_trade_no`),
    KEY `idx_paid_at` (`paid_at`),
    KEY `idx_expire_at` (`expire_at`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_payment_order` FOREIGN KEY (`order_id`) REFERENCES `sales_order` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_payment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付记录表';


-- ============================================================
-- 第四部分：履约售后类表
-- ============================================================

-- ----------------------------
-- 物流表
-- ----------------------------
DROP TABLE IF EXISTS `logistics`;
CREATE TABLE `logistics` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT UNSIGNED NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号（冗余）',
    `order_item_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '订单明细ID（按明细发货时使用）',
    `company_code` VARCHAR(32) NOT NULL COMMENT '物流公司编码',
    `company_name` VARCHAR(64) NOT NULL COMMENT '物流公司名称',
    `tracking_no` VARCHAR(64) NOT NULL COMMENT '物流单号',
    `freight_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '运费',
    `weight` DECIMAL(10,2) DEFAULT NULL COMMENT '包裹重量（kg）',
    `package_count` INT DEFAULT 1 COMMENT '包裹数量',
    `sender_name` VARCHAR(64) DEFAULT NULL COMMENT '发货人姓名',
    `sender_phone` VARCHAR(20) DEFAULT NULL COMMENT '发货人电话',
    `sender_address` VARCHAR(255) DEFAULT NULL COMMENT '发货地址',
    `receiver_name` VARCHAR(64) NOT NULL COMMENT '收货人姓名（快照）',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话（快照）',
    `receiver_address` VARCHAR(500) NOT NULL COMMENT '收货地址（快照）',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '物流状态：0-待发货，1-已揽收，2-运输中，3-已签收，4-异常',
    `shipped_time` DATETIME DEFAULT NULL COMMENT '发货时间',
    `received_time` DATETIME DEFAULT NULL COMMENT '签收时间',
    `auto_confirm_time` DATETIME DEFAULT NULL COMMENT '自动确认收货时间',
    `latest_trace` VARCHAR(500) DEFAULT NULL COMMENT '最新物流轨迹',
    `is_subscribed` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已订阅物流通知：0-否，1-是',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_order_item_id` (`order_item_id`),
    KEY `idx_tracking_no` (`tracking_no`),
    KEY `idx_status` (`status`),
    KEY `idx_company_code` (`company_code`),
    KEY `idx_shipped_time` (`shipped_time`),
    CONSTRAINT `fk_logistics_order` FOREIGN KEY (`order_id`) REFERENCES `sales_order` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物流表';

-- ----------------------------
-- 物流轨迹表
-- ----------------------------
DROP TABLE IF EXISTS `logistics_trace`;
CREATE TABLE `logistics_trace` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `logistics_id` BIGINT UNSIGNED NOT NULL COMMENT '物流ID',
    `order_id` BIGINT UNSIGNED NOT NULL COMMENT '订单ID（冗余）',
    `tracking_no` VARCHAR(64) NOT NULL COMMENT '物流单号（冗余）',
    `trace_time` DATETIME NOT NULL COMMENT '轨迹时间',
    `description` VARCHAR(500) NOT NULL COMMENT '轨迹描述',
    `operator` VARCHAR(64) DEFAULT NULL COMMENT '操作人/网点',
    `operator_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `action_code` VARCHAR(32) DEFAULT NULL COMMENT '操作编码',
    `location` VARCHAR(128) DEFAULT NULL COMMENT '当前地点',
    `detail` JSON DEFAULT NULL COMMENT '详细信息',
    `is_notified` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已通知用户：0-否，1-是',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_logistics_id` (`logistics_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_tracking_no` (`tracking_no`),
    KEY `idx_trace_time` (`trace_time`),
    KEY `idx_action_code` (`action_code`),
    CONSTRAINT `fk_trace_logistics` FOREIGN KEY (`logistics_id`) REFERENCES `logistics` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物流轨迹表';

-- ----------------------------
-- 售后表
-- ----------------------------
DROP TABLE IF EXISTS `after_sale`;
CREATE TABLE `after_sale` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `after_sale_no` VARCHAR(64) NOT NULL COMMENT '售后单号',
    `order_id` BIGINT UNSIGNED NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号（冗余）',
    `order_item_id` BIGINT UNSIGNED NOT NULL COMMENT '订单明细ID',
    `product_id` BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT UNSIGNED NOT NULL COMMENT 'SKU ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `type` TINYINT NOT NULL COMMENT '售后类型：1-退款（仅退款），2-退货退款，3-换货',
    `reason` VARCHAR(255) NOT NULL COMMENT '售后原因',
    `reason_type` TINYINT DEFAULT NULL COMMENT '原因类型：1-商品质量问题，2-商品与描述不符，3-七天无理由，4-其他',
    `description` TEXT DEFAULT NULL COMMENT '问题描述',
    `images` JSON DEFAULT NULL COMMENT '凭证图片（JSON数组）',
    `apply_quantity` INT NOT NULL DEFAULT 1 COMMENT '申请数量',
    `refund_amount` DECIMAL(12,2) NOT NULL COMMENT '退款金额',
    `status` TINYINT NOT NULL DEFAULT 10 COMMENT '状态：10-待审核，20-待退货，30-待收货，40-待退款，50-退款成功，60-已关闭',
    `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `auditor_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '审核人ID',
    `logistics_company` VARCHAR(64) DEFAULT NULL COMMENT '退货物流公司',
    `logistics_no` VARCHAR(64) DEFAULT NULL COMMENT '退货物流单号',
    `return_address` VARCHAR(500) DEFAULT NULL COMMENT '退货地址',
    `received_time` DATETIME DEFAULT NULL COMMENT '商家收货时间',
    `refund_time` DATETIME DEFAULT NULL COMMENT '退款时间',
    `actual_refund_amount` DECIMAL(12,2) DEFAULT NULL COMMENT '实际退款金额',
    `close_time` DATETIME DEFAULT NULL COMMENT '关闭时间',
    `close_reason` VARCHAR(255) DEFAULT NULL COMMENT '关闭原因',
    `exchange_order_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '换货新订单ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_after_sale_no` (`after_sale_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_order_item_id` (`order_item_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_sku_id` (`sku_id`),
    KEY `idx_status` (`status`),
    KEY `idx_type` (`type`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_user_status` (`user_id`, `status`),
    CONSTRAINT `fk_after_sale_order` FOREIGN KEY (`order_id`) REFERENCES `sales_order` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_after_sale_order_item` FOREIGN KEY (`order_item_id`) REFERENCES `sales_order_item` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_after_sale_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_after_sale_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_after_sale_sku` FOREIGN KEY (`sku_id`) REFERENCES `product_sku` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='售后表';

-- ----------------------------
-- 售后记录表（售后进度/日志）
-- ----------------------------
DROP TABLE IF EXISTS `after_sale_record`;
CREATE TABLE `after_sale_record` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `after_sale_id` BIGINT UNSIGNED NOT NULL COMMENT '售后单ID',
    `after_sale_no` VARCHAR(64) NOT NULL COMMENT '售后单号（冗余）',
    `operator_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '操作人ID（0为系统）',
    `operator_type` TINYINT NOT NULL DEFAULT 1 COMMENT '操作人类型：1-用户，2-客服，3-系统',
    `operator_name` VARCHAR(64) NOT NULL COMMENT '操作人名称',
    `action` VARCHAR(64) NOT NULL COMMENT '操作动作（如：申请售后、审核通过、填写物流等）',
    `operation` VARCHAR(255) NOT NULL COMMENT '操作内容',
    `before_status` TINYINT DEFAULT NULL COMMENT '操作前状态',
    `after_status` TINYINT NOT NULL COMMENT '操作后状态',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `ip_address` VARCHAR(64) DEFAULT NULL COMMENT '操作IP',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_after_sale_id` (`after_sale_id`),
    KEY `idx_after_sale_no` (`after_sale_no`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_action` (`action`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_after_sale_record_sale` FOREIGN KEY (`after_sale_id`) REFERENCES `after_sale` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='售后记录表';


-- ============================================================
-- 第五部分：Agent类表
-- ============================================================

-- ----------------------------
-- 会话表
-- ----------------------------
DROP TABLE IF EXISTS `agent_session`;
CREATE TABLE `agent_session` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `session_no` VARCHAR(64) NOT NULL COMMENT '会话编号',
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '用户ID',
    `title` VARCHAR(255) DEFAULT NULL COMMENT '会话标题',
    `status` VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-活跃，CLOSED-已关闭，EXPIRED-已过期',
    `source` VARCHAR(32) DEFAULT NULL COMMENT '来源：WEB-网页，APP-应用，MINI_PROGRAM-小程序',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_session_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Agent会话表';

-- ----------------------------
-- 消息表
-- ----------------------------
DROP TABLE IF EXISTS `agent_message`;
CREATE TABLE `agent_message` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `session_id` BIGINT UNSIGNED NOT NULL COMMENT '会话ID',
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '用户ID',
    `role` VARCHAR(32) NOT NULL COMMENT '角色：USER-用户，ASSISTANT-助手，SYSTEM-系统，TOOL-工具',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `tool_calls` JSON DEFAULT NULL COMMENT '工具调用信息（JSON格式）',
    `tool_results` JSON DEFAULT NULL COMMENT '工具执行结果（JSON格式）',
    `token_count` INT DEFAULT 0 COMMENT 'Token总数',
    `input_tokens` INT DEFAULT 0 COMMENT '输入Token数',
    `output_tokens` INT DEFAULT 0 COMMENT '输出Token数',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_message_session` FOREIGN KEY (`session_id`) REFERENCES `agent_session` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Agent消息表';

-- ----------------------------
-- 长期记忆表
-- ----------------------------
DROP TABLE IF EXISTS `agent_memory`;
CREATE TABLE `agent_memory` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '用户ID',
    `memory_type` VARCHAR(32) NOT NULL COMMENT '记忆类型：PREFERENCE-偏好，BUDGET-预算，SIZE-尺码，OTHER-其他',
    `memory_key` VARCHAR(128) NOT NULL COMMENT '记忆键',
    `memory_value` TEXT NOT NULL COMMENT '记忆值',
    `confidence` DECIMAL(3,2) DEFAULT 1.00 COMMENT '置信度（0-1）',
    `source_session_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '来源会话ID',
    `expire_at` DATETIME DEFAULT NULL COMMENT '过期时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_memory_type` (`memory_type`),
    KEY `idx_memory_key` (`memory_key`),
    KEY `idx_expire_at` (`expire_at`),
    CONSTRAINT `fk_memory_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_memory_session` FOREIGN KEY (`source_session_id`) REFERENCES `agent_session` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Agent长期记忆表';

-- ----------------------------
-- 工具调用日志表
-- ----------------------------
DROP TABLE IF EXISTS `agent_tool_log`;
CREATE TABLE `agent_tool_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `session_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '会话ID',
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '用户ID',
    `message_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联消息ID',
    `tool_name` VARCHAR(64) NOT NULL COMMENT '工具名称',
    `input_json` JSON DEFAULT NULL COMMENT '输入参数',
    `output_json` JSON DEFAULT NULL COMMENT '输出结果',
    `success` TINYINT NOT NULL DEFAULT 1 COMMENT '是否成功：0-失败，1-成功',
    `error_message` TEXT DEFAULT NULL COMMENT '错误信息',
    `cost_ms` BIGINT DEFAULT NULL COMMENT '执行耗时（毫秒）',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_message_id` (`message_id`),
    KEY `idx_tool_name` (`tool_name`),
    KEY `idx_success` (`success`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_session_created` (`session_id`, `created_at`),
    CONSTRAINT `fk_tool_log_session` FOREIGN KEY (`session_id`) REFERENCES `agent_session` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_tool_log_message` FOREIGN KEY (`message_id`) REFERENCES `agent_message` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Agent工具调用日志表';

-- ----------------------------
-- 审计日志表
-- ----------------------------
DROP TABLE IF EXISTS `agent_audit_log`;
CREATE TABLE `agent_audit_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `session_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联会话ID',
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '用户ID',
    `audit_type` TINYINT NOT NULL COMMENT '审计类型：1-敏感操作，2-数据修改，3-权限变更，4-异常行为',
    `action` VARCHAR(64) NOT NULL COMMENT '操作名称',
    `resource` VARCHAR(128) DEFAULT NULL COMMENT '操作资源',
    `resource_id` VARCHAR(64) DEFAULT NULL COMMENT '资源标识',
    `before_data` JSON DEFAULT NULL COMMENT '操作前数据',
    `after_data` JSON DEFAULT NULL COMMENT '操作后数据',
    `description` TEXT DEFAULT NULL COMMENT '操作描述',
    `risk_level` TINYINT DEFAULT 1 COMMENT '风险等级：1-低，2-中，3-高',
    `ip_address` VARCHAR(64) DEFAULT NULL COMMENT '用户IP',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT 'User-Agent',
    `result` TINYINT DEFAULT 1 COMMENT '操作结果：1-成功，2-失败',
    `reason` VARCHAR(255) DEFAULT NULL COMMENT '结果原因',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_audit_type` (`audit_type`),
    KEY `idx_action` (`action`),
    KEY `idx_resource` (`resource`),
    KEY `idx_risk_level` (`risk_level`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_user_created` (`user_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Agent审计日志表';

-- ----------------------------
-- Token消耗日志表
-- ----------------------------
DROP TABLE IF EXISTS `token_usage_log`;
CREATE TABLE `token_usage_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `session_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '会话ID',
    `message_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '消息ID',
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '用户ID',
    `model` VARCHAR(64) NOT NULL COMMENT '使用的模型',
    `provider` VARCHAR(64) NOT NULL COMMENT '模型提供商',
    `prompt_tokens` INT NOT NULL DEFAULT 0 COMMENT '提示词Token数',
    `completion_tokens` INT NOT NULL DEFAULT 0 COMMENT '生成内容Token数',
    `total_tokens` INT NOT NULL DEFAULT 0 COMMENT '总Token数',
    `cached_tokens` INT NOT NULL DEFAULT 0 COMMENT '缓存命中Token数',
    `prompt_cost` DECIMAL(10,6) DEFAULT 0.000000 COMMENT '提示词成本',
    `completion_cost` DECIMAL(10,6) DEFAULT 0.000000 COMMENT '生成成本',
    `total_cost` DECIMAL(10,6) DEFAULT 0.000000 COMMENT '总成本',
    `currency` VARCHAR(8) DEFAULT 'USD' COMMENT '货币单位',
    `api_endpoint` VARCHAR(255) DEFAULT NULL COMMENT 'API端点',
    `request_id` VARCHAR(128) DEFAULT NULL COMMENT '请求追踪ID',
    `response_time_ms` INT DEFAULT NULL COMMENT '响应时间（毫秒）',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-成功，2-失败',
    `error_message` TEXT DEFAULT NULL COMMENT '错误信息',
    `billing_date` DATE NOT NULL COMMENT '计费日期',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_message_id` (`message_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_model` (`model`),
    KEY `idx_billing_date` (`billing_date`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_user_billing` (`user_id`, `billing_date`),
    CONSTRAINT `fk_token_session` FOREIGN KEY (`session_id`) REFERENCES `agent_session` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_token_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Token消耗日志表';


-- ============================================================
-- 第六部分：安全风控类表
-- ============================================================

-- ----------------------------
-- 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '操作用户ID',
    `username` VARCHAR(64) DEFAULT NULL COMMENT '用户名（快照）',
    `nickname` VARCHAR(64) DEFAULT NULL COMMENT '昵称（快照）',
    `operation_type` VARCHAR(64) NOT NULL COMMENT '操作类型',
    `operation_module` VARCHAR(64) DEFAULT NULL COMMENT '操作模块',
    `operation_desc` VARCHAR(255) NOT NULL COMMENT '操作描述',
    `request_method` VARCHAR(16) DEFAULT NULL COMMENT '请求方法',
    `request_url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
    `request_params` JSON DEFAULT NULL COMMENT '请求参数',
    `response_data` JSON DEFAULT NULL COMMENT '响应数据',
    `execution_time_ms` INT DEFAULT NULL COMMENT '执行耗时（毫秒）',
    `ip_address` VARCHAR(64) DEFAULT NULL COMMENT '操作IP',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT 'User-Agent',
    `device_info` VARCHAR(255) DEFAULT NULL COMMENT '设备信息',
    `os_info` VARCHAR(128) DEFAULT NULL COMMENT '操作系统',
    `browser_info` VARCHAR(128) DEFAULT NULL COMMENT '浏览器信息',
    `location` VARCHAR(128) DEFAULT NULL COMMENT '地理位置',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-成功，2-失败',
    `error_msg` TEXT DEFAULT NULL COMMENT '错误信息',
    `biz_type` VARCHAR(64) DEFAULT NULL COMMENT '业务类型',
    `biz_id` VARCHAR(64) DEFAULT NULL COMMENT '业务标识',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_operation_type` (`operation_type`),
    KEY `idx_operation_module` (`operation_module`),
    KEY `idx_ip_address` (`ip_address`),
    KEY `idx_status` (`status`),
    KEY `idx_biz_type` (`biz_type`),
    KEY `idx_biz_id` (`biz_id`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_user_created` (`user_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ----------------------------
-- 风险事件表
-- ----------------------------
DROP TABLE IF EXISTS `risk_event`;
CREATE TABLE `risk_event` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `event_id` VARCHAR(64) NOT NULL COMMENT '事件唯一标识',
    `event_type` TINYINT NOT NULL COMMENT '事件类型：1-登录异常，2-高频操作，3-敏感操作，4-资金异常，5-数据异常',
    `risk_level` TINYINT NOT NULL COMMENT '风险等级：1-低，2-中，3-高，4-严重',
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联用户ID',
    `user_info` JSON DEFAULT NULL COMMENT '用户信息快照',
    `scene` VARCHAR(64) NOT NULL COMMENT '场景（login/order/pay等）',
    `trigger_rule` VARCHAR(128) NOT NULL COMMENT '触发的规则',
    `rule_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '规则ID',
    `event_data` JSON NOT NULL COMMENT '事件数据',
    `ip_address` VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
    `device_fingerprint` VARCHAR(255) DEFAULT NULL COMMENT '设备指纹',
    `location` VARCHAR(128) DEFAULT NULL COMMENT '地理位置',
    `description` TEXT DEFAULT NULL COMMENT '事件描述',
    `suggestion` VARCHAR(255) DEFAULT NULL COMMENT '处理建议',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '处理状态：1-待处理，2-处理中，3-已处理，4-已忽略',
    `handler_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '处理人ID',
    `handler_name` VARCHAR(64) DEFAULT NULL COMMENT '处理人名称',
    `handle_action` TINYINT DEFAULT NULL COMMENT '处理动作：1-放行，2-拦截，3-人工审核，4-加强验证',
    `handle_result` TEXT DEFAULT NULL COMMENT '处理结果',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `related_events` JSON DEFAULT NULL COMMENT '关联事件ID列表',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_event_id` (`event_id`),
    KEY `idx_event_type` (`event_type`),
    KEY `idx_risk_level` (`risk_level`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_scene` (`scene`),
    KEY `idx_rule_id` (`rule_id`),
    KEY `idx_status` (`status`),
    KEY `idx_ip_address` (`ip_address`),
    KEY `idx_device_fingerprint` (`device_fingerprint`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_handle_time` (`handle_time`),
    KEY `idx_level_status` (`risk_level`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='风险事件表';


-- ============================================================
-- 恢复外键检查
-- ============================================================
SET FOREIGN_KEY_CHECKS = 1;
