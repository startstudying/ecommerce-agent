-- Phase 27: Sales Leads & Trial Application
-- Table: lead_form

CREATE TABLE IF NOT EXISTS lead_form (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(200) NOT NULL COMMENT '公司名称',
    contact_name VARCHAR(100) NOT NULL COMMENT '联系人',
    contact_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '邮箱',
    industry VARCHAR(50) COMMENT '行业',
    monthly_orders VARCHAR(50) COMMENT '月订单量',
    current_solution VARCHAR(200) COMMENT '当前方案',
    source VARCHAR(50) COMMENT '来源(website/referral/ad)',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0-待处理 1-已联系 2-已转试用 3-已关闭',
    assigned_to BIGINT COMMENT '分配给',
    notes TEXT COMMENT '备注',
    tenant_id BIGINT COMMENT '转试用后关联的租户ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售线索';
