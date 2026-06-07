/**
 * SSE客户端封装
 * 支持EventSource，处理各种事件类型
 */

export type SSEEventType = 'message' | 'error' | 'open' | 'close' | 'tool_call' | 'tool_result' | 'order' | 'product' | 'logistics' | 'after_sale'

export interface SSEMessage {
  id?: string
  event?: string
  data: string
}

export interface SSEOptions {
  url: string
  headers?: Record<string, string>
  body?: Record<string, any>
  method?: 'GET' | 'POST'
  onMessage?: (data: any, event?: string) => void
  onError?: (error: Event) => void
  onOpen?: () => void
  onClose?: () => void
  onToolCall?: (data: any) => void
  onToolResult?: (data: any) => void
  onOrder?: (data: any) => void
  onProduct?: (data: any) => void
  onLogistics?: (data: any) => void
  onAfterSale?: (data: any) => void
}

export class SSEClient {
  private eventSource: EventSource | null = null
  private abortController: AbortController | null = null
  private options: SSEOptions
  private reconnectAttempts = 0
  private maxReconnectAttempts = 3
  private reconnectDelay = 1000

  constructor(options: SSEOptions) {
    this.options = options
  }

  /**
   * 连接SSE服务
   */
  connect(): void {
    const { url, headers, body, method = 'GET' } = this.options

    // 使用fetch实现POST SSE
    if (method === 'POST') {
      this.connectWithFetch(url, headers, body)
    } else {
      this.connectWithEventSource(url)
    }
  }

  /**
   * 使用EventSource连接（仅支持GET）
   */
  private connectWithEventSource(url: string): void {
    this.eventSource = new EventSource(url)

    this.eventSource.onopen = () => {
      this.reconnectAttempts = 0
      this.options.onOpen?.()
    }

    this.eventSource.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        this.handleMessage(data, event.type)
      } catch {
        this.options.onMessage?.(event.data, event.type)
      }
    }

    this.eventSource.onerror = (error) => {
      this.options.onError?.(error)
      this.handleReconnect()
    }

    // 监听自定义事件
    this.eventSource.addEventListener('tool_call', (event) => {
      this.handleEventData(event, this.options.onToolCall)
    })

    this.eventSource.addEventListener('tool_result', (event) => {
      this.handleEventData(event, this.options.onToolResult)
    })

    this.eventSource.addEventListener('order', (event) => {
      this.handleEventData(event, this.options.onOrder)
    })

    this.eventSource.addEventListener('product', (event) => {
      this.handleEventData(event, this.options.onProduct)
    })

    this.eventSource.addEventListener('logistics', (event) => {
      this.handleEventData(event, this.options.onLogistics)
    })

    this.eventSource.addEventListener('after_sale', (event) => {
      this.handleEventData(event, this.options.onAfterSale)
    })
  }

  /**
   * 使用fetch实现POST SSE
   */
  private async connectWithFetch(
    url: string,
    headers?: Record<string, string>,
    body?: Record<string, any>
  ): Promise<void> {
    this.abortController = new AbortController()

    try {
      const response = await fetch(url, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Accept': 'text/event-stream',
          ...headers,
        },
        body: JSON.stringify(body),
        signal: this.abortController.signal,
      })

      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`)
      }

      if (!response.body) {
        throw new Error('Response body is null')
      }

      this.options.onOpen?.()

      const reader = response.body.getReader()
      const decoder = new TextDecoder()
      let buffer = ''

      while (true) {
        const { done, value } = await reader.read()
        if (done) break

        buffer += decoder.decode(value, { stream: true })
        const lines = buffer.split('\n')
        buffer = lines.pop() || ''

        let currentEvent = 'message'
        let currentData = ''

        for (const line of lines) {
          if (line.startsWith('event:')) {
            currentEvent = line.slice(6).trim()
          } else if (line.startsWith('data:')) {
            currentData = line.slice(5).trim()
          } else if (line === '' && currentData) {
            this.handleServerSentEvent(currentEvent, currentData)
            currentEvent = 'message'
            currentData = ''
          }
        }
      }

      this.options.onClose?.()
    } catch (error) {
      if ((error as Error).name !== 'AbortError') {
        this.options.onError?.(error as Event)
      }
    }
  }

  /**
   * 处理服务器发送的事件
   */
  private handleServerSentEvent(eventType: string, data: string): void {
    try {
      const parsedData = JSON.parse(data)
      this.handleMessage(parsedData, eventType)
    } catch {
      this.handleMessage(data, eventType)
    }
  }

  /**
   * 处理EventSource事件数据
   */
  private handleEventData(event: MessageEvent, handler?: (data: any) => void): void {
    try {
      const data = JSON.parse(event.data)
      handler?.(data)
    } catch {
      handler?.(event.data)
    }
  }

  /**
   * 处理消息
   */
  private handleMessage(data: any, eventType?: string): void {
    switch (eventType) {
      case 'tool_call':
        this.options.onToolCall?.(data)
        break
      case 'tool_result':
        this.options.onToolResult?.(data)
        break
      case 'order':
        this.options.onOrder?.(data)
        break
      case 'product':
        this.options.onProduct?.(data)
        break
      case 'logistics':
        this.options.onLogistics?.(data)
        break
      case 'after_sale':
        this.options.onAfterSale?.(data)
        break
      default:
        this.options.onMessage?.(data, eventType)
    }
  }

  /**
   * 处理重连
   */
  private handleReconnect(): void {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      this.reconnectAttempts++
      setTimeout(() => {
        this.connect()
      }, this.reconnectDelay * this.reconnectAttempts)
    }
  }

  /**
   * 断开连接
   */
  disconnect(): void {
    if (this.eventSource) {
      this.eventSource.close()
      this.eventSource = null
    }
    if (this.abortController) {
      this.abortController.abort()
      this.abortController = null
    }
    this.options.onClose?.()
  }

  /**
   * 重新连接
   */
  reconnect(): void {
    this.disconnect()
    this.reconnectAttempts = 0
    this.connect()
  }
}

/**
 * 创建SSE客户端的工厂函数
 */
export function createSSEClient(options: SSEOptions): SSEClient {
  return new SSEClient(options)
}

export default SSEClient
