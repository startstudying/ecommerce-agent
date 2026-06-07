import request from '@/utils/request'

/**
 * 试用状态详情
 */
export interface TrialStatusDetail {
  trialStatus: string
  trialPlan: string
  trialStartAt: string | null
  trialEndAt: string | null
  daysRemaining: number
  dailySessionLimit: number
  dailyTokenLimit: number
  maxProducts: number
  maxKnowledge: number
  trialDays: number
  todaySessions?: number
  remainingSessions?: number
  tenantId?: number
  tenantCode?: string
  tenantName?: string
}

/**
 * 创建试用商户请求
 */
export interface CreateTrialRequest {
  tenantName: string
  contactName: string
  contactPhone: string
  contactEmail?: string
}

/**
 * 创建试用商户
 */
export function createTrialTenant(data: CreateTrialRequest) {
  return request.post<any, TrialStatusDetail>('/tenant/trial', data)
}

/**
 * 获取试用状态（tenantId 从后端登录态获取）
 */
export function getTrialStatus() {
  return request.get<any, TrialStatusDetail>('/tenant/trial/status')
}
