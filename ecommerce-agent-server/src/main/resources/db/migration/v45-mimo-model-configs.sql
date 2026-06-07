-- ============================================================
-- v4.5: Xiaomi MiMo Token Plan model configs and route rules
-- ============================================================
-- API Key: configure via deployment secret or admin console
-- API Endpoint: https://token-plan-sgp.xiaomimimo.com/v1 (OpenAI 兼容)
-- ============================================================

-- MiMo model configurations (tenant 1 = default tenant)
INSERT IGNORE INTO `ai_model_config`
    (`tenant_id`, `model_code`, `model_name`, `provider`, `provider_code`, `credential_type`,
     `model_id`, `api_endpoint`, `api_key_encrypted`,
     `temperature`, `max_tokens`, `timeout_seconds`, `rate_limit_per_minute`,
     `status`, `priority`, `created_at`, `updated_at`)
VALUES
    -- mimo-v2.5-pro: complex reasoning model for agent orchestration
    (1, 'mimo-v2.5-pro', '小米MiMo v2.5 Pro', 'xiaomi_mimo', 'xiaomi_mimo_token_plan', 'TOKEN_PLAN_KEY',
     'mimo-v2.5-pro', 'https://token-plan-sgp.xiaomimimo.com/v1', '',
     0.70, 4096, 120, 60,
     'ACTIVE', 10, NOW(), NOW()),

    -- mimo-v2.5: standard model for customer service and RAG QA
    (1, 'mimo-v2.5', '小米MiMo v2.5', 'xiaomi_mimo', 'xiaomi_mimo_token_plan', 'TOKEN_PLAN_KEY',
     'mimo-v2.5', 'https://token-plan-sgp.xiaomimimo.com/v1', '',
     0.30, 2048, 60, 120,
     'ACTIVE', 20, NOW(), NOW());

-- MiMo route rules (tenant 1 = default tenant)
INSERT IGNORE INTO `ai_model_route_rule`
    (`tenant_id`, `rule_name`, `scene`, `channel`, `user_tag`, `model_code`,
     `priority`, `status`, `created_at`, `updated_at`)
VALUES
    -- Complex agent tasks use the Pro model
    (1, 'MiMo复杂推理', 'AGENT_COMPLEX', NULL, NULL, 'mimo-v2.5-pro',
     10, 'ACTIVE', NOW(), NOW()),

    -- Customer service uses the standard model (lower temperature for accuracy)
    (1, 'MiMo客服', 'CUSTOMER_SERVICE', NULL, NULL, 'mimo-v2.5',
     10, 'ACTIVE', NOW(), NOW()),

    -- RAG QA uses the standard model
    (1, 'MiMo知识问答', 'RAG_QA', NULL, NULL, 'mimo-v2.5',
     10, 'ACTIVE', NOW(), NOW()),

    -- Chat uses the standard model (RouterAgent + general chat)
    (1, 'MiMo聊天', 'CHAT', NULL, NULL, 'mimo-v2.5',
     10, 'ACTIVE', NOW(), NOW());
