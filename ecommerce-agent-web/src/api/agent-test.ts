import request from '@/utils/request'

/**
 * Agent 测试台 API
 */

/**
 * 发送测试问题
 */
export function testAgent(data: { message: string }) {
  return request.post('/merchant/agent/test', data)
}

/**
 * 提交测试反馈
 */
export function submitTestFeedback(data: {
  traceId: string
  feedbackType: string
  feedbackText?: string
}) {
  return request.post('/merchant/agent/test/feedback', data)
}

export default {
  testAgent,
  submitTestFeedback,
}
