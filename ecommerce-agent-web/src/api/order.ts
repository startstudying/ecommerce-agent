import request from '@/utils/request'
/**
 * 订单相关接口
 */

/**
 * 获取订单列表
 */
export function getOrders(params?: {
  page?: number
  size?: number
  status?: string
  startDate?: string
  endDate?: string
}) {
  return request.get('/orders', { params })
}

/**
 * 获取订单详情
 */
export function getOrderDetail(orderId: string) {
  return request.get(`/orders/${orderId}`)
}

/**
 * 创建订单
 */
export function createOrder(data: {
  items: { productId: string; skuId?: string; quantity: number }[]
  addressId: string
  remark?: string
  couponId?: string
}) {
  return request.post('/orders', data)
}

/**
 * 取消订单
 */
export function cancelOrder(orderId: string, reason?: string) {
  return request.post(`/orders/${orderId}/cancel`, { reason })
}

/**
 * 确认收货
 */
export function confirmReceipt(orderId: string) {
  return request.post(`/orders/${orderId}/confirm`)
}

/**
 * 删除订单
 */
export function deleteOrder(orderId: string) {
  return request.delete(`/orders/${orderId}`)
}

/**
 * 获取订单物流信息
 */
export function getOrderLogistics(orderId: string) {
  return request.get(`/orders/${orderId}/logistics`)
}

/**
 * 获取订单统计
 */
export function getOrderStatistics() {
  return request.get('/orders/statistics')
}

/**
 * 再次购买
 */
export function reorder(orderId: string) {
  return request.post(`/orders/${orderId}/reorder`)
}

// ==================== 售后相关 ====================

/**
 * 申请售后
 */
export function applyAfterSale(data: {
  orderId: string
  orderItemId: string
  type: 'refund' | 'return_refund' | 'exchange'
  reason: string
  description?: string
  images?: string[]
  refundAmount?: number
}) {
  return request.post('/after-sales', data)
}

/**
 * 获取售后列表
 */
export function getAfterSales(params?: { page?: number; size?: number }) {
  return request.get('/after-sales', { params })
}

/**
 * 获取售后详情
 */
export function getAfterSaleDetail(afterSaleId: string) {
  return request.get(`/after-sales/${afterSaleId}`)
}

/**
 * 取消售后申请
 */
export function cancelAfterSale(afterSaleId: string) {
  return request.post(`/after-sales/${afterSaleId}/cancel`)
}

/**
 * 填写退货物流
 */
export function fillReturnLogistics(
  afterSaleId: string,
  data: { company: string; trackingNo: string }
) {
  return request.post(`/after-sales/${afterSaleId}/return-logistics`, data)
}

// ==================== 管理员接口 ====================

/**
 * 获取所有订单（管理员）
 */
export function getAllOrders(params?: {
  page?: number
  size?: number
  status?: string
  keyword?: string
}) {
  return request.get('/admin/orders', { params })
}

/**
 * 订单发货（管理员）
 */
export function shipOrder(
  orderId: string,
  data: { company: string; trackingNo: string }
) {
  return request.post(`/admin/orders/${orderId}/ship`, data)
}

/**
 * 修改订单金额（管理员）
 */
export function adjustOrderAmount(orderId: string, amount: number, reason: string) {
  return request.post(`/admin/orders/${orderId}/adjust`, { amount, reason })
}

/**
 * 获取所有售后申请（管理员）
 */
export function getAllAfterSales(params?: {
  page?: number
  size?: number
  status?: string
}) {
  return request.get('/admin/after-sales', { params })
}

/**
 * 处理售后申请（管理员）
 */
export function processAfterSale(
  afterSaleId: string,
  data: {
    action: 'approve' | 'reject'
    remark?: string
    refundAmount?: number
  }
) {
  return request.post(`/admin/after-sales/${afterSaleId}/process`, data)
}

/**
 * 确认退款（管理员）
 */
export function confirmRefund(afterSaleId: string) {
  return request.post(`/admin/after-sales/${afterSaleId}/refund`)
}

export default {
  getOrders,
  getOrderDetail,
  createOrder,
  cancelOrder,
  confirmReceipt,
  deleteOrder,
  getOrderLogistics,
  getOrderStatistics,
  reorder,
  applyAfterSale,
  getAfterSales,
  getAfterSaleDetail,
  cancelAfterSale,
  fillReturnLogistics,
  getAllOrders,
  shipOrder,
  adjustOrderAmount,
  getAllAfterSales,
  processAfterSale,
  confirmRefund,
}
