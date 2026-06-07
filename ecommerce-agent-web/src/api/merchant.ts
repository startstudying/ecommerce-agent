import request from '@/utils/request'

/**
 * 商户相关接口
 */

export interface HotQuestion {
  question: string
  count: number
}

export interface HotProduct {
  productId?: number
  productName: string
  recommendCount: number
}

export interface DashboardStats {
  todayOrders: number
  todaySales: number
  todayAgentSessions: number
  agentResolutionRate: number
  pendingAfterSales: number
  todayTokenUsage: number
  remainingAgentChats: number
  todayRiskEvents: number
  planName: string
  planExpireDate: string
  // Phase 6 新增
  autoAnswerCount: number
  humanTakeoverCount: number
  knowledgeHitRate: number
  productRecommendCount: number
  userSatisfactionRate: number
  avgResponseTime: number
  // Phase 26 新增
  hotQuestions: HotQuestion[]
  hotProducts: HotProduct[]
  unresolvedQuestionCount: number
  optimizationSuggestions: string[]
}

export interface PackageInfo {
  code: string
  name: string
  maxAgentChats: number
  maxTokens: number
  maxShops: number
  maxStaff: number
  maxProducts: number
  expireDate: string
}

export interface UsageStats {
  agentChatsUsed: number
  agentChatsLimit: number
  tokensUsed: number
  tokensLimit: number
  shopsUsed: number
  shopsLimit: number
  staffUsed: number
  staffLimit: number
  productsUsed: number
  productsLimit: number
}

export interface Shop {
  id: number
  name: string
  code: string
  status: 'active' | 'inactive' | 'suspended'
  logo?: string
  description?: string
  createdAt: string
}

export interface StaffMember {
  id: number
  name: string
  email: string
  role: 'OWNER' | 'ADMIN' | 'STAFF'
  status: 'active' | 'inactive'
  joinedAt: string
  avatar?: string
}

/**
 * 获取仪表盘统计数据
 */
export function getDashboardStats() {
  return request.get<DashboardStats>('/merchant/dashboard/stats')
}

/**
 * 获取当前套餐信息
 */
export function getCurrentPackage() {
  return request.get<PackageInfo>('/merchant/package/current')
}

/**
 * 获取用量统计
 */
export function getUsageStats() {
  return request.get<UsageStats>('/merchant/usage/stats')
}

/**
 * 获取店铺列表
 */
export function getShopList() {
  return request.get<Shop[]>('/merchant/shops')
}

/**
 * 获取员工列表
 */
export function getStaffList() {
  return request.get<StaffMember[]>('/merchant/staff')
}

// --- Dashboard Chart APIs ---

export interface OrderTrendItem {
  date: string
  orders: number
  sales: number
}

export interface AgentUsageItem {
  date: string
  sessions: number
}

/**
 * 获取订单趋势数据
 */
export function getOrderTrend(days = 7) {
  return request.get<OrderTrendItem[]>('/merchant/dashboard/order-trend', { params: { days } })
}

/**
 * 获取 Agent 使用量趋势
 */
export function getAgentUsageTrend(days = 7) {
  return request.get<AgentUsageItem[]>('/merchant/dashboard/agent-usage', { params: { days } })
}

export default {
  getDashboardStats,
  getCurrentPackage,
  getUsageStats,
  getShopList,
  getStaffList,
  getOrderTrend,
  getAgentUsageTrend,
}
