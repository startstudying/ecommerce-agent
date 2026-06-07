import request from '@/utils/request'
import { createSSEClient, type SSEClient } from '@/utils/sse'
import type { ChatRequest } from '@/types'

/**
 * Agent聊天API
 * 包含普通请求和SSE流式请求
 */

/**
 * 发送普通聊天消息
 */
export function sendMessage(data: ChatRequest) {
  return request.post('/agent/chat', data)
}

/**
 * 创建SSE流式聊天连接
 */
export function createChatStream(
  data: ChatRequest,
  callbacks: {
    onMessage?: (content: string) => void
    onToolCall?: (toolCall: any) => void
    onToolResult?: (result: any) => void
    onOrder?: (order: any) => void
    onProduct?: (product: any) => void
    onLogistics?: (logistics: any) => void
    onAfterSale?: (afterSale: any) => void
    onError?: (error: any) => void
    onComplete?: (traceId?: string) => void
  }
): SSEClient {
  let capturedTraceId: string | undefined
  const token = localStorage.getItem('token') || ''
  const client = createSSEClient({
    url: '/api/agent/chat/stream',
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': token,
    },
    body: {
      ...data,
      stream: true,
    },
    onMessage: (data) => {
      if (data.type === 'content') {
        callbacks.onMessage?.(data.content)
      }
      if (data.traceId != null) {
        capturedTraceId = String(data.traceId)
      }
    },
    onToolCall: (data) => {
      callbacks.onToolCall?.(data)
    },
    onToolResult: (data) => {
      callbacks.onToolResult?.(data)
    },
    onOrder: (data) => {
      callbacks.onOrder?.(data)
    },
    onProduct: (data) => {
      callbacks.onProduct?.(data)
    },
    onLogistics: (data) => {
      callbacks.onLogistics?.(data)
    },
    onAfterSale: (data) => {
      callbacks.onAfterSale?.(data)
    },
    onError: (error) => {
      callbacks.onError?.(error)
    },
    onClose: () => {
      callbacks.onComplete?.(capturedTraceId)
    },
  })

  client.connect()
  return client
}

/**
 * 获取会话历史
 */
export function getSessionHistory(sessionId: string) {
  return request.get(`/agent/sessions/${sessionId}/history`)
}

/**
 * 获取会话列表
 */
export function getSessions() {
  return request.get('/agent/sessions')
}

/**
 * 删除会话
 */
export function deleteSession(sessionId: string) {
  return request.delete(`/agent/sessions/${sessionId}`)
}

/**
 * 清空会话历史
 */
export function clearSessionHistory(sessionId: string) {
  return request.post(`/agent/sessions/${sessionId}/clear`)
}

/**
 * 获取工具列表
 */
export function getTools() {
  return request.get('/agent/tools')
}

/**
 * 获取工具调用日志
 */
export function getToolLogs(params?: { page?: number; size?: number; toolName?: string }) {
  return request.get('/agent/tools/logs', { params })
}

/**
 * 获取工具调用详情
 */
export function getToolLogDetail(logId: string) {
  return request.get(`/agent/tools/logs/${logId}`)
}

/**
 * 执行工具（管理员）
 */
export function executeTool(toolName: string, params: Record<string, any>) {
  return request.post('/agent/tools/execute', {
    toolName,
    params,
  })
}

/**
 * 获取Agent配置
 */
export function getAgentConfig() {
  return request.get('/agent/config')
}

/**
 * 更新Agent配置（管理员）
 */
export function updateAgentConfig(config: Record<string, any>) {
  return request.put('/agent/config', config)
}

export default {
  sendMessage,
  createChatStream,
  getSessionHistory,
  getSessions,
  deleteSession,
  clearSessionHistory,
  getTools,
  getToolLogs,
  getToolLogDetail,
  executeTool,
  getAgentConfig,
  updateAgentConfig,
}
