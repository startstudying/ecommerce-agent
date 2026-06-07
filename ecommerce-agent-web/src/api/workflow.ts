import request from '@/utils/request'

/**
 * 执行工作流
 */
export function runWorkflow(data: { userInput: string; sessionId?: number }) {
  return request.post('/workflows/run', data)
}

/**
 * 查询工作流日志
 */
export function getWorkflowLogs(params?: { sessionId?: number; page?: number; size?: number }) {
  return request.get('/workflows/logs', { params })
}

/**
 * 获取工作流步骤详情
 */
export function getWorkflowSteps(runId: number) {
  return request.get(`/workflows/logs/${runId}/steps`)
}

export default {
  runWorkflow,
  getWorkflowLogs,
  getWorkflowSteps,
}
