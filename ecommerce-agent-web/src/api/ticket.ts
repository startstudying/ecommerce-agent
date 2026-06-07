import request from '@/utils/request'

/**
 * 获取工单列表
 */
export function getTickets(params?: { status?: number; page?: number; pageSize?: number }) {
  return request.get('/tickets', { params })
}

/**
 * 获取工单详情
 */
export function getTicketDetail(id: number) {
  return request.get(`/tickets/${id}`)
}

/**
 * 创建工单
 */
export function createTicket(data: {
  subject: string
  description?: string
  ticketType?: number
  priority?: number
  source?: string
  sessionId?: string
}) {
  return request.post('/tickets', data)
}

/**
 * 更新工单状态
 */
export function updateTicketStatus(id: number, status: number) {
  return request.put(`/tickets/${id}/status`, { status })
}

/**
 * 回复工单
 */
export function replyToTicket(id: number, content: string, senderName?: string) {
  return request.post(`/tickets/${id}/messages`, { content, senderName })
}

/**
 * 获取工单统计
 */
export function getTicketStats() {
  return request.get('/tickets/stats')
}

export default {
  getTickets,
  getTicketDetail,
  createTicket,
  updateTicketStatus,
  replyToTicket,
  getTicketStats,
}
