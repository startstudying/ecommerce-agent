import request from '@/utils/request'

/**
 * Skill 相关 API
 * 包含 Skill 列表、详情、执行、日志和反馈
 */

/**
 * 获取 Skill 列表（分页）
 */
export function getSkills(category?: string) {
  return request.get('/skills', { params: { category } })
}

/**
 * 获取所有 Skill（不分页）
 */
export function getAllSkills() {
  return request.get('/skills/all')
}

/**
 * 获取 Skill 详情
 */
export function getSkillDetail(skillCode: string) {
  return request.get(`/skills/${skillCode}`)
}

/**
 * 执行 Skill
 */
export function runSkill(skillCode: string, input: Record<string, any>) {
  return request.post(`/skills/${skillCode}/run`, { input })
}

/**
 * 获取执行日志
 */
export function getSkillLogs(params?: {
  skillCode?: string
  success?: number
  startDate?: string
  endDate?: string
  page?: number
  size?: number
}) {
  return request.get('/skills/logs', { params })
}

/**
 * 提交反馈
 */
export function submitFeedback(data: {
  runLogId: number
  rating: number
  feedback?: string
}) {
  return request.post('/skills/feedback', data)
}

/**
 * 获取 Skill 反馈列表
 */
export function getSkillFeedback(skillCode: string) {
  return request.get(`/skills/feedback/${skillCode}`)
}

export default {
  getSkills,
  getAllSkills,
  getSkillDetail,
  runSkill,
  getSkillLogs,
  submitFeedback,
  getSkillFeedback,
}
