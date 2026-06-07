-- v4.5: Feature flag for Xiaomi MiMo Token Plan provider (default OFF)
INSERT INTO feature_flag (flag_key, flag_name, enabled, module_code, description, created_at, updated_at)
VALUES ('xiaomi_mimo_token_plan_enabled', '小米MiMo Token Plan', 0, 'ai_gateway', '启用小米MiMo Token Plan供应商接入（tp-xxxxx密钥格式）', NOW(), NOW());
