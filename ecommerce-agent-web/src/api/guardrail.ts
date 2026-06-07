import request from '@/utils/request'

/**
 * 安全护栏 API
 */

/** 获取规则列表 */
export function getGuardrailRules() {
  return request.get('/ai/guardrails')
}

/** 获取规则详情 */
export function getGuardrailDetail(ruleCode: string) {
  return request.get(`/ai/guardrails/${ruleCode}`)
}

/** 保存规则 */
export function saveGuardrailRule(data: Record<string, unknown>) {
  return request.post('/ai/guardrails', data)
}

/** 获取检查日志 */
export function getGuardrailLogs(params: { ruleCode?: string; page?: number; size?: number }) {
  return request.get('/ai/guardrails/logs', { params })
}

/** 手动测试 */
export function checkGuardrail(data: { text: string; traceId?: string; phase?: string }) {
  return request.post('/ai/guardrails/check', data)
}

export default {
  getGuardrailRules,
  getGuardrailDetail,
  saveGuardrailRule,
  getGuardrailLogs,
  checkGuardrail,
}
