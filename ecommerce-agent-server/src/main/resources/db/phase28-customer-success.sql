-- Phase 28: Customer Success & Trial Follow-up
-- Table: customer_success_record

CREATE TABLE IF NOT EXISTS customer_success_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    industry VARCHAR(50) COMMENT '行业',
    trial_goal TEXT COMMENT '试用目标',
    follow_up_note TEXT COMMENT '跟进记录',
    next_follow_up_at DATETIME COMMENT '下次跟进时间',
    intent_level TINYINT COMMENT '付费意向 1-5',
    churn_risk TINYINT COMMENT '流失风险 1-低 2-中 3-高',
    is_active BOOLEAN DEFAULT FALSE COMMENT '高活跃标记',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_tenant (tenant_id),
    INDEX idx_intent (intent_level),
    INDEX idx_churn (churn_risk)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户成功记录';
