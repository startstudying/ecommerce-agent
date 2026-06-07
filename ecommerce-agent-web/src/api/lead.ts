import request from '@/utils/request'

/**
 * 销售线索相关接口
 */

export interface LeadForm {
  id: number
  companyName: string
  contactName: string
  contactPhone: string
  contactEmail: string | null
  industry: string | null
  monthlyOrders: string | null
  currentSolution: string | null
  source: string | null
  status: number
  assignedTo: number | null
  notes: string | null
  tenantId: number | null
  createdAt: string
  updatedAt: string
}

export interface LeadFormRequest {
  companyName: string
  contactName: string
  contactPhone: string
  contactEmail?: string
  industry?: string
  monthlyOrders?: string
  currentSolution?: string
  source?: string
}

export interface LeadPage {
  records: LeadForm[]
  total: number
  page: number
  size: number
}

/**
 * 提交销售线索（公开接口）
 */
export function submitLead(data: LeadFormRequest) {
  return request.post<any, LeadForm>('/leads', data)
}

/**
 * 获取线索列表（管理员）
 */
export function getLeadList(page = 1, size = 20, status?: number) {
  return request.get<any, LeadPage>('/admin/leads', {
    params: { page, size, status },
  })
}

/**
 * 更新线索状态（管理员）
 */
export function updateLeadStatus(id: number, status: number) {
  return request.put(`/admin/leads/${id}/status`, { status })
}

/**
 * 线索转试用（管理员）
 */
export function convertLead(id: number, data?: { tenantName?: string; tenantCode?: string; trialPlan?: string }) {
  return request.post<any, LeadForm>(`/admin/leads/${id}/convert`, data)
}

export default {
  submitLead,
  getLeadList,
  updateLeadStatus,
  convertLead,
}
