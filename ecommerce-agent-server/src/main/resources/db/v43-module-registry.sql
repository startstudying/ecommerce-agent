-- v4.3 Module Registry + Feature Flag System

CREATE TABLE IF NOT EXISTS module_registry (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  module_code VARCHAR(50) NOT NULL UNIQUE,
  module_name VARCHAR(100) NOT NULL,
  category VARCHAR(20) NOT NULL DEFAULT 'OPTIONAL',
  status VARCHAR(20) NOT NULL DEFAULT 'ENABLED',
  description VARCHAR(500),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS feature_flag (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  flag_key VARCHAR(100) NOT NULL UNIQUE,
  flag_name VARCHAR(200) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  module_code VARCHAR(50),
  description VARCHAR(500),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS feature_flag_tenant_override (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  flag_key VARCHAR(100) NOT NULL,
  tenant_id BIGINT NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_flag_tenant (flag_key, tenant_id)
);

-- Seed data: Module Registry
INSERT INTO module_registry (module_code, module_name, category, status, description) VALUES
('CORE_COMMERCE', '核心电商', 'CORE', 'ENABLED', '商品、订单、支付、物流、售后'),
('AGENT_CHAT', 'Agent 对话', 'CORE', 'ENABLED', '买家 AI 对话能力'),
('AI_GATEWAY', 'AI 网关', 'CORE', 'ENABLED', '统一 AI 请求入口、Trace、护栏'),
('RAG_ENGINE', 'RAG 知识库', 'OPTIONAL', 'ENABLED', '文档解析、向量检索、知识问答'),
('SKILL_SYSTEM', 'Skill 系统', 'OPTIONAL', 'ENABLED', 'AI Skill 执行引擎'),
('WORKFLOW_ENGINE', 'Workflow 引擎', 'OPTIONAL', 'ENABLED', '多 Agent 编排'),
('A2A_PROTOCOL', 'A2A 协议', 'EXPERIMENTAL', 'DISABLED', 'Agent-to-Agent JSON-RPC'),
('EVAL_OPS', '评估系统', 'EXPERIMENTAL', 'ENABLED', 'AI 质量评估'),
('BILLING', '计费系统', 'OPTIONAL', 'DISABLED', 'SaaS 套餐计费'),
('DEMO_TOOLS', '演示工具', 'CORE', 'ENABLED', 'Demo 数据重置、导入导出');

-- Seed data: Feature Flags
INSERT INTO feature_flag (flag_key, flag_name, enabled, module_code, description) VALUES
('agent.chat.enabled', 'Agent 对话', 1, 'AGENT_CHAT', '买家 AI 对话总开关'),
('agent.auto.draft', '自动创建草稿', 1, 'AGENT_CHAT', 'Agent 自动创建订单草稿'),
('agent.auto.recommend', '自动推荐商品', 1, 'AGENT_CHAT', 'Agent 自动推荐商品'),
('rag.enabled', 'RAG 知识库', 1, 'RAG_ENGINE', 'RAG 检索总开关'),
('skill.enabled', 'Skill 系统', 1, 'SKILL_SYSTEM', 'Skill 执行总开关'),
('workflow.enabled', 'Workflow 引擎', 1, 'WORKFLOW_ENGINE', 'Workflow 编排总开关'),
('a2a.enabled', 'A2A 协议', 0, 'A2A_PROTOCOL', 'A2A JSON-RPC 总开关'),
('eval.enabled', '评估系统', 1, 'EVAL_OPS', 'EvalOps 评估总开关'),
('demo.reset.enabled', 'Demo 重置', 1, 'DEMO_TOOLS', '允许重置 Demo 数据');
