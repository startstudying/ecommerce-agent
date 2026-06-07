import request from '@/utils/request'

/**
 * 试用运营看板相关接口
 */

export interface TrialDashboardStats {
  activeTrialCount: number
  activeMerchantCount: number
  expiringCount: number
  totalSessions: number
  totalTokenCost: number
  avgSatisfactionRate: number
  humanTakeoverRate: number
  topFailureScene: string | null
  highRiskEventCount: number
}

export interface TrialMerchant {
  tenantId: number
  tenantCode: string
  tenantName: string
  contactName: string
  contactPhone: string
  trialStatus: string
  trialPlan: string
  trialStartAt: string | null
  trialEndAt: string | null
  daysRemaining: number
  totalSessions: number
  totalTokens: number
  tokenCost: number
  satisfactionRate: number
  lastActiveAt: string | null
}

export interface TrialMerchantPage {
  list: TrialMerchant[]
  total: number
  page: number
  size: number
}

/**
 * 获取试用统计概览
 */
export function getTrialStats() {
  return request.get<any, TrialDashboardStats>('/admin/trials/stats')
}

/**
 * 获取试用商户列表（分页）
 */
export function getTrialMerchants(page = 1, size = 10) {
  return request.get<any, TrialMerchantPage>('/admin/trials/merchants', {
    params: { page, size },
  })
}
