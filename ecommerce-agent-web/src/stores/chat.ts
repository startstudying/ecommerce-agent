import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export interface ChatMessage {
  id: string
  role: 'user' | 'assistant' | 'system' | 'tool'
  content: string
  timestamp: number
  type?: 'text' | 'image' | 'card' | 'tool_call' | 'tool_result'
  metadata?: Record<string, any>
  status?: 'sending' | 'sent' | 'error' | 'streaming'
}

export interface ChatSession {
  id: string
  title: string
  messages: ChatMessage[]
  createdAt: number
  updatedAt: number
}

export const useChatStore = defineStore('chat', () => {
  // State
  const sessions = ref<ChatSession[]>([])
  const currentSessionId = ref<string>('')
  const isStreaming = ref(false)
  const streamingMessageId = ref<string>('')

  // Getters
  const currentSession = computed(() => {
    return sessions.value.find(s => s.id === currentSessionId.value) || null
  })

  const currentMessages = computed(() => {
    return currentSession.value?.messages || []
  })

  const hasActiveSession = computed(() => !!currentSessionId.value)

  // Actions
  const createSession = (title = '新对话') => {
    const session: ChatSession = {
      id: Date.now().toString(),
      title,
      messages: [],
      createdAt: Date.now(),
      updatedAt: Date.now(),
    }
    sessions.value.unshift(session)
    currentSessionId.value = session.id
    saveSessions()
    return session.id
  }

  const setCurrentSession = (sessionId: string) => {
    currentSessionId.value = sessionId
  }

  const deleteSession = (sessionId: string) => {
    const index = sessions.value.findIndex(s => s.id === sessionId)
    if (index > -1) {
      sessions.value.splice(index, 1)
      if (currentSessionId.value === sessionId) {
        currentSessionId.value = sessions.value[0]?.id || ''
      }
      saveSessions()
    }
  }

  const addMessage = (message: Omit<ChatMessage, 'id' | 'timestamp'>) => {
    if (!currentSessionId.value) {
      createSession()
    }

    const session = sessions.value.find(s => s.id === currentSessionId.value)
    if (session) {
      const newMessage: ChatMessage = {
        ...message,
        id: Date.now().toString() + Math.random().toString(36).substr(2, 9),
        timestamp: Date.now(),
      }
      session.messages.push(newMessage)
      session.updatedAt = Date.now()

      // 更新会话标题（如果是第一条用户消息）
      if (message.role === 'user' && session.messages.filter(m => m.role === 'user').length === 1) {
        session.title = message.content.slice(0, 20) + (message.content.length > 20 ? '...' : '')
      }

      saveSessions()
      return newMessage.id
    }
    return ''
  }

  const updateMessage = (messageId: string, updates: Partial<ChatMessage>) => {
    const session = sessions.value.find(s => s.id === currentSessionId.value)
    if (session) {
      const message = session.messages.find(m => m.id === messageId)
      if (message) {
        Object.assign(message, updates)
        saveSessions()
      }
    }
  }

  const appendMessageContent = (messageId: string, content: string) => {
    const session = sessions.value.find(s => s.id === currentSessionId.value)
    if (session) {
      const message = session.messages.find(m => m.id === messageId)
      if (message) {
        message.content += content
        session.updatedAt = Date.now()
        saveSessions()
      }
    }
  }

  const clearMessages = () => {
    const session = sessions.value.find(s => s.id === currentSessionId.value)
    if (session) {
      session.messages = []
      saveSessions()
    }
  }

  const setStreaming = (streaming: boolean) => {
    isStreaming.value = streaming
  }

  const setStreamingMessageId = (id: string) => {
    streamingMessageId.value = id
  }

  // 本地存储
  const saveSessions = () => {
    localStorage.setItem('chat_sessions', JSON.stringify(sessions.value))
  }

  const loadSessions = () => {
    const saved = localStorage.getItem('chat_sessions')
    if (saved) {
      try {
        sessions.value = JSON.parse(saved)
      } catch {
        sessions.value = []
      }
    }
  }

  return {
    // State
    sessions,
    currentSessionId,
    isStreaming,
    streamingMessageId,
    // Getters
    currentSession,
    currentMessages,
    hasActiveSession,
    // Actions
    createSession,
    setCurrentSession,
    deleteSession,
    addMessage,
    updateMessage,
    appendMessageContent,
    clearMessages,
    setStreaming,
    setStreamingMessageId,
    loadSessions,
  }
})
