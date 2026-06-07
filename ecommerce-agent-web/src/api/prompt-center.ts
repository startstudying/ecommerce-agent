import request from '@/utils/request'

/**
 * Prompt 中心 API
 */

/** 获取模板列表 */
export function getPromptTemplates() {
  return request.get('/ai/prompts')
}

/** 保存模板 */
export function savePromptTemplate(data: Record<string, unknown>) {
  return request.post('/ai/prompts', data)
}

/** 获取模板版本列表 */
export function getPromptVersions(templateId: number) {
  return request.get(`/ai/prompts/${templateId}/versions`)
}

/** 保存版本 */
export function savePromptVersion(templateId: number, data: Record<string, unknown>) {
  return request.post(`/ai/prompts/${templateId}/versions`, data)
}

/** 发布版本 */
export function releasePromptVersion(templateId: number, versionId: number) {
  return request.post(`/ai/prompts/${templateId}/versions/${versionId}/release`)
}

/** 获取发布历史 */
export function getPromptReleases(templateId: number) {
  return request.get(`/ai/prompts/${templateId}/releases`)
}

/** 渲染预览 */
export function renderPrompt(data: { templateCode: string; variables: Record<string, string> }) {
  return request.post('/ai/prompts/render', data)
}

export default {
  getPromptTemplates,
  savePromptTemplate,
  getPromptVersions,
  savePromptVersion,
  releasePromptVersion,
  getPromptReleases,
  renderPrompt,
}
