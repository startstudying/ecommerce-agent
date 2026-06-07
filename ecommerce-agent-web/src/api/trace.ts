import request from '@/utils/request'

/**
 * AI Trace 查询 API
 */

/**
 * 获取 Trace 列表
 */
export function getTraces(params?: {
  success?: boolean
  scene?: string
  page?: number
  size?: number
}) {
  return request.get('/admin/ai/traces', { params })
}

/**
 * 获取 Trace 详情
 */
export function getTraceDetail(traceId: string) {
  return request.get(`/admin/ai/traces/${traceId}`)
}

export default {
  getTraces,
  getTraceDetail,
}
