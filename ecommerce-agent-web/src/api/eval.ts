import request from '@/utils/request'

/**
 * 评估系统 API
 */

/** 获取数据集列表 */
export function getEvalDatasets() {
  return request.get('/ai/evals/datasets')
}

/** 获取数据集详情 */
export function getEvalDatasetDetail(code: string) {
  return request.get(`/ai/evals/datasets/${code}`)
}

/** 创建数据集 */
export function createEvalDataset(data: Record<string, unknown>) {
  return request.post('/ai/evals/datasets', data)
}

/** 添加样本 */
export function addEvalSample(code: string, data: Record<string, unknown>) {
  return request.post(`/ai/evals/datasets/${code}/samples`, data)
}

/** 获取评估运行列表 */
export function getEvalRuns(params: { page?: number; size?: number }) {
  return request.get('/ai/evals/runs', { params })
}

/** 获取运行详情 */
export function getEvalRunDetail(code: string) {
  return request.get(`/ai/evals/runs/${code}`)
}

/** 创建并启动运行 */
export function createEvalRun(data: {
  runName: string
  datasetCode: string
  targetType: string
  targetCode: string
  modelCode?: string
  promptCode?: string
}) {
  return request.post('/ai/evals/runs', data)
}

/** 获取运行结果 */
export function getEvalResults(code: string) {
  return request.get(`/ai/evals/runs/${code}/results`)
}

/** 提交反馈 */
export function submitFeedback(data: { traceId: string; rating: number; feedbackType: string; feedbackText?: string }) {
  return request.post('/ai/feedback', data)
}

/** 获取反馈列表 */
export function getFeedbacks(params?: { page?: number; size?: number }) {
  return request.get('/ai/feedback', { params })
}

/** 重建成本汇总 */
export function rebuildCostSummary(date: string) {
  return request.post(`/admin/ai/metrics/costs/rebuild?date=${date}`)
}

/** 获取成本汇总 */
export function getCostSummaries(params?: { startDate?: string; endDate?: string }) {
  return request.get('/admin/ai/metrics/costs', { params })
}

/** 获取质量指标 */
export function getQualityMetrics() {
  return request.get('/admin/ai/metrics/quality')
}

/** 获取仪表盘数据 */
export function getDashboard() {
  return request.get('/admin/ai/metrics/dashboard')
}

export default {
  getEvalDatasets,
  getEvalDatasetDetail,
  createEvalDataset,
  addEvalSample,
  getEvalRuns,
  getEvalRunDetail,
  createEvalRun,
  getEvalResults,
  submitFeedback,
  getFeedbacks,
  rebuildCostSummary,
  getCostSummaries,
  getQualityMetrics,
  getDashboard,
}
