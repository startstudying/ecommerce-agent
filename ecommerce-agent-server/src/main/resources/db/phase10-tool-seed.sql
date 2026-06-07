-- Phase 10: 工具运行时治理 - 更新工具风险等级种子数据
-- 确保所有工具定义具有正确的风险等级分类

-- LOW 风险：只读查询类工具，无副作用
UPDATE `tool_definition` SET `risk_level` = 'LOW', `requires_confirm` = 0
WHERE `tool_code` IN ('product-query', 'knowledge-search', 'user-info');

-- MEDIUM 风险：有轻微副作用的操作类工具
UPDATE `tool_definition` SET `risk_level` = 'MEDIUM', `requires_confirm` = 0
WHERE `tool_code` IN ('order-query', 'logistics-query', 'cart-operate');

-- HIGH 风险：涉及资金或状态变更的工具，需要用户确认
UPDATE `tool_definition` SET `risk_level` = 'HIGH', `requires_confirm` = 1
WHERE `tool_code` IN ('order-create', 'after-sale-apply', 'payment-process');
