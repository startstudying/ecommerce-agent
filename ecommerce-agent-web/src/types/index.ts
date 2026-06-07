/**
 * 全局类型定义
 */

// ==================== 通用类型 ====================

export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  success: boolean
  timestamp: number
}

export interface PaginationParams {
  page: number
  size: number
}

export interface PaginationResult<T> {
  list: T[]
  total: number
  page: number
  size: number
  pages: number
}

// ==================== 用户类型 ====================

export interface User {
  id: number
  username: string
  nickname?: string
  avatar?: string
  email?: string
  phone?: string
  status: number
  roles: string[]
  permissions: string[]
  createdAt: string
  updatedAt: string
}

export interface LoginForm {
  username: string
  password: string
  remember?: boolean
  captcha?: string
}

export interface RegisterForm {
  username: string
  password: string
  confirmPassword: string
  email?: string
  phone?: string
  captcha?: string
}

// ==================== 商品类型 ====================

export interface Product {
  id: string
  name: string
  description?: string
  price: number
  originalPrice?: number
  stock: number
  categoryId: string
  categoryName?: string
  images: string[]
  mainImage?: string
  status: number
  sales: number
  rating?: number
  attributes?: ProductAttribute[]
  skuList?: ProductSku[]
  createdAt: string
  updatedAt: string
}

export interface ProductAttribute {
  name: string
  value: string
}

export interface ProductSku {
  id: string
  skuCode: string
  price: number
  stock: number
  attributes: Record<string, string>
  image?: string
}

export interface ProductCategory {
  id: string
  name: string
  parentId?: string
  level: number
  sort: number
  icon?: string
  children?: ProductCategory[]
}

// ==================== 订单类型 ====================

export interface Order {
  id: string
  orderNo: string
  userId: number
  status: OrderStatus
  totalAmount: number
  discountAmount?: number
  freightAmount?: number
  payAmount: number
  payType?: number
  payTime?: string
  items: OrderItem[]
  address: OrderAddress
  remark?: string
  logistics?: LogisticsInfo
  createdAt: string
  updatedAt: string
}

export type OrderStatus =
  | 'pending_payment'
  | 'pending_shipment'
  | 'pending_receipt'
  | 'completed'
  | 'cancelled'
  | 'refunding'
  | 'refunded'

export interface OrderItem {
  id: string
  productId: string
  productName: string
  productImage: string
  skuId?: string
  skuName?: string
  price: number
  quantity: number
  totalAmount: number
}

export interface OrderAddress {
  name: string
  phone: string
  province: string
  city: string
  district: string
  address: string
  zipCode?: string
}

// ==================== 物流类型 ====================

export interface LogisticsInfo {
  company: string
  companyCode: string
  trackingNo: string
  status: LogisticsStatus
  traces: LogisticsTrace[]
}

export type LogisticsStatus =
  | 'pending'
  | 'collected'
  | 'in_transit'
  | 'delivered'
  | 'signed'
  | 'exception'

export interface LogisticsTrace {
  time: string
  content: string
  location?: string
}

// ==================== 售后类型 ====================

export interface AfterSale {
  id: string
  afterSaleNo: string
  orderId: string
  orderItemId: string
  type: AfterSaleType
  reason: string
  description?: string
  images?: string[]
  status: AfterSaleStatus
  refundAmount?: number
  createdAt: string
  updatedAt: string
}

export type AfterSaleType = 'refund' | 'return_refund' | 'exchange'

export type AfterSaleStatus =
  | 'pending'
  | 'approved'
  | 'rejected'
  | 'returning'
  | 'returned'
  | 'refunding'
  | 'completed'
  | 'closed'

// ==================== Agent/聊天类型 ====================

export interface AgentMessage {
  id: string
  role: 'user' | 'assistant' | 'system' | 'tool'
  content: string
  type?: 'text' | 'image' | 'card' | 'tool_call' | 'tool_result'
  toolCalls?: ToolCall[]
  toolResults?: ToolResult[]
  metadata?: Record<string, any>
  timestamp: number
}

export interface ToolCall {
  id: string
  name: string
  arguments: Record<string, any>
}

export interface ToolResult {
  toolCallId: string
  name: string
  result: any
  success: boolean
  error?: string
}

export interface ChatRequest {
  sessionId?: string
  message: string
  history?: AgentMessage[]
  stream?: boolean
}

export interface ChatStreamEvent {
  event: 'message' | 'tool_call' | 'tool_result' | 'error' | 'done'
  data: any
}

// ==================== 工具调用类型 ====================

export interface ToolDefinition {
  name: string
  description: string
  parameters: {
    type: string
    properties: Record<string, any>
    required?: string[]
  }
}

export interface ToolLog {
  id: string
  toolName: string
  input: Record<string, any>
  output?: any
  error?: string
  duration: number
  timestamp: number
  success: boolean
}

// ==================== 路由类型 ====================

export interface RouteMeta {
  title?: string
  icon?: string
  requiresAuth?: boolean
  roles?: string[]
  permissions?: string[]
  hidden?: boolean
  keepAlive?: boolean
}
