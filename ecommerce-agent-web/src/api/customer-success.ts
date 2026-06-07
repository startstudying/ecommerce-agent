import request from '@/utils/request'

/**
 * 客户成功相关接口
 */

export interface CustomerSuccessRecord {
  id: number
  tenantId: number
  industry: string | null
  trialGoal: string | null
  followUpNote: string | null
  nextFollowUpAt: string | null
  intentLevel: number | null
  churnRisk: number | null
  isActive: boolean
  createdAt: string
  updatedAt: string
}

export interface CustomerSuccessPage {
  records: CustomerSuccessRecord[]
  total: number
  page: number
  size: number
}

/**
 * 创建客户成功记录
 */
export function createRecord(data: Partial<CustomerSuccessRecord>) {
  return request.post<any, CustomerSuccessRecord>('/admin/customer-success', data)
}

/**
 * 更新客户成功记录
 */
export function updateRecord(id: number, data: Partial<CustomerSuccessRecord>) {
  return request.put<any, CustomerSuccessRecord>(`/admin/customer-success/${id}`, data)
}

/**
 * 获取客户成功记录列表
 */
export function getRecordList(page = 1, size = 20, churnRisk?: number, intentLevel?: number) {
  return request.get<any, CustomerSuccessPage>('/admin/customer-success', {
    params: { page, size, churnRisk, intentLevel },
  })
}

/**
 * 获取待跟进记录
 */
export function getPendingFollowUps(limit = 10) {
  return request.get<any, CustomerSuccessRecord[]>('/admin/customer-success/pending', {
    params: { limit },
  })
}

/**
 * 根据租户ID获取记录
 */
export function getByTenantId(tenantId: number) {
  return request.get<any, CustomerSuccessRecord>(`/admin/customer-success/tenant/${tenantId}`)
}

export default {
  createRecord,
  updateRecord,
  getRecordList,
  getPendingFollowUps,
  getByTenantId,
}
