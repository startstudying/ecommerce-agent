-- v4.5: Add provider_code and credential_type to ai_model_config
ALTER TABLE ai_model_config
    ADD COLUMN provider_code VARCHAR(64) DEFAULT NULL COMMENT '供应商编码：区分同一供应商的不同接入方式' AFTER provider,
    ADD COLUMN credential_type VARCHAR(32) DEFAULT NULL COMMENT '凭证类型：API_KEY, TOKEN_PLAN_KEY' AFTER provider_code;

-- v4.5: Add provider_code and base_url_type to ai_model_call_log
ALTER TABLE ai_model_call_log
    ADD COLUMN provider_code VARCHAR(64) DEFAULT NULL COMMENT '供应商编码' AFTER model_id,
    ADD COLUMN base_url_type VARCHAR(32) DEFAULT NULL COMMENT '基础URL类型：PAY_AS_YOU_GO, TOKEN_PLAN' AFTER provider_code;
