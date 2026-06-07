import request from '@/utils/request'

/**
 * 工具网关 API
 */

/** 获取工具列表 */
export function getToolList() {
  return request.get('/ai/tools')
}

/** 获取工具详情 */
export function getToolDetail(toolCode: string) {
  return request.get(`/ai/tools/${toolCode}`)
}

/** 保存工具 */
export function saveTool(data: Record<string, unknown>) {
  return request.post('/ai/tools', data)
}

/** 执行工具 */
export function executeTool(toolCode: string, data: { input: string }) {
  return request.post(`/ai/tools/${toolCode}/execute`, data)
}

/** 禁用工具 */
export function disableTool(toolCode: string) {
  return request.post(`/ai/tools/${toolCode}/disable`)
}

export default {
  getToolList,
  getToolDetail,
  saveTool,
  executeTool,
  disableTool,
}
