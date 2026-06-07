import request from '@/utils/request'

/**
 * 行业模板相关接口
 */

export interface IndustryTemplate {
  id: number
  industryCode: string
  industryName: string
  faqTemplate: string | null
  productFields: string | null
  agentWelcome: string | null
  shippingPolicy: string | null
  returnPolicy: string | null
  isActive: boolean
  createdAt: string
}

/**
 * 获取所有活跃的行业模板
 */
export function listTemplates() {
  return request.get<any, IndustryTemplate[]>('/industry-templates')
}

/**
 * 根据行业编码获取模板
 */
export function getByCode(industryCode: string) {
  return request.get<any, IndustryTemplate>(`/industry-templates/${industryCode}`)
}

/**
 * 一键应用模板
 */
export function applyTemplate(industryCode: string) {
  return request.post<any, IndustryTemplate>(`/industry-templates/${industryCode}/apply`)
}

export default {
  listTemplates,
  getByCode,
  applyTemplate,
}
