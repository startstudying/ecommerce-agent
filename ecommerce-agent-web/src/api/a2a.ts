import request from '@/utils/request'

/**
 * 查询 A2A 任务列表
 */
export function getA2aTasks(params?: { skillId?: string; status?: string; page?: number; size?: number }) {
  return request.get('/a2a/tasks', { params })
}

/**
 * 查询 A2A 任务详情
 */
export function getA2aTaskDetail(taskId: string) {
  return request.get(`/a2a/tasks/${taskId}`)
}

export default {
  getA2aTasks,
  getA2aTaskDetail,
}
