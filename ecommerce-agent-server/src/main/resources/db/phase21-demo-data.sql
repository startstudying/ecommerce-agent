-- ============================================================
-- Phase 21: Demo Productization Seed Data
-- Demo merchant: tenant_id=1, shop_id=1
-- ============================================================

SET NAMES utf8mb4;

-- ============================================================
-- 1. Demo Merchant (Tenant + Shop)
-- ============================================================
INSERT IGNORE INTO `tenant` (`id`, `tenant_code`, `tenant_name`, `tenant_type`, `contact_name`, `contact_phone`, `contact_email`, `status`, `is_platform`, `created_at`, `updated_at`) VALUES
(1, 'DEMO_SHOP', '演示数码旗舰店', 1, '张经理', '13800138000', 'demo@zhigouyun.com', 1, 0, NOW(), NOW());

INSERT IGNORE INTO `shop` (`id`, `tenant_id`, `shop_code`, `shop_name`, `shop_type`, `description`, `contact_phone`, `status`, `is_main`, `created_at`, `updated_at`) VALUES
(1, 1, 'DEMO_SHOP_001', '演示数码旗舰店', 1, '专注数码产品，提供优质智能购物体验', '13800138000', 1, 1, NOW(), NOW());

INSERT IGNORE INTO `shop_config` (`shop_id`, `tenant_id`, `agent_welcome_message`, `agent_style`, `return_policy`, `shipping_policy`, `default_shipping_time`, `default_return_days`, `created_at`, `updated_at`) VALUES
(1, 1, '欢迎来到演示数码旗舰店！我是您的智能购物助手，有什么可以帮您的吗？', 'FRIENDLY', '7天无理由退货，商品需保持原包装完好', '全国包邮，48小时内发货', '48小时内发货', 7, NOW(), NOW());

-- ============================================================
-- 2. Demo Product Category
-- ============================================================
INSERT IGNORE INTO `product_category` (`id`, `tenant_id`, `shop_id`, `parent_id`, `category_code`, `category_name`, `category_level`, `sort_order`, `status`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 0, 'DIGITAL', '数码产品', 1, 1, 1, NOW(), NOW()),
(2, 1, 1, 0, 'ACCESSORIES', '数码配件', 1, 2, 1, NOW(), NOW());

-- ============================================================
-- 3. Demo Products (10 items)
-- ============================================================
INSERT IGNORE INTO `product` (`id`, `tenant_id`, `shop_id`, `product_code`, `product_name`, `subtitle`, `category_id`, `brand`, `price`, `origin_price`, `stock`, `sales_count`, `status`, `is_hot`, `is_new`, `is_recommend`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 'P_DEMO_001', '智购Pro旗舰手机', '骁龙8Gen3处理器，120Hz AMOLED屏，5000mAh大电池', 1, '智购', 4999.00, 5499.00, 500, 1200, 1, 1, 1, 1, NOW(), NOW()),
(2, 1, 1, 'P_DEMO_002', '智购Air轻薄手机', '轻薄机身，6.5英寸大屏，4800万像素', 1, '智购', 2999.00, 3299.00, 800, 800, 1, 1, 0, 1, NOW(), NOW()),
(3, 1, 1, 'P_DEMO_003', '智购Pad平板电脑', '11英寸2K屏，8000mAh，支持手写笔', 1, '智购', 2499.00, 2799.00, 300, 500, 1, 0, 1, 1, NOW(), NOW()),
(4, 1, 1, 'P_DEMO_004', '智购Watch智能手表', '血氧监测，心率检测，NFC支付', 1, '智购', 1299.00, 1499.00, 600, 650, 1, 1, 0, 0, NOW(), NOW()),
(5, 1, 1, 'P_DEMO_005', '智购Buds无线耳机', '主动降噪，蓝牙5.3，30小时续航', 2, '智购', 399.00, 499.00, 1000, 2000, 1, 1, 1, 1, NOW(), NOW()),
(6, 1, 1, 'P_DEMO_006', '智购65W氮化镓充电器', 'Type-C快充，兼容多设备，折叠插脚', 2, '智购', 129.00, 169.00, 2000, 3500, 1, 0, 0, 1, NOW(), NOW()),
(7, 1, 1, 'P_DEMO_007', '智购数据线套装', 'Type-C三合一，2米加长，编织材质', 2, '智购', 49.00, 69.00, 5000, 8000, 1, 0, 0, 0, NOW(), NOW()),
(8, 1, 1, 'P_DEMO_008', '智购手机壳防摔款', '透明防摔，四角气囊，精准开孔', 2, '智购', 39.00, 59.00, 3000, 5000, 1, 0, 0, 0, NOW(), NOW()),
(9, 1, 1, 'P_DEMO_009', '智购笔记本电脑', '14英寸轻薄本，16GB内存，512GB固态', 1, '智购', 5999.00, 6499.00, 200, 300, 1, 0, 1, 1, NOW(), NOW()),
(10, 1, 1, 'P_DEMO_010', '智购蓝牙音箱', 'IPX7防水，20W大音量，12小时续航', 2, '智购', 299.00, 399.00, 400, 700, 1, 0, 1, 0, NOW(), NOW());

-- ============================================================
-- 4. Demo Knowledge / FAQ (20 entries)
-- ============================================================
INSERT IGNORE INTO `knowledge_category` (`id`, `tenant_id`, `shop_id`, `category_name`, `sort_order`, `status`, `created_at`, `updated_at`) VALUES
(1, 1, 1, '售前咨询', 1, 1, NOW(), NOW()),
(2, 1, 1, '售后服务', 2, 1, NOW(), NOW()),
(3, 1, 1, '物流配送', 3, 1, NOW(), NOW());

INSERT IGNORE INTO `knowledge_item` (`id`, `tenant_id`, `shop_id`, `category_id`, `item_type`, `title`, `question`, `answer`, `hit_count`, `priority`, `status`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 1, 1, '手机保修政策', '手机保修多久？', '本店手机享受全国联保，主机保修1年，电池保修6个月。自购买之日起计算，需提供购买凭证。', 150, 10, 1, NOW(), NOW()),
(2, 1, 1, 1, 1, '分期付款', '支持分期付款吗？', '支持花呗、信用卡分期付款。3期免息，6期/12期手续费低至0.5%。', 120, 8, 1, NOW(), NOW()),
(3, 1, 1, 1, 1, '颜色和库存', '有哪些颜色可以选择？', '智购Pro旗舰手机有星耀黑、冰川蓝、晨曦金三种颜色可选。各颜色库存充足，下单即可发货。', 80, 5, 1, NOW(), NOW()),
(4, 1, 1, 1, 1, '优惠活动', '现在有什么优惠活动？', '当前活动：新用户首单立减100元，满2000减200，耳机+充电器套装优惠80元。', 200, 10, 1, NOW(), NOW()),
(5, 1, 1, 1, 1, '产品对比', 'Pro和Air有什么区别？', 'Pro搭载骁龙8Gen3处理器，120Hz屏，适合游戏和重度使用；Air更轻薄，性价比高，适合日常使用。', 180, 9, 1, NOW(), NOW()),
(6, 1, 1, 1, 1, '发票开具', '可以开发票吗？', '可以开具增值税普通发票，下单时备注发票信息即可。电子发票将在发货后3个工作日内发送至您的邮箱。', 60, 3, 1, NOW(), NOW()),
(7, 1, 1, 1, 1, '学生优惠', '有学生优惠吗？', '凭学生证可享受教育优惠，手机直降200元，平板直降150元。请在下单时上传学生证照片。', 90, 6, 1, NOW(), NOW()),
(8, 1, 1, 1, 1, '以旧换新', '支持以旧换新吗？', '支持以旧换新，旧机最高可抵2000元。请在商品页面点击"以旧换新"评估旧机价值。', 70, 5, 1, NOW(), NOW()),
(9, 1, 1, 2, 1, '退货流程', '怎么退货？', '在"我的订单"中找到对应订单，点击"申请售后"，选择退货原因并提交。审核通过后寄回商品，收到后3个工作日内退款。', 300, 10, 1, NOW(), NOW()),
(10, 1, 1, 2, 1, '退款时效', '退款多久到账？', '审核通过后，支付宝/微信退款1-3个工作日到账，银行卡退款3-7个工作日到账。', 250, 9, 1, NOW(), NOW()),
(11, 1, 1, 2, 1, '换货政策', '可以换货吗？', '收到商品7天内，如商品质量问题可申请换货。换货运费由我们承担，请在售后页面提交换货申请。', 100, 7, 1, NOW(), NOW()),
(12, 1, 1, 2, 1, '维修服务', '手机坏了怎么维修？', '保修期内免费维修，请联系客服获取维修地址。保修期外维修视具体故障收费，可先在线估价。', 80, 6, 1, NOW(), NOW()),
(13, 1, 1, 2, 1, '售后时间', '售后客服工作时间？', '在线客服工作时间：周一至周日 9:00-21:00。紧急问题可拨打24小时热线：400-123-4567。', 50, 4, 1, NOW(), NOW()),
(14, 1, 1, 3, 1, '发货时间', '多久发货？', '付款后48小时内发货。大促期间可能延迟1-2天，敬请谅解。发货后可在订单详情中查看物流信息。', 280, 10, 1, NOW(), NOW()),
(15, 1, 1, 3, 1, '配送范围', '哪些地区可以配送？', '全国大部分地区包邮（港澳台及偏远地区除外）。偏远地区可能需要补运费，下单时系统会自动提示。', 90, 6, 1, NOW(), NOW()),
(16, 1, 1, 3, 1, '物流查询', '怎么查物流？', '在"我的订单"中点击对应订单即可查看物流轨迹。也可复制运单号到快递公司官网查询。', 120, 7, 1, NOW(), NOW()),
(17, 1, 1, 3, 1, '修改地址', '可以修改收货地址吗？', '未发货的订单可以在订单详情中修改收货地址。已发货的订单请联系客服协助修改，可能产生额外费用。', 60, 5, 1, NOW(), NOW()),
(18, 1, 1, 1, 1, '支付方式', '支持哪些支付方式？', '支持支付宝、微信支付、银行卡支付、花呗分期、信用卡分期等多种支付方式。', 110, 7, 1, NOW(), NOW()),
(19, 1, 1, 2, 1, '质量问题', '收到商品有质量问题怎么办？', '收到商品后请先验货，如有质量问题请在48小时内联系客服并提供照片/视频证据。确认后可退换货，运费由我们承担。', 130, 8, 1, NOW(), NOW()),
(20, 1, 1, 1, 1, '会员权益', '会员有什么权益？', '注册即为普通会员，消费满500升级银卡会员享95折，满2000升级金卡会员享9折，还有专属客服和优先发货权益。', 70, 4, 1, NOW(), NOW());

-- ============================================================
-- 5. Demo Users & Orders
-- ============================================================
INSERT IGNORE INTO `user` (`id`, `tenant_id`, `shop_id`, `username`, `password`, `nickname`, `phone`, `status`, `user_type`, `created_at`, `updated_at`) VALUES
(100, 1, 1, 'demo_user_001', '$2a$10$demo', '王小明', '13900139001', 1, 1, NOW(), NOW()),
(101, 1, 1, 'demo_user_002', '$2a$10$demo', '李小红', '13900139002', 1, 1, NOW(), NOW()),
(102, 1, 1, 'demo_user_003', '$2a$10$demo', '张大伟', '13900139003', 1, 1, NOW(), NOW());

INSERT IGNORE INTO `sales_order` (`id`, `tenant_id`, `shop_id`, `order_no`, `user_id`, `order_status`, `payment_status`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `total_quantity`, `total_amount`, `payable_amount`, `paid_amount`, `source`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 'ORD_DEMO_001', 100, 10, 0, '王小明', '13900139001', '北京市', '朝阳区', '三里屯', '三里屯SOHO 1号楼', 1, 4999.00, 4999.00, 0.00, 'AGENT', NOW(), NOW()),
(2, 1, 1, 'ORD_DEMO_002', 101, 20, 1, '李小红', '13900139002', '上海市', '浦东新区', '陆家嘴', '陆家嘴环路1000号', 2, 3398.00, 3398.00, 3398.00, 'AGENT', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
(3, 1, 1, 'ORD_DEMO_003', 102, 30, 1, '张大伟', '13900139003', '广州市', '天河区', '珠江新城', '珠江新城花城大道', 1, 5999.00, 5999.00, 5999.00, 'AGENT', DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
(4, 1, 1, 'ORD_DEMO_004', 100, 40, 1, '王小明', '13900139001', '北京市', '朝阳区', '三里屯', '三里屯SOHO 1号楼', 3, 827.00, 827.00, 827.00, 'AGENT', DATE_SUB(NOW(), INTERVAL 10 DAY), NOW()),
(5, 1, 1, 'ORD_DEMO_005', 101, 60, 1, '李小红', '13900139002', '上海市', '浦东新区', '陆家嘴', '陆家嘴环路1000号', 1, 4999.00, 4999.00, 4999.00, 'AGENT', DATE_SUB(NOW(), INTERVAL 3 DAY), NOW());

INSERT IGNORE INTO `sales_order_item` (`order_id`, `tenant_id`, `shop_id`, `order_no`, `user_id`, `product_id`, `sku_id`, `product_name`, `sku_name`, `quantity`, `unit_price`, `total_price`, `created_at`) VALUES
(1, 1, 1, 'ORD_DEMO_001', 100, 1, 1, '智购Pro旗舰手机', '星耀黑-256GB', 1, 4999.00, 4999.00, NOW()),
(2, 1, 1, 'ORD_DEMO_002', 101, 2, 1, '智购Air轻薄手机', '冰川蓝-128GB', 1, 2999.00, 2999.00, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, 1, 1, 'ORD_DEMO_002', 101, 5, 1, '智购Buds无线耳机', '白色', 1, 399.00, 399.00, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 1, 1, 'ORD_DEMO_003', 102, 9, 1, '智购笔记本电脑', '银色-16GB', 1, 5999.00, 5999.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(4, 1, 1, 'ORD_DEMO_004', 100, 5, 1, '智购Buds无线耳机', '白色', 1, 399.00, 399.00, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(4, 1, 1, 'ORD_DEMO_004', 100, 6, 1, '智购65W氮化镓充电器', '白色', 1, 129.00, 129.00, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(4, 1, 1, 'ORD_DEMO_004', 100, 7, 1, '智购数据线套装', '黑色', 1, 49.00, 49.00, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(5, 1, 1, 'ORD_DEMO_005', 101, 1, 1, '智购Pro旗舰手机', '星耀黑-256GB', 1, 4999.00, 4999.00, DATE_SUB(NOW(), INTERVAL 3 DAY));

-- ============================================================
-- 6. Demo Logistics (3 records)
-- ============================================================
INSERT IGNORE INTO `logistics` (`tenant_id`, `shop_id`, `order_id`, `order_no`, `company_code`, `company_name`, `tracking_no`, `receiver_name`, `receiver_phone`, `receiver_address`, `status`, `shipped_time`, `latest_trace`, `created_at`, `updated_at`) VALUES
(1, 1, 2, 'ORD_DEMO_002', 'SF', '顺丰速运', 'SF1234567890', '李小红', '13900139002', '上海市浦东新区陆家嘴环路1000号', 3, DATE_SUB(NOW(), INTERVAL 1 DAY), '已签收', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
(1, 1, 3, 'ORD_DEMO_003', 'YTO', '圆通速递', 'YT9876543210', '张大伟', '13900139003', '广州市天河区珠江新城花城大道', 2, DATE_SUB(NOW(), INTERVAL 4 DAY), '运输中，已到达广州转运中心', DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
(1, 1, 4, 'ORD_DEMO_004', 'ZTO', '中通快递', 'ZTO1122334455', '王小明', '13900139001', '北京市朝阳区三里屯SOHO 1号楼', 3, DATE_SUB(NOW(), INTERVAL 9 DAY), '已签收', DATE_SUB(NOW(), INTERVAL 10 DAY), NOW());

-- ============================================================
-- 7. Demo After-Sale (2 records)
-- ============================================================
INSERT IGNORE INTO `after_sale` (`tenant_id`, `shop_id`, `after_sale_no`, `order_id`, `order_no`, `order_item_id`, `product_id`, `sku_id`, `user_id`, `type`, `reason`, `reason_type`, `refund_amount`, `status`, `created_at`, `updated_at`) VALUES
(1, 1, 'AS_DEMO_001', 4, 'ORD_DEMO_004', 5, 5, 1, 100, 1, '耳机左耳无声音', 1, 399.00, 10, NOW(), NOW()),
(1, 1, 'AS_DEMO_002', 5, 'ORD_DEMO_005', 8, 1, 1, 101, 2, '手机屏幕有亮点', 1, 4999.00, 20, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW());

-- ============================================================
-- 8. Demo AI Traces
-- ============================================================
INSERT IGNORE INTO `ai_request_trace` (`trace_id`, `tenant_id`, `shop_id`, `user_id`, `scene`, `channel`, `user_input`, `final_output`, `success`, `total_tokens`, `latency_ms`, `risk_level`, `created_at`) VALUES
('trace_demo_001', 1, 1, 100, 'CHAT', 'WEB', '帮我推荐一款手机', '为您推荐智购Pro旗舰手机，搭载骁龙8Gen3处理器...', 1, 1500, 2300, 'LOW', DATE_SUB(NOW(), INTERVAL 1 HOUR)),
('trace_demo_002', 1, 1, 101, 'CHAT', 'WEB', '我的订单什么时候发货？', '您的订单ORD_DEMO_002已发货，顺丰运单号SF1234567890...', 1, 1200, 1800, 'LOW', DATE_SUB(NOW(), INTERVAL 30 MINUTE)),
('trace_demo_003', 1, 1, 102, 'CHAT', 'WEB', '笔记本电脑有什么优惠？', '智购笔记本电脑当前售价5999元，新用户首单立减100元...', 1, 1100, 2100, 'LOW', DATE_SUB(NOW(), INTERVAL 15 MINUTE));
