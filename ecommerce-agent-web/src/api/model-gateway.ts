import request from '@/utils/request'

/**
 * 模型网关 API
 */

/** 获取模型列表 */
export function getModelList() {
  return request.get('/ai/models')
}

/** 保存模型配置 */
export function saveModel(data: Record<string, unknown>) {
  return request.post('/ai/models', data)
}

/** 获取路由规则列表 */
export function getModelRoutes() {
  return request.get('/ai/models/routes')
}

/** 获取调用日志 */
export function getModelCallLogs(params: { modelCode?: string; page?: number; size?: number }) {
  return request.get('/ai/models/call-logs', { params })
}

export default {
  getModelList,
  saveModel,
  getModelRoutes,
  getModelCallLogs,
}
