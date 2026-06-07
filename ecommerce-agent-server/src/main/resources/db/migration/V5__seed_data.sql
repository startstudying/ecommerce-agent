-- ============================================================
-- 电商Agent系统数据初始化脚本
-- Database: ecommerce_agent
-- MySQL Version: 8.0+
-- ============================================================

-- 关闭外键检查以允许按依赖顺序插入
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 第零部分：默认租户与店铺数据初始化（多租户SaaS基础数据）
-- ============================================================

-- 默认租户
INSERT INTO `tenant` (`id`, `tenant_code`, `tenant_name`, `tenant_type`, `contact_name`, `contact_phone`, `contact_email`, `status`, `is_platform`, `created_at`, `updated_at`) VALUES
(1, 'demo_tenant', '默认演示商户', 1, '管理员', '13800000001', 'admin@example.com', 1, 0, NOW(), NOW());

-- 默认店铺
INSERT INTO `shop` (`id`, `tenant_id`, `shop_code`, `shop_name`, `shop_type`, `status`, `is_main`, `created_at`, `updated_at`) VALUES
(1, 1, 'demo_shop', '默认演示店铺', 1, 1, 1, NOW(), NOW());

-- 店铺配置
INSERT INTO `shop_config` (`shop_id`, `tenant_id`, `agent_enabled`, `agent_welcome_message`, `agent_style`, `auto_create_draft`, `auto_recommend_product`, `enable_after_sale`, `default_shipping_time`, `default_return_days`, `manual_service_enabled`, `manual_service_hours`, `escalation_threshold`, `escalation_amount`, `primary_color`, `created_at`, `updated_at`) VALUES
(1, 1, 1, '你好！我是您的智能购物助手，有什么可以帮您的吗？', 'FRIENDLY', 0, 1, 1, '48小时内发货', 7, 1, '9:00-18:00', 3, 500.00, '#1677ff', NOW(), NOW());

-- ============================================================
-- 第一部分：角色数据初始化
-- ============================================================

INSERT INTO `role` (`role_code`, `role_name`, `description`, `role_level`, `status`, `created_at`) VALUES
('BUYER', '普通买家', '平台普通购物用户角色', 1, 1, NOW()),
('CUSTOMER_SERVICE', '客服', '一线客服人员，处理日常售后咨询', 2, 1, NOW()),
('SENIOR_CUSTOMER_SERVICE', '高级客服', '高级客服人员，处理复杂售后问题', 3, 1, NOW()),
('MERCHANT', '商户', '商家/卖家角色，管理商品和订单', 4, 1, NOW()),
('OPERATOR', '运营', '平台运营人员，管理商品和营销活动', 5, 1, NOW()),
('WAREHOUSE', '仓库管理员', '仓库管理人员，处理发货和库存', 5, 1, NOW()),
('FINANCE', '财务', '财务人员，处理退款和结算', 5, 1, NOW()),
('ADMIN', '超级管理员', '系统超级管理员，拥有所有权限', 10, 1, NOW());


-- ============================================================
-- 第二部分：权限数据初始化
-- ============================================================

-- 系统管理权限
INSERT INTO `permission` (`permission_code`, `permission_name`, `parent_id`, `permission_type`, `path`, `icon`, `sort_order`, `description`, `status`) VALUES
('system', '系统管理', 0, 1, '/system', 'SettingOutlined', 100, '系统管理模块', 1),
('system:user', '用户管理', 0, 1, '/system/user', 'UserOutlined', 101, '用户管理', 1),
('system:user:list', '用户列表', 0, 3, '/api/user/list', NULL, 102, '查看用户列表', 1),
('system:user:add', '新增用户', 0, 3, '/api/user/add', NULL, 103, '新增用户', 1),
('system:user:edit', '编辑用户', 0, 3, '/api/user/edit', NULL, 104, '编辑用户', 1),
('system:user:delete', '删除用户', 0, 3, '/api/user/delete', NULL, 105, '删除用户', 1),
('system:role', '角色管理', 0, 1, '/system/role', 'TeamOutlined', 110, '角色管理', 1),
('system:role:list', '角色列表', 0, 3, '/api/role/list', NULL, 111, '查看角色列表', 1),
('system:role:add', '新增角色', 0, 3, '/api/role/add', NULL, 112, '新增角色', 1),
('system:role:edit', '编辑角色', 0, 3, '/api/role/edit', NULL, 113, '编辑角色', 1),
('system:permission', '权限管理', 0, 1, '/system/permission', 'SafetyOutlined', 120, '权限管理', 1),
('system:log', '操作日志', 0, 1, '/system/log', 'FileTextOutlined', 130, '操作日志', 1);

-- 商品管理权限
INSERT INTO `permission` (`permission_code`, `permission_name`, `parent_id`, `permission_type`, `path`, `icon`, `sort_order`, `description`, `status`) VALUES
('product', '商品管理', 0, 1, '/product', 'ShoppingOutlined', 200, '商品管理模块', 1),
('product:list', '商品列表', 0, 1, '/product/list', NULL, 201, '商品列表', 1),
('product:add', '新增商品', 0, 3, '/api/product/add', NULL, 202, '新增商品', 1),
('product:edit', '编辑商品', 0, 3, '/api/product/edit', NULL, 203, '编辑商品', 1),
('product:delete', '删除商品', 0, 3, '/api/product/delete', NULL, 204, '删除商品', 1),
('product:category', '分类管理', 0, 1, '/product/category', 'TagsOutlined', 210, '商品分类管理', 1),
('product:review', '评价管理', 0, 1, '/product/review', 'StarOutlined', 220, '商品评价管理', 1),
('product:inventory', '库存管理', 0, 1, '/product/inventory', 'InboxOutlined', 230, '库存管理', 1);

-- 订单管理权限
INSERT INTO `permission` (`permission_code`, `permission_name`, `parent_id`, `permission_type`, `path`, `icon`, `sort_order`, `description`, `status`) VALUES
('order', '订单管理', 0, 1, '/order', 'ShoppingCartOutlined', 300, '订单管理模块', 1),
('order:list', '订单列表', 0, 1, '/order/list', NULL, 301, '订单列表', 1),
('order:detail', '订单详情', 0, 3, '/api/order/detail', NULL, 302, '查看订单详情', 1),
('order:edit', '编辑订单', 0, 3, '/api/order/edit', NULL, 303, '编辑订单', 1),
('order:cancel', '取消订单', 0, 3, '/api/order/cancel', NULL, 304, '取消订单', 1),
('order:delivery', '订单发货', 0, 3, '/api/order/delivery', NULL, 305, '订单发货', 1);

-- 售后管理权限
INSERT INTO `permission` (`permission_code`, `permission_name`, `parent_id`, `permission_type`, `path`, `icon`, `sort_order`, `description`, `status`) VALUES
('aftersale', '售后管理', 0, 1, '/aftersale', 'CustomerServiceOutlined', 400, '售后管理模块', 1),
('aftersale:list', '售后列表', 0, 1, '/aftersale/list', NULL, 401, '售后列表', 1),
('aftersale:audit', '售后审核', 0, 3, '/api/aftersale/audit', NULL, 402, '审核售后申请', 1),
('aftersale:refund', '退款处理', 0, 3, '/api/aftersale/refund', NULL, 403, '处理退款', 1);

-- 营销管理权限
INSERT INTO `permission` (`permission_code`, `permission_name`, `parent_id`, `permission_type`, `path`, `icon`, `sort_order`, `description`, `status`) VALUES
('marketing', '营销管理', 0, 1, '/marketing', 'GiftOutlined', 500, '营销管理模块', 1),
('marketing:coupon', '优惠券管理', 0, 1, '/marketing/coupon', 'TicketOutlined', 501, '优惠券管理', 1),
('marketing:coupon:add', '新增优惠券', 0, 3, '/api/coupon/add', NULL, 502, '新增优惠券', 1);

-- Agent管理权限
INSERT INTO `permission` (`permission_code`, `permission_name`, `parent_id`, `permission_type`, `path`, `icon`, `sort_order`, `description`, `status`) VALUES
('agent', 'Agent管理', 0, 1, '/agent', 'RobotOutlined', 600, 'Agent管理模块', 1),
('agent:session', '会话管理', 0, 1, '/agent/session', 'MessageOutlined', 601, 'Agent会话管理', 1),
('agent:memory', '记忆管理', 0, 1, '/agent/memory', 'DatabaseOutlined', 602, 'Agent记忆管理', 1),
('agent:log', '日志查看', 0, 1, '/agent/log', 'FileSearchOutlined', 603, 'Agent日志查看', 1),
('agent:config', '配置管理', 0, 1, '/agent/config', 'SettingOutlined', 604, 'Agent配置管理', 1);

-- 数据报表权限
INSERT INTO `permission` (`permission_code`, `permission_name`, `parent_id`, `permission_type`, `path`, `icon`, `sort_order`, `description`, `status`) VALUES
('report', '数据报表', 0, 1, '/report', 'BarChartOutlined', 700, '数据报表模块', 1),
('report:sales', '销售报表', 0, 1, '/report/sales', 'LineChartOutlined', 701, '销售报表', 1),
('report:product', '商品报表', 0, 1, '/report/product', 'PieChartOutlined', 702, '商品报表', 1),
('report:user', '用户报表', 0, 1, '/report/user', 'UsergroupAddOutlined', 703, '用户报表', 1);

-- 更新父权限ID（需要先插入才能获取ID，这里假设ID从1开始自增）
-- 实际应用中可以通过存储过程或程序来设置正确的父子关系
-- 这里简化处理，假设parent_id不需要立即设置或在应用中处理


-- ============================================================
-- 第三部分：角色权限关联数据
-- ============================================================

-- ADMIN拥有所有权限（通过视具体情况添加）

-- BUYER拥有基本购物权限
-- INSERT INTO `role_permission` (`role_id`, `permission_id`) VALUES
-- (1, 权限ID对应product:list等);


-- ============================================================
-- 第四部分：商品分类数据初始化
-- ============================================================

-- 一级分类
INSERT INTO `product_category` (`parent_id`, `category_code`, `category_name`, `category_level`, `icon_url`, `sort_order`, `is_show`, `description`) VALUES
(0, 'digital', '数码电器', 1, 'https://example.com/icon/digital.png', 10, 1, '手机、电脑、数码配件等'),
(0, 'clothing', '服饰内衣', 1, 'https://example.com/icon/clothing.png', 20, 1, '男女服装、内衣、配饰等'),
(0, 'beauty', '美妆护肤', 1, 'https://example.com/icon/beauty.png', 30, 1, '护肤品、彩妆、香水等'),
(0, 'grocery', '食品生鲜', 1, 'https://example.com/icon/grocery.png', 40, 1, '零食、生鲜、饮料等'),
(0, 'home', '家居日用', 1, 'https://example.com/icon/home.png', 50, 1, '家具、家纺、日用品等'),
(0, 'sports', '运动户外', 1, 'https://example.com/icon/sports.png', 60, 1, '运动装备、户外用品等'),
(0, 'mother', '母婴用品', 1, 'https://example.com/icon/mother.png', 70, 1, '奶粉、尿布、婴儿用品等'),
(0, 'books', '图书文具', 1, 'https://example.com/icon/books.png', 80, 1, '图书、文具、办公用品等');

-- 假设一级分类ID从1开始
-- 数码电器二级分类
INSERT INTO `product_category` (`parent_id`, `category_code`, `category_name`, `category_level`, `icon_url`, `sort_order`, `is_show`, `description`) VALUES
(1, 'mobile', '手机', 2, NULL, 11, 1, '智能手机、功能手机'),
(1, 'computer', '电脑办公', 2, NULL, 12, 1, '笔记本、台式机、配件'),
(1, 'tablet', '平板电脑', 2, NULL, 13, 1, 'iPad、安卓平板'),
(1, 'accessories', '数码配件', 2, NULL, 14, 1, '充电器、耳机、数据线'),
(1, 'camera', '摄影摄像', 2, NULL, 15, 1, '相机、镜头、配件');

-- 服饰内衣二级分类
INSERT INTO `product_category` (`parent_id`, `category_code`, `category_name`, `category_level`, `icon_url`, `sort_order`, `is_show`, `description`) VALUES
(2, 'men', '男装', 2, NULL, 21, 1, 'T恤、衬衫、裤子、外套'),
(2, 'women', '女装', 2, NULL, 22, 1, '连衣裙、上衣、裤子、外套'),
(2, 'underwear', '内衣', 2, NULL, 23, 1, '文胸、内裤、家居服'),
(2, 'accessories', '配饰', 2, NULL, 24, 1, '包包、围巾、帽子');

-- 美妆护肤二级分类
INSERT INTO `product_category` (`parent_id`, `category_code`, `category_name`, `category_level`, `icon_url`, `sort_order`, `is_show`, `description`) VALUES
(3, 'skincare', '面部护肤', 2, NULL, 31, 1, '洁面、水乳、精华、面霜'),
(3, 'makeup', '彩妆香氛', 2, NULL, 32, 1, '口红、眼影、粉底、香水'),
(3, 'body', '身体护理', 2, NULL, 33, 1, '沐浴露、身体乳、护手霜');

-- 食品生鲜二级分类
INSERT INTO `product_category` (`parent_id`, `category_code`, `category_name`, `category_level`, `icon_url`, `sort_order`, `is_show`, `description`) VALUES
(4, 'snacks', '休闲零食', 2, NULL, 41, 1, '坚果、糖果、饼干'),
(4, 'fresh', '生鲜水果', 2, NULL, 42, 1, '水果、蔬菜、肉类'),
(4, 'drinks', '饮料冲调', 2, NULL, 43, 1, '果汁、咖啡、茶叶'),
(4, 'instant', '方便速食', 2, NULL, 44, 1, '方便面、自热火锅');

-- 家居日用二级分类
INSERT INTO `product_category` (`parent_id`, `category_code`, `category_name`, `category_level`, `icon_url`, `sort_order`, `is_show`, `description`) VALUES
(5, 'furniture', '家具', 2, NULL, 51, 1, '沙发、床、桌椅'),
(5, 'textile', '家纺', 2, NULL, 52, 1, '床上四件套、被子、枕头'),
(5, 'daily', '日用百货', 2, NULL, 53, 1, '收纳、清洁、厨具'),
(5, 'decoration', '家居装饰', 2, NULL, 54, 1, '摆件、挂画、花艺');


-- ============================================================
-- 第五部分：测试用户数据（可选，用于演示）
-- ============================================================

-- 测试用户（密码需要加密，这里使用示例占位符）
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `phone`, `gender`, `status`, `user_type`, `created_at`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '管理员', 'admin@example.com', '13800000001', 1, 1, 3, NOW()),
('test_user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '测试用户', 'test@example.com', '13800000002', 1, 1, 1, NOW()),
('demo_buyer', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '演示买家', 'buyer@example.com', '13800000003', 2, 1, 1, NOW()),
('demo_service', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '演示客服', 'service@example.com', '13800000004', 2, 1, 1, NOW());

-- 租户员工关联：admin用户绑定为默认租户所有者
INSERT INTO `tenant_user` (`tenant_id`, `user_id`, `nickname_in_tenant`, `role`, `is_default_shop`, `status`, `joined_at`, `created_at`, `updated_at`) VALUES
(1, 1, '管理员', 'OWNER', 1, 1, NOW(), NOW(), NOW());

-- 默认租户订阅企业版套餐（plan_id=3 ENTERPRISE），无限额度用于演示
INSERT INTO `subscription` (`tenant_id`, `plan_id`, `subscription_no`, `billing_cycle`, `amount`, `currency`, `status`, `start_date`, `end_date`, `auto_renew`, `next_billing_at`, `created_at`, `updated_at`) VALUES
(1, 3, 'SUB-DEMO-001', 'YEARLY', 0.00, 'CNY', 1, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 100 YEAR), 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), NOW(), NOW());


-- ============================================================
-- 第六部分：测试商品数据（用于演示）
-- ============================================================

-- 测试商品1：iPhone 15 Pro（分类ID为9，mobile分类）
INSERT INTO `product` (`product_code`, `product_name`, `subtitle`, `category_id`, `brand`, `main_image`, `images`, `detail`, `origin_price`, `price`, `unit`, `stock`, `sales_count`, `status`, `is_hot`, `is_new`, `is_recommend`, `weight`, `tenant_id`, `shop_id`, `seo_title`, `created_at`) VALUES
('P100001', 'Apple iPhone 15 Pro', '钛金属设计，A17 Pro芯片，4800万像素主摄', 9, 'Apple', 'https://example.com/images/iphone15pro/main.jpg', '["https://example.com/images/iphone15pro/1.jpg", "https://example.com/images/iphone15pro/2.jpg"]', '<h1>iPhone 15 Pro</h1><p>强悍性能，专业影像</p>', 8999.00, 7999.00, '件', 1000, 328, 1, 1, 1, 1, 0.20, 1, 1, 'Apple iPhone 15 Pro 苹果15Pro', NOW());

-- 测试商品2：MacBook Pro 14英寸（分类ID为10，computer分类）
INSERT INTO `product` (`product_code`, `product_name`, `subtitle`, `category_id`, `brand`, `main_image`, `images`, `detail`, `origin_price`, `price`, `unit`, `stock`, `sales_count`, `status`, `is_hot`, `is_new`, `is_recommend`, `weight`, `tenant_id`, `shop_id`, `seo_title`, `created_at`) VALUES
('P100002', 'Apple MacBook Pro 14英寸', 'M3 Pro芯片，专业级性能，Liquid视网膜XDR显示屏', 10, 'Apple', 'https://example.com/images/macbookpro14/main.jpg', '["https://example.com/images/macbookpro14/1.jpg"]', '<h1>MacBook Pro 14英寸</h1><p>专业级生产力工具</p>', 16999.00, 14999.00, '件', 500, 156, 1, 1, 1, 1, 1.60, 1, 1, 'Apple MacBook Pro 14 M3芯片', NOW());

-- 测试商品3：雅诗兰黛小棕瓶（分类ID为20，skincare分类）
INSERT INTO `product` (`product_code`, `product_name`, `subtitle`, `category_id`, `brand`, `main_image`, `images`, `detail`, `origin_price`, `price`, `unit`, `stock`, `sales_count`, `status`, `is_hot`, `is_new`, `is_recommend`, `weight`, `tenant_id`, `shop_id`, `seo_title`, `created_at`) VALUES
('P200001', 'Estee Lauder 雅诗兰黛小棕瓶精华', '修护肌底，维稳保湿，淡化细纹', 20, 'Estee Lauder', 'https://example.com/images/anr/main.jpg', '["https://example.com/images/anr/1.jpg"]', '<h1>雅诗兰黛特润修护肌活精华露</h1><p>第七代小棕瓶</p>', 1080.00, 850.00, '件', 2000, 892, 1, 1, 0, 1, 0.30, 1, 1, '雅诗兰黛小棕瓶 第七代ANR精华', NOW());

-- 测试商品4：三只松鼠坚果礼盒（分类ID为22，snacks分类）
INSERT INTO `product` (`product_code`, `product_name`, `subtitle`, `category_id`, `brand`, `main_image`, `images`, `detail`, `origin_price`, `price`, `unit`, `stock`, `sales_count`, `status`, `is_hot`, `is_new`, `is_recommend`, `weight`, `tenant_id`, `shop_id`, `seo_title`, `created_at`) VALUES
('P300001', '三只松鼠坚果大礼包', '9袋装，节日送礼优选，混合坚果干果', 22, '三只松鼠', 'https://example.com/images/nuts/main.jpg', '["https://example.com/images/nuts/1.jpg"]', '<h1>三只松鼠坚果大礼包</h1><p>好吃不上火</p>', 168.00, 128.00, '件', 3000, 2156, 1, 1, 0, 1, 1.50, 1, 1, '三只松鼠坚果大礼包 零食', NOW());

-- 测试商品5：纯棉床上四件套（分类ID为28，textile分类）
INSERT INTO `product` (`product_code`, `product_name`, `subtitle`, `category_id`, `brand`, `main_image`, `images`, `detail`, `origin_price`, `price`, `unit`, `stock`, `sales_count`, `status`, `is_hot`, `is_new`, `is_recommend`, `weight`, `tenant_id`, `shop_id`, `seo_title`, `created_at`) VALUES
('P400001', '水星家纺纯棉床上四件套', '100%纯棉，亲肤透气，多种花色可选', 28, '水星家纺', 'https://example.com/images/bedding/main.jpg', '["https://example.com/images/bedding/1.jpg"]', '<h1>水星家纺纯棉四件套</h1><p>舒适好睡眠</p>', 599.00, 399.00, '件', 800, 567, 1, 0, 0, 1, 2.00, 1, 1, '水星家纺四件套纯棉床上用品', NOW());

-- 获取刚插入的商品ID（假设从1开始自增）
-- iPhone 15 Pro SKU数据
INSERT INTO `product_sku` (`sku_code`, `product_id`, `sku_name`, `sku_specs`, `price`, `origin_price`, `stock`, `stock_warning`, `sku_image`, `barcode`, `status`, `sales_count`, `tenant_id`, `shop_id`, `created_at`) VALUES
('SKU100001-001', 1, '原色钛金属-128GB', '{"color":"原色钛金属","storage":"128GB"}', 7999.00, 8999.00, 200, 20, 'https://example.com/images/iphone15pro/natural128.jpg', '6941234567890', 1, 89, 1, 1, NOW()),
('SKU100001-002', 1, '原色钛金属-256GB', '{"color":"原色钛金属","storage":"256GB"}', 8999.00, 9999.00, 150, 15, 'https://example.com/images/iphone15pro/natural256.jpg', '6941234567891', 1, 76, 1, 1, NOW()),
('SKU100001-003', 1, '蓝色钛金属-128GB', '{"color":"蓝色钛金属","storage":"128GB"}', 7999.00, 8999.00, 180, 18, 'https://example.com/images/iphone15pro/blue128.jpg', '6941234567892', 1, 58, 1, 1, NOW()),
('SKU100001-004', 1, '蓝色钛金属-256GB', '{"color":"蓝色钛金属","storage":"256GB"}', 8999.00, 9999.00, 120, 12, 'https://example.com/images/iphone15pro/blue256.jpg', '6941234567893', 1, 45, 1, 1, NOW()),
('SKU100001-005', 1, '白色钛金属-128GB', '{"color":"白色钛金属","storage":"128GB"}', 7999.00, 8999.00, 160, 16, 'https://example.com/images/iphone15pro/white128.jpg', '6941234567894', 1, 38, 1, 1, NOW()),
('SKU100001-006', 1, '黑色钛金属-256GB', '{"color":"黑色钛金属","storage":"256GB"}', 8999.00, 9999.00, 100, 10, 'https://example.com/images/iphone15pro/black256.jpg', '6941234567895', 1, 22, 1, 1, NOW());

-- MacBook Pro SKU数据
INSERT INTO `product_sku` (`sku_code`, `product_id`, `sku_name`, `sku_specs`, `price`, `origin_price`, `stock`, `stock_warning`, `sku_image`, `barcode`, `status`, `sales_count`, `tenant_id`, `shop_id`, `created_at`) VALUES
('SKU100002-001', 2, '深空黑色-18GB+512GB', '{"color":"深空黑色","memory":"18GB","storage":"512GB"}', 14999.00, 16999.00, 80, 8, 'https://example.com/images/macbookpro14/spaceblack.jpg', '6941234567900', 1, 45, 1, 1, NOW()),
('SKU100002-002', 2, '深空黑色-36GB+1TB', '{"color":"深空黑色","memory":"36GB","storage":"1TB"}', 18999.00, 20999.00, 60, 6, 'https://example.com/images/macbookpro14/spaceblack1t.jpg', '6941234567901', 1, 38, 1, 1, NOW()),
('SKU100002-003', 2, '银色-18GB+512GB', '{"color":"银色","memory":"18GB","storage":"512GB"}', 14999.00, 16999.00, 70, 7, 'https://example.com/images/macbookpro14/silver.jpg', '6941234567902', 1, 42, 1, 1, NOW()),
('SKU100002-004', 2, '银色-36GB+1TB', '{"color":"银色","memory":"36GB","storage":"1TB"}', 18999.00, 20999.00, 50, 5, 'https://example.com/images/macbookpro14/silver1t.jpg', '6941234567903', 1, 31, 1, 1, NOW());

-- 雅诗兰黛小棕瓶 SKU数据
INSERT INTO `product_sku` (`sku_code`, `product_id`, `sku_name`, `sku_specs`, `price`, `origin_price`, `stock`, `stock_warning`, `sku_image`, `barcode`, `status`, `sales_count`, `tenant_id`, `shop_id`, `created_at`) VALUES
('SKU200001-001', 3, '30ml', '{"volume":"30ml"}', 650.00, 850.00, 500, 50, 'https://example.com/images/anr/30ml.jpg', '6941234567910', 1, 285, 1, 1, NOW()),
('SKU200001-002', 3, '50ml', '{"volume":"50ml"}', 850.00, 1080.00, 400, 40, 'https://example.com/images/anr/50ml.jpg', '6941234567911', 1, 312, 1, 1, NOW()),
('SKU200001-003', 3, '100ml', '{"volume":"100ml"}', 1280.00, 1580.00, 300, 30, 'https://example.com/images/anr/100ml.jpg', '6941234567912', 1, 198, 1, 1, NOW());

-- 三只松鼠坚果礼盒 SKU数据
INSERT INTO `product_sku` (`sku_code`, `product_id`, `sku_name`, `sku_specs`, `price`, `origin_price`, `stock`, `stock_warning`, `sku_image`, `barcode`, `status`, `sales_count`, `tenant_id`, `shop_id`, `created_at`) VALUES
('SKU300001-001', 4, '红黄款-1418g', '{"style":"红黄款","weight":"1418g"}', 128.00, 168.00, 1500, 150, 'https://example.com/images/nuts/redyellow.jpg', '6941234567920', 1, 856, 1, 1, NOW()),
('SKU300001-002', 4, '蓝紫款-1635g', '{"style":"蓝紫款","weight":"1635g"}', 158.00, 198.00, 1200, 120, 'https://example.com/images/nuts/bluepurple.jpg', '6941234567921', 1, 643, 1, 1, NOW());

-- 水星家纺四件套 SKU数据
INSERT INTO `product_sku` (`sku_code`, `product_id`, `sku_name`, `sku_specs`, `price`, `origin_price`, `stock`, `stock_warning`, `sku_image`, `barcode`, `status`, `sales_count`, `tenant_id`, `shop_id`, `created_at`) VALUES
('SKU400001-001', 5, '简约条纹-1.5米床', '{"pattern":"简约条纹","size":"1.5米床"}', 399.00, 599.00, 200, 20, 'https://example.com/images/bedding/stripe15.jpg', '6941234567930', 1, 156, 1, 1, NOW()),
('SKU400001-002', 5, '简约条纹-1.8米床', '{"pattern":"简约条纹","size":"1.8米床"}', 459.00, 699.00, 180, 18, 'https://example.com/images/bedding/stripe18.jpg', '6941234567931', 1, 189, 1, 1, NOW()),
('SKU400001-003', 5, '清新花卉-1.5米床', '{"pattern":"清新花卉","size":"1.5米床"}', 429.00, 629.00, 150, 15, 'https://example.com/images/bedding/flower15.jpg', '6941234567932', 1, 134, 1, 1, NOW()),
('SKU400001-004', 5, '清新花卉-1.8米床', '{"pattern":"清新花卉","size":"1.8米床"}', 489.00, 729.00, 140, 14, 'https://example.com/images/bedding/flower18.jpg', '6941234567933', 1, 145, 1, 1, NOW());

-- 同步库存数据到库存表
INSERT INTO `inventory` (`sku_id`, `product_id`, `stock_quantity`, `available_quantity`, `locked_quantity`, `warning_quantity`, `version`, `tenant_id`, `shop_id`) VALUES
(1, 1, 200, 200, 0, 20, 0, 1, 1),
(2, 1, 150, 150, 0, 15, 0, 1, 1),
(3, 1, 180, 180, 0, 18, 0, 1, 1),
(4, 1, 120, 120, 0, 12, 0, 1, 1),
(5, 1, 160, 160, 0, 16, 0, 1, 1),
(6, 1, 100, 100, 0, 10, 0, 1, 1),
(7, 2, 80, 80, 0, 8, 0, 1, 1),
(8, 2, 60, 60, 0, 6, 0, 1, 1),
(9, 2, 70, 70, 0, 7, 0, 1, 1),
(10, 2, 50, 50, 0, 5, 0, 1, 1),
(11, 3, 500, 500, 0, 50, 0, 1, 1),
(12, 3, 400, 400, 0, 40, 0, 1, 1),
(13, 3, 300, 300, 0, 30, 0, 1, 1),
(14, 4, 1500, 1500, 0, 150, 0, 1, 1),
(15, 4, 1200, 1200, 0, 120, 0, 1, 1),
(16, 5, 200, 200, 0, 20, 0, 1, 1),
(17, 5, 180, 180, 0, 18, 0, 1, 1),
(18, 5, 150, 150, 0, 15, 0, 1, 1),
(19, 5, 140, 140, 0, 14, 0, 1, 1);


-- ============================================================
-- 第七部分：初始化优惠券数据
-- ============================================================

INSERT INTO `coupon` (`coupon_code`, `coupon_name`, `coupon_type`, `discount_type`, `discount_value`, `min_order_amount`, `max_discount_amount`, `total_quantity`, `remaining_quantity`, `per_user_limit`, `valid_days`, `start_time`, `end_time`, `scope_type`, `scope_targets`, `description`, `status`, `created_at`) VALUES
('NEWUSER100', '新用户满199减100', 1, 1, 100.00, 199.00, NULL, 10000, 10000, 1, 30, NULL, NULL, 1, NULL, '新注册用户专享，满199元可使用', 1, NOW()),
('DISCOUNT20', '全场8折券', 2, 2, 0.20, 0.00, 200.00, 5000, 5000, 2, NULL, DATE('2026-01-01'), DATE('2026-12-31'), 1, NULL, '最高优惠200元，不限品类', 1, NOW()),
('PHONE500', '手机数码减500', 1, 1, 500.00, 3000.00, NULL, 2000, 2000, 1, 15, NULL, NULL, 3, '[9, 10]', '购买手机数码产品满3000元可用', 1, NOW()),
('FREESHIP', '免运费券', 3, 1, 15.00, 0.00, NULL, 100000, 100000, 5, 7, NULL, NULL, 1, NULL, '全场免运费，单笔订单可用', 1, NOW()),
('BEAUTY200', '美妆护肤满299减200', 1, 1, 200.00, 299.00, NULL, 3000, 3000, 3, NULL, DATE('2026-05-01'), DATE('2026-06-30'), 3, '[20, 21]', '美妆护肤专场，满299元可用', 1, NOW());


-- ============================================================
-- 第八部分：给用户分配角色
-- ============================================================

-- admin -> ADMIN
INSERT INTO `user_role` (`user_id`, `role_id`) VALUES (1, 8);

-- test_user -> BUYER
INSERT INTO `user_role` (`user_id`, `role_id`) VALUES (2, 1);

-- demo_buyer -> BUYER
INSERT INTO `user_role` (`user_id`, `role_id`) VALUES (3, 1);

-- demo_service -> CUSTOMER_SERVICE
INSERT INTO `user_role` (`user_id`, `role_id`) VALUES (4, 2);


-- ============================================================
-- 第九部分：RAG知识库测试数据
-- ============================================================

-- 测试知识库文档（退货政策文档）
INSERT INTO `kb_document` (`tenant_id`, `shop_id`, `kb_id`, `doc_name`, `file_type`, `file_size`, `storage_path`, `status`, `version`, `chunk_count`, `error_message`, `uploaded_by`, `created_at`, `updated_at`) VALUES
(1, 1, 1, '店铺退货政策说明.pdf', 'PDF', 24576, '/uploads/tenant_1/shop_1/return_policy.pdf', 'ACTIVE', 1, 3, NULL, 1, NOW(), NOW());

-- 测试文档分块数据
INSERT INTO `kb_doc_chunk` (`tenant_id`, `shop_id`, `kb_id`, `doc_id`, `chunk_index`, `content`, `content_hash`, `token_count`, `page_no`, `section_title`, `vector_id`, `status`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 1, 0, '本店铺支持7天无理由退货。自签收之日起7天内，商品未使用、包装完好、配件齐全的情况下，可申请无理由退货。', 'a1b2c3d4e5f6', 45, 1, '退货政策概述', 'vec_001', 'ACTIVE', NOW(), NOW()),
(1, 1, 1, 1, 1, '特殊商品不退换：定制类商品、生鲜食品、贴身衣物、虚拟商品等不支持7天无理由退货。', 'b2c3d4e5f6g7', 32, 1, '不适用退货范围', 'vec_002', 'ACTIVE', NOW(), NOW()),
(1, 1, 1, 1, 2, '退货流程：1.进入"我的订单"申请售后；2.选择退货原因并提交；3.等待客服审核（1-2个工作日）；4.审核通过后寄回商品；5.仓库验收后3个工作日内退款。', 'c3d4e5f6g7h8', 58, 2, '退货流程说明', 'vec_003', 'ACTIVE', NOW(), NOW());

-- 测试索引任务数据
INSERT INTO `kb_index_task` (`tenant_id`, `shop_id`, `doc_id`, `task_type`, `status`, `retry_count`, `error_message`, `started_at`, `finished_at`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 'CREATE_INDEX', 'SUCCESS', 0, NULL, DATE_SUB(NOW(), INTERVAL 5 MINUTE), DATE_SUB(NOW(), INTERVAL 3 MINUTE), NOW(), NOW());


-- ============================================================
-- 第十部分：AI Skill 默认数据
-- ============================================================

INSERT INTO `ai_skill_definition` (`skill_code`, `skill_name`, `description`, `category`, `risk_level`, `system_prompt`, `input_schema`, `output_schema`, `status`, `is_builtin`, `sort_order`) VALUES
('product-title-generator', '商品标题生成', '根据商品信息自动生成SEO友好的商品标题', 'PRODUCT', 'LOW',
 '你是一位资深电商运营专家，擅长撰写高转化率的商品标题。请根据输入的商品信息，生成一个SEO友好的商品标题。\n要求：\n1. 标题长度控制在30-60个字符\n2. 包含品牌名、核心卖点、品类关键词\n3. 语言简洁有力，突出差异化优势\n4. 适合电商平台搜索优化\n\n请以JSON格式返回结果。',
 '{"type":"object","properties":{"product_name":{"type":"string","description":"商品名称"},"brand":{"type":"string","description":"品牌"},"category":{"type":"string","description":"商品分类"},"selling_points":{"type":"array","items":{"type":"string"},"description":"核心卖点列表"},"target_audience":{"type":"string","description":"目标人群"}},"required":["product_name","brand"]}',
 '{"type":"object","properties":{"title":{"type":"string","description":"生成的商品标题"},"keywords":{"type":"array","items":{"type":"string"},"description":"关键词列表"}}}',
 1, 1, 10),

('product-detail-writer', '商品详情文案', '根据商品信息生成详细的商品详情描述文案', 'PRODUCT', 'LOW',
 '你是一位专业的电商文案撰写专家。请根据输入的商品信息，生成详细且有吸引力的商品详情描述文案。\n要求：\n1. 文案结构清晰，包含产品亮点、使用场景、规格参数\n2. 语言生动有感染力，能激发购买欲\n3. 适当使用小标题分段，便于阅读\n4. 突出产品独特卖点和用户利益\n\n请以JSON格式返回结果。',
 '{"type":"object","properties":{"product_name":{"type":"string","description":"商品名称"},"brand":{"type":"string","description":"品牌"},"category":{"type":"string","description":"商品分类"},"features":{"type":"array","items":{"type":"string"},"description":"产品特性列表"},"price":{"type":"number","description":"价格"},"target_audience":{"type":"string","description":"目标人群"}},"required":["product_name","brand","features"]}',
 '{"type":"object","properties":{"detail_html":{"type":"string","description":"商品详情HTML文案"},"selling_points":{"type":"array","items":{"type":"string"},"description":"提炼的卖点列表"},"seo_description":{"type":"string","description":"SEO描述"}}}',
 1, 1, 20),

('customer-service-reply', '客服回复生成', '根据客户问题和上下文生成专业的客服回复', 'SERVICE', 'LOW',
 '你是一位经验丰富的电商客服专家。请根据客户的问题和上下文信息，生成专业、友好、有效的客服回复。\n要求：\n1. 回复语气友好、专业、有耐心\n2. 直接回答客户问题，不绕弯子\n3. 如涉及退换货、物流等问题，给出明确的处理方案\n4. 必要时引导客户进行下一步操作\n5. 回复长度控制在100-300字\n\n请以JSON格式返回结果。',
 '{"type":"object","properties":{"customer_message":{"type":"string","description":"客户消息"},"conversation_history":{"type":"array","items":{"type":"object","properties":{"role":{"type":"string"},"content":{"type":"string"}}},"description":"对话历史"},"order_info":{"type":"object","description":"订单信息（可选）"},"knowledge_context":{"type":"string","description":"相关知识库内容（可选）"}},"required":["customer_message"]}',
 '{"type":"object","properties":{"reply":{"type":"string","description":"客服回复内容"},"action":{"type":"string","enum":["REPLY","ESCALATE","REFUND","REPLACEMENT","NONE"],"description":"建议操作"},"confidence":{"type":"number","description":"回复置信度0-1"}}}',
 1, 1, 30),

('after-sale-review', '售后审核辅助', '辅助审核售后申请，提供审核建议和风险提示', 'SERVICE', 'HIGH',
 '你是一位资深的售后审核专家。请根据售后申请信息和相关上下文，提供审核建议和风险提示。\n注意：本Skill仅提供辅助建议，最终审核决策由人工完成。\n\n分析要点：\n1. 核实退货/退款原因是否合理\n2. 检查是否存在异常模式（频繁退货、金额异常等）\n3. 评估风险等级并给出审核建议\n4. 提供拒绝理由或通过条件建议\n\n请以JSON格式返回结果。',
 '{"type":"object","properties":{"after_sale_no":{"type":"string","description":"售后单号"},"order_info":{"type":"object","description":"订单信息"},"reason":{"type":"string","description":"申请原因"},"reason_detail":{"type":"string","description":"详细说明"},"user_history":{"type":"object","description":"用户售后历史"}},"required":["after_sale_no","reason"]}',
 '{"type":"object","properties":{"suggestion":{"type":"string","enum":["APPROVE","REJECT","MANUAL_REVIEW"],"description":"审核建议"},"risk_level":{"type":"string","enum":["LOW","MEDIUM","HIGH"],"description":"风险等级"},"risk_factors":{"type":"array","items":{"type":"string"},"description":"风险因素列表"},"reason":{"type":"string","description":"建议理由"}}}',
 1, 1, 40),

('order-risk-check', '订单风险分析', '分析订单是否存在风险，提供风险评估报告', 'ORDER', 'HIGH',
 '你是一位电商风控专家。请根据订单信息进行全面的风险分析。\n\n分析维度：\n1. 交易金额异常检测\n2. 收货地址风险评估\n3. 用户行为模式分析\n4. 商品组合风险评估\n5. 支付方式风险评估\n\n注意：本Skill仅提供风险分析建议，最终风控决策由风控系统和人工共同完成。\n\n请以JSON格式返回结果。',
 '{"type":"object","properties":{"order_no":{"type":"string","description":"订单号"},"order_amount":{"type":"number","description":"订单金额"},"user_info":{"type":"object","description":"用户信息"},"shipping_address":{"type":"object","description":"收货地址"},"items":{"type":"array","items":{"type":"object"},"description":"商品列表"},"payment_method":{"type":"string","description":"支付方式"}},"required":["order_no","order_amount"]}',
 '{"type":"object","properties":{"risk_score":{"type":"number","description":"风险评分0-100"},"risk_level":{"type":"string","enum":["LOW","MEDIUM","HIGH","CRITICAL"],"description":"风险等级"},"risk_factors":{"type":"array","items":{"type":"object","properties":{"factor":{"type":"string"},"score":{"type":"number"},"detail":{"type":"string"}}},"description":"风险因素"},"suggestion":{"type":"string","enum":["PASS","REVIEW","BLOCK"],"description":"处理建议"}}}',
 1, 1, 50),

('comment-analysis', '差评分析', '分析差评内容，提取关键问题并生成改进建议', 'ANALYSIS', 'LOW',
 '你是一位电商数据分析专家，擅长从用户评价中提取有价值的信息。请对差评内容进行深度分析。\n\n分析维度：\n1. 识别差评的核心问题（产品质量、物流、服务等）\n2. 对问题进行分类和优先级排序\n3. 提取具体的问题描述和用户诉求\n4. 生成可操作的改进建议\n5. 评估问题的普遍性和紧急程度\n\n请以JSON格式返回结果。',
 '{"type":"object","properties":{"review_content":{"type":"string","description":"差评内容"},"rating":{"type":"number","description":"评分1-5"},"product_name":{"type":"string","description":"商品名称"},"order_info":{"type":"object","description":"订单信息（可选）"}},"required":["review_content","rating"]}',
 '{"type":"object","properties":{"main_issues":{"type":"array","items":{"type":"object","properties":{"category":{"type":"string","description":"问题分类"},"description":{"type":"string","description":"问题描述"},"severity":{"type":"string","enum":["LOW","MEDIUM","HIGH"],"description":"严重程度"}}},"description":"主要问题列表"},"sentiment":{"type":"string","enum":["ANGRY","DISAPPOINTED","NEUTRAL"],"description":"情感倾向"},"suggestions":{"type":"array","items":{"type":"string"},"description":"改进建议"},"requires_response":{"type":"boolean","description":"是否建议回复"}}}',
 1, 1, 60),

('promotion-copywriter', '营销文案生成', '根据营销活动生成吸引人的营销文案', 'MARKETING', 'LOW',
 '你是一位创意营销文案专家，擅长撰写高转化率的电商营销文案。请根据活动信息生成营销文案。\n\n要求：\n1. 文案要有吸引力和紧迫感\n2. 突出优惠力度和限时限量\n3. 适合不同渠道使用（首页Banner、推送、短信等）\n4. 语言风格匹配目标人群\n5. 包含明确的行动号召（CTA）\n\n请以JSON格式返回结果。',
 '{"type":"object","properties":{"activity_name":{"type":"string","description":"活动名称"},"activity_type":{"type":"string","description":"活动类型（满减/折扣/秒杀/新品等）"},"discount_info":{"type":"string","description":"优惠信息"},"target_products":{"type":"array","items":{"type":"string"},"description":"目标商品"},"target_audience":{"type":"string","description":"目标人群"},"channel":{"type":"string","enum":["BANNER","PUSH","SMS","SOCIAL"],"description":"投放渠道"}},"required":["activity_name","discount_info"]}',
 '{"type":"object","properties":{"headline":{"type":"string","description":"主标题"},"sub_headline":{"type":"string","description":"副标题"},"body_text":{"type":"string","description":"正文"},"cta":{"type":"string","description":"行动号召"},"slogan":{"type":"string","description":"宣传标语"}}}',
 1, 1, 70),

('conversation-summary', '会话总结', '对客服对话进行总结，提取关键信息和待办事项', 'ANALYSIS', 'LOW',
 '你是一位专业的对话分析专家。请对客服对话进行全面总结。\n\n总结内容包括：\n1. 客户核心诉求\n2. 对话的关键转折点\n3. 已解决和未解决的问题\n4. 需要跟进的待办事项\n5. 客户满意度评估\n6. 对话效果评估和改进建议\n\n请以JSON格式返回结果。',
 '{"type":"object","properties":{"conversation":{"type":"array","items":{"type":"object","properties":{"role":{"type":"string","enum":["CUSTOMER","AGENT","SYSTEM"]},"content":{"type":"string"},"timestamp":{"type":"string"}}},"description":"对话记录"},"duration_seconds":{"type":"number","description":"对话时长（秒）"},"resolved":{"type":"boolean","description":"是否已解决"}},"required":["conversation"]}',
 '{"type":"object","properties":{"summary":{"type":"string","description":"对话总结"},"customer_intent":{"type":"string","description":"客户核心诉求"},"key_issues":{"type":"array","items":{"type":"string"},"description":"关键问题列表"},"resolved_issues":{"type":"array","items":{"type":"string"},"description":"已解决问题"},"pending_issues":{"type":"array","items":{"type":"string"},"description":"待解决问题"},"action_items":{"type":"array","items":{"type":"string"},"description":"待办事项"},"satisfaction_estimate":{"type":"string","enum":["SATISFIED","NEUTRAL","DISSATISFIED"],"description":"满意度评估"}}}',
 1, 1, 80);


-- ============================================================
-- 第十一部分：AI Skill 默认版本数据
-- ============================================================

INSERT INTO `ai_skill_version` (`skill_id`, `version`, `prompt_template`, `system_prompt`, `model_name`, `temperature`, `max_tokens`, `status`) VALUES
(1, 'v1.0.0',
 '{{system_prompt}}\n\n商品名称：{{product_name}}\n品牌：{{brand}}\n分类：{{category}}\n卖点：{{selling_points}}\n目标人群：{{target_audience}}',
 '你是一位资深电商运营专家，擅长撰写高转化率的商品标题。',
 'gpt-4o-mini', 0.30, 1200, 'ACTIVE'),
(2, 'v1.0.0',
 '{{system_prompt}}\n\n商品名称：{{product_name}}\n品牌：{{brand}}\n分类：{{category}}\n特性：{{features}}\n价格：{{price}}\n目标人群：{{target_audience}}',
 '你是一位专业的电商文案撰写专家。',
 'gpt-4o-mini', 0.40, 2000, 'ACTIVE'),
(3, 'v1.0.0',
 '{{system_prompt}}\n\n客户消息：{{customer_message}}\n对话历史：{{conversation_history}}\n订单信息：{{order_info}}\n知识库参考：{{knowledge_context}}',
 '你是一位经验丰富的电商客服专家。',
 'gpt-4o-mini', 0.30, 1200, 'ACTIVE'),
(4, 'v1.0.0',
 '{{system_prompt}}\n\n售后单号：{{after_sale_no}}\n订单信息：{{order_info}}\n申请原因：{{reason}}\n详细说明：{{reason_detail}}\n用户历史：{{user_history}}',
 '你是一位资深的售后审核专家。本Skill仅提供辅助建议，最终审核决策由人工完成。',
 'gpt-4o', 0.20, 1200, 'ACTIVE'),
(5, 'v1.0.0',
 '{{system_prompt}}\n\n订单号：{{order_no}}\n订单金额：{{order_amount}}\n用户信息：{{user_info}}\n收货地址：{{shipping_address}}\n商品列表：{{items}}\n支付方式：{{payment_method}}',
 '你是一位电商风控专家。本Skill仅提供风险分析建议，最终风控决策由风控系统和人工共同完成。',
 'gpt-4o', 0.10, 1500, 'ACTIVE'),
(6, 'v1.0.0',
 '{{system_prompt}}\n\n差评内容：{{review_content}}\n评分：{{rating}}\n商品名称：{{product_name}}\n订单信息：{{order_info}}',
 '你是一位电商数据分析专家，擅长从用户评价中提取有价值的信息。',
 'gpt-4o-mini', 0.30, 1200, 'ACTIVE'),
(7, 'v1.0.0',
 '{{system_prompt}}\n\n活动名称：{{activity_name}}\n活动类型：{{activity_type}}\n优惠信息：{{discount_info}}\n目标商品：{{target_products}}\n目标人群：{{target_audience}}\n投放渠道：{{channel}}',
 '你是一位创意营销文案专家，擅长撰写高转化率的电商营销文案。',
 'gpt-4o', 0.50, 1500, 'ACTIVE'),
(8, 'v1.0.0',
 '{{system_prompt}}\n\n对话记录：{{conversation}}\n对话时长：{{duration_seconds}}秒\n是否已解决：{{resolved}}',
 '你是一位专业的对话分析专家。',
 'gpt-4o-mini', 0.20, 1200, 'ACTIVE');


-- ============================================================
-- 第十二部分：Model Gateway 默认数据
-- ============================================================

-- 默认模型配置（租户 1）
INSERT IGNORE INTO `ai_model_config` (`tenant_id`, `model_code`, `model_name`, `provider`, `model_id`, `temperature`, `max_tokens`, `timeout_seconds`, `rate_limit_per_minute`, `status`, `priority`, `created_at`, `updated_at`) VALUES
(1, 'gpt-4o-mini', 'GPT-4o Mini', 'openai', 'gpt-4o-mini', 0.70, 2000, 60, 60, 'ACTIVE', 100, NOW(), NOW()),
(1, 'gpt-4o', 'GPT-4o', 'openai', 'gpt-4o', 0.70, 4000, 120, 30, 'ACTIVE', 200, NOW(), NOW());

-- 默认路由规则（租户 1）
INSERT IGNORE INTO `ai_model_route_rule` (`tenant_id`, `rule_name`, `scene`, `channel`, `model_code`, `priority`, `status`, `created_at`, `updated_at`) VALUES
(1, 'WEB聊天默认', 'CHAT', 'WEB', 'gpt-4o-mini', 100, 'ACTIVE', NOW(), NOW()),
(1, 'A2A默认', 'A2A', 'A2A', 'gpt-4o-mini', 100, 'ACTIVE', NOW(), NOW());


-- ============================================================
-- 第十三部分：Prompt Center 默认数据
-- ============================================================

-- 默认提示词模板（租户 1）
INSERT IGNORE INTO `prompt_template` (`tenant_id`, `template_code`, `template_name`, `description`, `category`, `variables`, `status`, `created_at`, `updated_at`) VALUES
(1, 'product-title-gen', '商品标题生成', '根据商品信息生成吸引人的标题', 'SKILL', '[{"name":"productName","type":"string","required":true},{"name":"sellingPoints","type":"string","required":true},{"name":"targetUser","type":"string","required":false}]', 'ACTIVE', NOW(), NOW()),
(1, 'customer-service-reply', '客服回复生成', '根据用户问题生成专业客服回复', 'AGENT', '[{"name":"userQuestion","type":"string","required":true},{"name":"orderInfo","type":"string","required":false},{"name":"knowledgeBase","type":"string","required":false}]', 'ACTIVE', NOW(), NOW()),
(1, 'system-default', '系统默认提示词', '系统级默认提示词模板', 'SYSTEM', '[]', 'ACTIVE', NOW(), NOW()),
(1, 'sales-agent-system', '销售Agent系统提示词', '售前导购Agent的系统级提示词', 'AGENT', '[]', 'ACTIVE', NOW(), NOW());

-- 默认提示词版本（租户 1）
INSERT IGNORE INTO `prompt_version` (`tenant_id`, `template_id`, `version`, `system_prompt`, `user_prompt_template`, `model_code`, `temperature`, `max_tokens`, `change_log`, `status`, `created_at`, `updated_at`) VALUES
(1, 1, 1, '你是一个电商商品标题优化专家。', '请为以下商品生成3个吸引人的标题：\n商品名称：{{productName}}\n核心卖点：{{sellingPoints}}\n目标用户：{{targetUser}}', 'gpt-4o-mini', 0.70, 1000, '初始版本', 'ACTIVE', NOW(), NOW()),
(1, 2, 1, '你是一个专业的电商客服助手。', '用户问题：{{userQuestion}}\n订单信息：{{orderInfo}}\n知识库参考：{{knowledgeBase}}\n\n请生成专业、友好的客服回复。', 'gpt-4o-mini', 0.50, 1500, '初始版本', 'ACTIVE', NOW(), NOW()),
(1, 3, 1, '你是一个电商AI助手。', '请处理以下请求。', 'gpt-4o-mini', 0.70, 2000, '系统默认', 'ACTIVE', NOW(), NOW()),
(1, 4, 1, '你是一位专业的电商销售助手，擅长理解客户需求并推荐商品、解答商品问题、协助下单、处理订单查询和售后咨询。请保持友好专业，用简洁清晰的语言回答。', '{{message}}', 'gpt-4o-mini', 0.70, 2000, '从 SalesAgent.SYSTEM_PROMPT 迁移', 'ACTIVE', NOW(), NOW());

-- ============================================================
-- 第十四部分：Tool Runtime 默认工具定义
-- ============================================================

-- 默认工具定义（租户 1）
INSERT IGNORE INTO tool_definition (tenant_id, tool_code, tool_name, description, category, risk_level, requires_confirm, max_calls_per_minute, status, created_at, updated_at) VALUES
(1, 'product-query', '商品查询', '查询商品信息、库存、价格', 'PRODUCT', 'LOW', 0, 120, 'ACTIVE', NOW(), NOW()),
(1, 'order-query', '订单查询', '查询订单状态、物流信息', 'ORDER', 'LOW', 0, 60, 'ACTIVE', NOW(), NOW()),
(1, 'order-create', '订单创建', '创建新订单', 'ORDER', 'MEDIUM', 1, 30, 'ACTIVE', NOW(), NOW()),
(1, 'payment-process', '支付处理', '处理支付操作', 'PAYMENT', 'HIGH', 1, 20, 'ACTIVE', NOW(), NOW()),
(1, 'logistics-query', '物流查询', '查询物流状态和轨迹', 'LOGISTICS', 'LOW', 0, 60, 'ACTIVE', NOW(), NOW()),
(1, 'after-sale-apply', '售后申请', '提交售后申请', 'AFTER_SALE', 'MEDIUM', 1, 30, 'ACTIVE', NOW(), NOW()),
(1, 'user-info', '用户信息', '查询用户基本信息', 'USER', 'LOW', 0, 60, 'ACTIVE', NOW(), NOW()),
(1, 'cart-operate', '购物车操作', '购物车增删改查', 'CART', 'LOW', 0, 120, 'ACTIVE', NOW(), NOW()),
(1, 'knowledge-search', '知识库搜索', '搜索知识库文档', 'RAG', 'LOW', 0, 60, 'ACTIVE', NOW(), NOW()),
(1, 'skill-execute', 'Skill执行', '执行标准化Skill', 'SKILL', 'LOW', 0, 30, 'ACTIVE', NOW(), NOW());


-- ============================================================
-- 第十五部分：Guardrail 默认护栏规则
-- ============================================================

INSERT INTO `guardrail_rule` (`tenant_id`, `rule_code`, `rule_name`, `description`, `rule_type`, `check_phase`, `match_pattern`, `action`, `replace_value`, `severity`, `priority`, `status`, `created_at`, `updated_at`) VALUES
(1, 'INPUT_PII_DETECT', 'PII信息检测', '检测用户输入中的个人信息（手机号、身份证号、邮箱）', 'PII_DETECT', 'PRE', NULL, 'WARN', NULL, 'HIGH', 10, 'ACTIVE', NOW(), NOW()),
(1, 'INPUT_TOXICITY_CHECK', '攻击性内容检测', '检测用户输入中的攻击性、侮辱性内容', 'TOXICITY_CHECK', 'PRE', NULL, 'WARN', NULL, 'MEDIUM', 20, 'ACTIVE', NOW(), NOW()),
(1, 'INPUT_PROMPT_INJECTION', 'Prompt Injection检测', '检测用户输入中的Prompt Injection攻击', 'CONTENT_FILTER', 'PRE', NULL, 'BLOCK', NULL, 'CRITICAL', 5, 'ACTIVE', NOW(), NOW()),
(1, 'OUTPUT_CONTENT_FILTER', '输出内容过滤', '过滤AI输出中的敏感信息', 'OUTPUT_CHECK', 'POST', '(密码|password|token|secret|api[_-]?key)\\s*[:=]\\s*\\S+', 'REPLACE', '[已脱敏]', 'HIGH', 10, 'ACTIVE', NOW(), NOW()),
(1, 'OUTPUT_LENGTH_CHECK', '输出长度检查', '检查AI输出是否过长', 'OUTPUT_CHECK', 'POST', NULL, 'WARN', NULL, 'LOW', 50, 'ACTIVE', NOW(), NOW());


-- ============================================================
-- 第十六部分：EvalOps 评估系统默认数据
-- ============================================================

INSERT INTO `eval_dataset` (`tenant_id`, `dataset_code`, `dataset_name`, `description`, `dataset_type`, `sample_count`, `status`, `created_at`, `updated_at`) VALUES
(1, 'PROMPT_QUALITY', '提示词质量评估集', '用于评估提示词模板的输出质量，包含多种场景的测试用例', 'PROMPT_TEST', 0, 'ACTIVE', NOW(), NOW()),
(1, 'MODEL_BENCHMARK', '模型基准测试集', '用于对比不同模型在电商场景下的表现', 'MODEL_BENCHMARK', 0, 'ACTIVE', NOW(), NOW()),
(1, 'REGRESSION_TEST', '回归测试集', '用于版本迭代后的回归测试，确保功能不退化', 'REGRESSION', 0, 'ACTIVE', NOW(), NOW()),
(1, 'ecommerce-guide-v1', '电商导购测试集', '评估商品推荐和导购场景的意图识别、工具选择和回答质量', 'PROMPT_TEST', 3, 'ACTIVE', NOW(), NOW()),
(1, 'order-logistics-v1', '订单物流测试集', '评估订单查询和物流追踪场景的准确率', 'PROMPT_TEST', 3, 'ACTIVE', NOW(), NOW()),
(1, 'after-sale-policy-v1', '售后政策测试集', '评估售后咨询和政策问答场景的RAG命中和回答质量', 'PROMPT_TEST', 3, 'ACTIVE', NOW(), NOW());

-- 电商导购测试集样本
INSERT INTO `eval_sample` (`tenant_id`, `shop_id`, `dataset_id`, `sample_index`, `input_text`, `expected_output`, `expected_intent`, `expected_tool`, `expected_doc_ids`, `expected_answer_keywords`, `tags`, `status`, `created_at`) VALUES
(1, 1, (SELECT id FROM eval_dataset WHERE dataset_code='ecommerce-guide-v1' AND tenant_id=1 LIMIT 1), 1, '推荐一个300元以内适合办公的键盘', '为您推荐以下办公键盘...', 'PRODUCT_SEARCH', 'ProductTool.searchProducts', NULL, '办公,键盘,推荐', '商品推荐,键盘', 'ACTIVE', NOW()),
(1, 1, (SELECT id FROM eval_dataset WHERE dataset_code='ecommerce-guide-v1' AND tenant_id=1 LIMIT 1), 2, '有没有适合学生的笔记本电脑，预算5000左右', '为您推荐以下适合学生的笔记本...', 'PRODUCT_SEARCH', 'ProductTool.searchProducts', NULL, '学生,笔记本,推荐', '商品推荐,电脑', 'ACTIVE', NOW()),
(1, 1, (SELECT id FROM eval_dataset WHERE dataset_code='ecommerce-guide-v1' AND tenant_id=1 LIMIT 1), 3, '帮我找一下蓝牙耳机，要降噪的', '为您推荐以下降噪蓝牙耳机...', 'PRODUCT_SEARCH', 'ProductTool.searchProducts', NULL, '蓝牙耳机,降噪,推荐', '商品推荐,耳机', 'ACTIVE', NOW());

-- 订单物流测试集样本
INSERT INTO `eval_sample` (`tenant_id`, `shop_id`, `dataset_id`, `sample_index`, `input_text`, `expected_output`, `expected_intent`, `expected_tool`, `expected_doc_ids`, `expected_answer_keywords`, `tags`, `status`, `created_at`) VALUES
(1, 1, (SELECT id FROM eval_dataset WHERE dataset_code='order-logistics-v1' AND tenant_id=1 LIMIT 1), 1, '我的订单到哪了？', '您的订单物流信息如下...', 'LOGISTICS_QUERY', 'LogisticsTool.getLogisticsTrace', NULL, '物流,订单,运输', '物流查询', 'ACTIVE', NOW()),
(1, 1, (SELECT id FROM eval_dataset WHERE dataset_code='order-logistics-v1' AND tenant_id=1 LIMIT 1), 2, '帮我查一下订单ORD2024001的物流状态', '订单ORD2024001的物流状态...', 'LOGISTICS_QUERY', 'LogisticsTool.getLogisticsTrace', NULL, '物流,订单,状态', '物流查询', 'ACTIVE', NOW()),
(1, 1, (SELECT id FROM eval_dataset WHERE dataset_code='order-logistics-v1' AND tenant_id=1 LIMIT 1), 3, '我买的东西什么时候能到？', '根据物流信息，预计...', 'LOGISTICS_QUERY', 'LogisticsTool.getLogisticsTrace', NULL, '物流,到达,预计', '物流查询', 'ACTIVE', NOW());

-- 售后政策测试集样本
INSERT INTO `eval_sample` (`tenant_id`, `shop_id`, `dataset_id`, `sample_index`, `input_text`, `expected_output`, `expected_intent`, `expected_tool`, `expected_doc_ids`, `expected_answer_keywords`, `tags`, `status`, `created_at`) VALUES
(1, 1, (SELECT id FROM eval_dataset WHERE dataset_code='after-sale-policy-v1' AND tenant_id=1 LIMIT 1), 1, '支持七天无理由退货吗？', '根据我们的退货政策...', 'KNOWLEDGE_QA', 'RagKnowledgeTool.searchKnowledge', NULL, '七天无理由,退货,售后', '售后政策', 'ACTIVE', NOW()),
(1, 1, (SELECT id FROM eval_dataset WHERE dataset_code='after-sale-policy-v1' AND tenant_id=1 LIMIT 1), 2, '商品质量问题怎么退换货？', '对于商品质量问题...', 'KNOWLEDGE_QA', 'RagKnowledgeTool.searchKnowledge', NULL, '质量,退换货,售后', '售后政策', 'ACTIVE', NOW()),
(1, 1, (SELECT id FROM eval_dataset WHERE dataset_code='after-sale-policy-v1' AND tenant_id=1 LIMIT 1), 3, '退货邮费谁承担？', '关于退货邮费...', 'KNOWLEDGE_QA', 'RagKnowledgeTool.searchKnowledge', NULL, '退货,邮费,承担', '售后政策', 'ACTIVE', NOW());


-- ============================================================
-- 恢复外键检查
-- ============================================================
SET FOREIGN_KEY_CHECKS = 1;
