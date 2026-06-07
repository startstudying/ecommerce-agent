import request from '@/utils/request'

/**
 * 商户反馈 API
 */

export interface MerchantFeedback {
  id: number
  tenantId: number
  shopId: number
  userId: number
  feedbackType: string
  rating: number
  content: string
  contactInfo?: string
  status: string
  createdAt: string
  updatedAt: string
}

export interface FeedbackTypeOption {
  value: string
  label: string
}

/** 提交反馈 */
export function submitFeedback(data: {
  feedbackType: string
  rating: number
  content: string
  contactInfo?: string
}) {
  return request.post('/merchant/feedback', data)
}

/** 获取反馈列表 */
export function getMerchantFeedbackList(params?: {
  page?: number
  size?: number
  status?: string
  feedbackType?: string
}) {
  return request.get('/merchant/feedback', { params })
}

/** 获取反馈类型列表 */
export function getFeedbackTypes() {
  return request.get<FeedbackTypeOption[]>('/merchant/feedback/types')
}

export default {
  submitFeedback,
  getMerchantFeedbackList,
  getFeedbackTypes,
}
