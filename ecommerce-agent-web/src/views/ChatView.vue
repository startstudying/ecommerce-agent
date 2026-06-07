<script setup lang="ts">
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ChatLineRound,
  Plus,
  Search,
  Delete,
  DeleteFilled,
  Setting,
  User,
  View,
  Promotion,
  Goods,
  Van,
  FirstAidKit,
  Money,
  Compass,
  DocumentChecked,
  Document,
  ShoppingCart,
  ArrowRight,
  Star,
  ChatDotSquare,
} from '@element-plus/icons-vue'
import { useChatStore } from '@/stores/chat'
import { useUserStore } from '@/stores/user'
import { createChatStream } from '@/api/agent'
import { submitFeedback } from '@/api/eval'
import ChatMessage from '@/components/ChatMessage.vue'
import type { ChatRequest } from '@/types'
import type { SSEClient } from '@/utils/sse'

const router = useRouter()
const chatStore = useChatStore()
const userStore = useUserStore()

const inputMessage = ref('')
const searchQuery = ref('')
const showRightPanel = ref(true)
const sseClient = ref<SSEClient | null>(null)

const demoCartItems = ref([
  { id: '1', name: '机械键盘 Keychron K8', price: 498, quantity: 1, image: 'https://via.placeholder.com/60' },
  { id: '2', name: '罗技 MX Master 3S', price: 699, quantity: 1, image: 'https://via.placeholder.com/60' },
])

// Feedback state
const showFeedbackDialog = ref(false)
const currentTraceId = ref('')
const feedbackRating = ref(0)
const feedbackType = ref('')
const feedbackText = ref('')
const submittingFeedback = ref(false)
const completedAssistantId = ref('')
const feedbackedSet = ref(new Set<string>())

const filteredSessions = computed(() => {
  const query = searchQuery.value.trim().toLowerCase()
  if (!query) return chatStore.sessions
  return chatStore.sessions.filter((s) => s.title.toLowerCase().includes(query))
})

const cartTotalPrice = computed(() =>
  demoCartItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
)

const cartTotalCount = computed(() =>
  demoCartItems.value.reduce((sum, item) => sum + item.quantity, 0)
)

function scrollToBottom() {
  nextTick(() => {
    const container = document.querySelector('.chat-messages')
    if (container) {
      container.scrollTop = container.scrollHeight
    }
  })
}

function handleSendMessage(preset?: string) {
  const content = preset || inputMessage.value.trim()
  if (!content) return
  if (chatStore.isStreaming) return

  chatStore.addMessage({ role: 'user', content, type: 'text' })
  inputMessage.value = ''
  scrollToBottom()

  const assistantMessageId = chatStore.addMessage({
    role: 'assistant',
    content: '',
    status: 'streaming',
    type: 'text',
  })
  chatStore.setStreamingMessageId(assistantMessageId)
  chatStore.setStreaming(true)

  const requestData = {
    sessionId: chatStore.currentSessionId || undefined,
    message: content,
  }

  sseClient.value = createChatStream(requestData, {
    onMessage: (chunk: string) => {
      chatStore.appendMessageContent(assistantMessageId, chunk)
      scrollToBottom()
    },
    onToolCall: (toolCall: any) => {
      chatStore.addMessage({
        role: 'tool',
        content: typeof toolCall === 'string' ? toolCall : JSON.stringify(toolCall),
        type: 'tool_call',
        metadata: { toolCall },
      })
      scrollToBottom()
    },
    onToolResult: (result: any) => {
      chatStore.addMessage({
        role: 'tool',
        content: typeof result === 'string' ? result : JSON.stringify(result),
        type: 'tool_result',
        metadata: { result },
      })
      scrollToBottom()
    },
    onOrder: (order: any) => {
      chatStore.addMessage({
        role: 'assistant',
        content: '已为您找到订单信息',
        type: 'card',
        metadata: { order },
      })
      scrollToBottom()
    },
    onProduct: (product: any) => {
      chatStore.addMessage({
        role: 'assistant',
        content: '为您推荐以下商品',
        type: 'card',
        metadata: { product },
      })
      scrollToBottom()
    },
    onLogistics: (logistics: any) => {
      chatStore.addMessage({
        role: 'assistant',
        content: '物流信息如下',
        type: 'card',
        metadata: { logistics },
      })
      scrollToBottom()
    },
    onAfterSale: (afterSale: any) => {
      chatStore.addMessage({
        role: 'assistant',
        content: '售后信息如下',
        type: 'card',
        metadata: { afterSale },
      })
      scrollToBottom()
    },
    onError: (error: any) => {
      const msg = error?.message || '请求失败，请稍后重试'
      ElMessage.error(msg)
      chatStore.updateMessage(assistantMessageId, { status: 'error' })
      chatStore.setStreaming(false)
      // Don't show feedback for failed responses
      if (completedAssistantId.value === assistantMessageId) {
        completedAssistantId.value = ''
      }
    },
    onComplete: (traceId?: string) => {
      chatStore.updateMessage(assistantMessageId, { status: 'sent' })
      chatStore.setStreaming(false)
      chatStore.setStreamingMessageId('')
      // Show feedback prompt for completed responses
      currentTraceId.value = traceId || ''
      completedAssistantId.value = assistantMessageId
    },
  })
}

function handleNewChat() {
  chatStore.createSession()
}

function handleSelectSession(id: string) {
  chatStore.setCurrentSession(id)
}

async function handleDeleteSession(id: string) {
  try {
    await ElMessageBox.confirm('确定要删除该会话吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    chatStore.deleteSession(id)
  } catch {
    // user cancelled
  }
}

async function handleClearCurrentSession() {
  if (!chatStore.hasActiveSession) return
  try {
    await ElMessageBox.confirm('确定要清空当前会话的消息吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    chatStore.clearMessages()
  } catch {
    // user cancelled
  }
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    userStore.logout()
    router.push('/login')
  } catch {
    // user cancelled
  }
}

function formatTime(timestamp: number): string {
  const date = new Date(timestamp)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}

function formatDate(timestamp: number): string {
  const date = new Date(timestamp)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${month}-${day}`
}

const shouldShowFeedback = computed(() => {
  return completedAssistantId.value && !feedbackedSet.value.has(completedAssistantId.value)
})

function handleQuickFeedback(rating: number) {
  const traceId = currentTraceId.value || completedAssistantId.value
  if (!traceId) return

  submitFeedback({
    traceId,
    rating,
    feedbackType: rating >= 4 ? 'HELPFULNESS' : 'OTHER',
  }).then(() => {
    feedbackedSet.value.add(completedAssistantId.value)
    completedAssistantId.value = ''
    ElMessage.success('感谢您的反馈！')
  }).catch(() => {
    ElMessage.error('反馈提交失败，请稍后重试')
  })
}

function openFeedbackDialog() {
  feedbackRating.value = 0
  feedbackType.value = ''
  feedbackText.value = ''
  showFeedbackDialog.value = true
}

function dismissFeedback() {
  feedbackedSet.value.add(completedAssistantId.value)
  completedAssistantId.value = ''
}

async function handleSubmitFeedback() {
  if (!feedbackRating.value) {
    ElMessage.warning('请选择评分')
    return
  }
  const traceId = currentTraceId.value || completedAssistantId.value
  if (!traceId) return

  submittingFeedback.value = true
  try {
    await submitFeedback({
      traceId,
      rating: feedbackRating.value,
      feedbackType: feedbackType.value || 'OTHER',
      feedbackText: feedbackText.value || undefined,
    })
    feedbackedSet.value.add(completedAssistantId.value)
    completedAssistantId.value = ''
    showFeedbackDialog.value = false
    ElMessage.success('感谢您的反馈！')
  } catch {
    ElMessage.error('反馈提交失败，请稍后重试')
  } finally {
    submittingFeedback.value = false
  }
}

onMounted(() => {
  chatStore.loadSessions()
  if (chatStore.sessions.length === 0) {
    chatStore.createSession()
  }
})

watch(
  () => chatStore.currentSessionId,
  () => {
    scrollToBottom()
  }
)
</script>

<template>
  <div class="chat-view">
    <!-- Left Sidebar -->
    <aside class="chat-sidebar">
      <div class="sidebar-header">
        <div class="logo">
          <el-icon :size="24"><ChatLineRound /></el-icon>
          <span>智能助手</span>
        </div>
      </div>

      <div class="sidebar-search">
        <el-input
          v-model="searchQuery"
          placeholder="搜索对话..."
          :prefix-icon="Search"
          clearable
        />
      </div>

      <div class="sidebar-new-chat">
        <el-button type="primary" class="new-chat-btn" @click="handleNewChat">
          <el-icon><Plus /></el-icon>
          <span>新对话</span>
        </el-button>
      </div>

      <div class="sidebar-session-list">
        <div
          v-for="session in filteredSessions"
          :key="session.id"
          class="session-item"
          :class="{ active: session.id === chatStore.currentSessionId }"
          @click="handleSelectSession(session.id)"
        >
          <div class="session-info">
            <div class="session-title">{{ session.title || '新对话' }}</div>
            <div class="session-time">{{ formatTime(session.updatedAt) }}</div>
          </div>
          <el-icon class="session-delete" @click.stop="handleDeleteSession(session.id)">
            <Delete />
          </el-icon>
        </div>

        <div v-if="filteredSessions.length === 0" class="session-empty">
          <el-icon :size="32"><Document /></el-icon>
          <span>暂无对话记录</span>
        </div>
      </div>

      <div class="sidebar-footer">
        <div class="user-info">
          <el-icon><User /></el-icon>
          <span class="user-name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '用户' }}</span>
        </div>
        <el-icon class="logout-icon" @click="handleLogout"><Setting /></el-icon>
      </div>
    </aside>

    <!-- Center Chat Area -->
    <main class="chat-main">
      <header class="chat-header">
        <div class="header-title">
          <span>{{ chatStore.currentSession?.title || '新对话' }}</span>
        </div>
        <div class="header-actions">
          <el-button
            v-if="chatStore.hasActiveSession"
            type="danger"
            link
            @click="handleClearCurrentSession"
          >
            <el-icon><DeleteFilled /></el-icon>
            <span>清空</span>
          </el-button>
          <el-button link @click="showRightPanel = !showRightPanel">
            <el-icon><View /></el-icon>
            <span>{{ showRightPanel ? '隐藏' : '显示' }}面板</span>
          </el-button>
        </div>
      </header>

      <div class="chat-messages">
        <template v-if="chatStore.currentMessages.length > 0">
          <ChatMessage
            v-for="msg in chatStore.currentMessages"
            :key="msg.id"
            :message="msg"
          />

          <!-- Feedback bar after AI response -->
          <div v-if="shouldShowFeedback" class="feedback-bar">
            <div class="feedback-bar-content">
              <span class="feedback-question">这个回答有帮助吗？</span>
              <div class="feedback-actions">
                <el-button link size="small" class="feedback-btn feedback-btn-up" @click="handleQuickFeedback(5)">
                  <el-icon><Star /></el-icon>
                  <span>有用</span>
                </el-button>
                <el-button link size="small" class="feedback-btn feedback-btn-down" @click="handleQuickFeedback(1)">
                  <el-icon><ChatDotSquare /></el-icon>
                  <span>没用</span>
                </el-button>
                <el-button link size="small" class="feedback-btn feedback-btn-detail" @click="openFeedbackDialog">
                  详细反馈
                </el-button>
                <el-button link size="small" class="feedback-btn feedback-btn-dismiss" @click="dismissFeedback">
                  <span>忽略</span>
                </el-button>
              </div>
            </div>
          </div>
        </template>

        <div v-else class="messages-empty">
          <div class="welcome-content">
            <div class="welcome-icon"><el-icon :size="36"><ChatLineRound /></el-icon></div>
            <h2>欢迎使用智能电商助手</h2>
            <p>我可以帮您查询订单、推荐商品、跟踪物流、处理售后等</p>
            <div class="quick-actions">
              <el-button class="quick-action-chip" @click="handleSendMessage('查询订单')">
                <el-icon><DocumentChecked /></el-icon>
                <span>查询订单</span>
              </el-button>
              <el-button class="quick-action-chip" @click="handleSendMessage('推荐商品')">
                <el-icon><Goods /></el-icon>
                <span>推荐商品</span>
              </el-button>
              <el-button class="quick-action-chip" @click="handleSendMessage('物流跟踪')">
                <el-icon><Van /></el-icon>
                <span>物流跟踪</span>
              </el-button>
              <el-button class="quick-action-chip" @click="handleSendMessage('售后服务')">
                <el-icon><FirstAidKit /></el-icon>
                <span>售后服务</span>
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div class="chat-input-area">
        <div class="input-wrapper">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="3"
            placeholder="请输入您的问题..."
            :disabled="chatStore.isStreaming"
            @keydown.enter.prevent="handleSendMessage()"
          />
          <el-button
            type="primary"
            class="send-btn"
            :disabled="!inputMessage.trim() || chatStore.isStreaming"
            @click="handleSendMessage()"
          >
            <el-icon><Promotion /></el-icon>
            <span>发送</span>
          </el-button>
        </div>
      </div>
    </main>

    <!-- Right Panel -->
    <aside v-if="showRightPanel" class="chat-right-panel">
      <div class="panel-section session-info-section">
        <h3 class="panel-title">会话信息</h3>
        <div class="info-item">
          <span class="info-label">标题</span>
          <span class="info-value">{{ chatStore.currentSession?.title || '新对话' }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">消息数</span>
          <span class="info-value">{{ chatStore.currentMessages.length }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">创建时间</span>
          <span class="info-value">{{ formatDate(chatStore.currentSession?.createdAt || Date.now()) }}</span>
        </div>
      </div>

      <div class="panel-section quick-functions-section">
        <h3 class="panel-title">快捷功能</h3>
        <div class="functions-grid">
          <div class="function-card" @click="handleSendMessage('商品查询')">
            <div class="function-icon icon-blue">
              <el-icon><Goods /></el-icon>
            </div>
            <span>商品查询</span>
          </div>
          <div class="function-card" @click="handleSendMessage('订单管理')">
            <div class="function-icon icon-green">
              <el-icon><DocumentChecked /></el-icon>
            </div>
            <span>订单管理</span>
          </div>
          <div class="function-card" @click="handleSendMessage('物流跟踪')">
            <div class="function-icon icon-orange">
              <el-icon><Van /></el-icon>
            </div>
            <span>物流跟踪</span>
          </div>
          <div class="function-card" @click="handleSendMessage('售后服务')">
            <div class="function-icon icon-purple">
              <el-icon><FirstAidKit /></el-icon>
            </div>
            <span>售后服务</span>
          </div>
          <div class="function-card" @click="handleSendMessage('价格分析')">
            <div class="function-icon icon-blue">
              <el-icon><Money /></el-icon>
            </div>
            <span>价格分析</span>
          </div>
          <div class="function-card" @click="handleSendMessage('智能推荐')">
            <div class="function-icon icon-green">
              <el-icon><Compass /></el-icon>
            </div>
            <span>智能推荐</span>
          </div>
        </div>
      </div>

      <div class="panel-section cart-section">
        <h3 class="panel-title">
          <el-icon><ShoppingCart /></el-icon>
          <span>演示购物车</span>
        </h3>
        <div class="cart-items">
          <div
            v-for="item in demoCartItems"
            :key="item.id"
            class="cart-item"
          >
            <img :src="item.image" :alt="item.name" class="cart-item-image" />
            <div class="cart-item-info">
              <div class="cart-item-name">{{ item.name }}</div>
              <div class="cart-item-price">¥{{ item.price }}</div>
            </div>
            <div class="cart-item-quantity">
              <el-button link size="small" :disabled="item.quantity <= 1" @click="item.quantity--">-</el-button>
              <span>{{ item.quantity }}</span>
              <el-button link size="small" @click="item.quantity++">+</el-button>
            </div>
          </div>
        </div>
        <div class="cart-summary">
          <div class="cart-total">
            <span>共 {{ cartTotalCount }} 件</span>
            <span class="total-price">合计: ¥{{ cartTotalPrice }}</span>
          </div>
          <el-button type="primary" class="checkout-btn">
            <span>去结算</span>
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </div>
    </aside>

    <!-- Feedback Dialog -->
    <el-dialog
      v-model="showFeedbackDialog"
      title="反馈评价"
      width="420px"
      append-to-body
      :close-on-click-modal="false"
    >
      <div class="feedback-form">
        <div class="form-item">
          <label class="form-label">评分</label>
          <el-rate v-model="feedbackRating" :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
        </div>
        <div class="form-item">
          <label class="form-label">反馈类型</label>
          <el-select v-model="feedbackType" placeholder="选择反馈类型（可选）" clearable style="width: 100%">
            <el-option label="准确性" value="ACCURACY" />
            <el-option label="有用性" value="HELPFULNESS" />
            <el-option label="安全性" value="SAFETY" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </div>
        <div class="form-item">
          <label class="form-label">补充说明</label>
          <el-input
            v-model="feedbackText"
            type="textarea"
            :rows="3"
            placeholder="请描述您的反馈（可选）"
            maxlength="500"
            show-word-limit
          />
        </div>
      </div>
      <template #footer>
        <el-button @click="showFeedbackDialog = false">取消</el-button>
        <el-button type="primary" :disabled="!feedbackRating || submittingFeedback" :loading="submittingFeedback" @click="handleSubmitFeedback">
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
// Modern ChatGPT-inspired palette
$sidebar-bg: #171717;
$sidebar-text: #ececec;
$sidebar-text-secondary: #8e8e8e;
$sidebar-hover: #212121;
$sidebar-active: #2a2a2a;
$primary-color: #10a37f;
$accent-light: #1a7f64;
$accent-hover: #0d8c6d;
$danger-color: #ef4444;
$border-color: #e5e5e5;
$right-panel-bg: #fafafa;
$card-bg: #ffffff;
$text-primary: #1a1a1a;
$text-secondary: #6b6b6b;
$text-placeholder: #b0b0b0;
$transition-fast: 0.15s ease;
$transition-base: 0.2s cubic-bezier(0.4, 0, 0.2, 1);

.chat-view {
  display: flex;
  height: 100vh;
  overflow: hidden;
  font-family: 'Söhne', 'Segoe UI', -apple-system, BlinkMacSystemFont, sans-serif;
}

.chat-sidebar {
  width: 260px;
  background: $sidebar-bg;
  color: $sidebar-text;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;

  .sidebar-header {
    padding: 12px;

    .logo {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 16px;
      font-weight: 600;
      color: $sidebar-text;
    }
  }

  .sidebar-search {
    padding: 0 12px 8px;

    :deep(.el-input__wrapper) {
      background-color: $sidebar-hover;
      box-shadow: none;
      border-radius: 8px;
      height: 36px;
    }

    :deep(.el-input__inner) {
      color: $sidebar-text;
      font-size: 13px;

      &::placeholder {
        color: $sidebar-text-secondary;
      }
    }

    :deep(.el-input__icon) {
      color: $sidebar-text-secondary;
    }
  }

  .sidebar-new-chat {
    padding: 0 12px 12px;

    .new-chat-btn {
      width: 100%;
      height: 40px;
      border-radius: 8px;
      font-weight: 500;
      font-size: 14px;
      background: transparent;
      border: 1px solid #555;
      color: $sidebar-text;
      transition: all $transition-fast;

      &:hover {
        background: $sidebar-hover;
        border-color: $text-regular;
      }
    }
  }

  .sidebar-session-list {
    flex: 1;
    overflow-y: auto;
    padding: 0 8px;

    .session-item {
      display: flex;
      align-items: center;
      padding: 10px 12px;
      margin-bottom: 2px;
      border-radius: 8px;
      cursor: pointer;
      transition: background-color $transition-fast;

      &:hover {
        background-color: $sidebar-hover;

        .session-delete {
          opacity: 1;
        }
      }

      &.active {
        background-color: $sidebar-active;
      }

      .session-info {
        flex: 1;
        min-width: 0;

        .session-title {
          font-size: 13px;
          font-weight: 400;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          color: $sidebar-text;
        }

        .session-time {
          font-size: 11px;
          color: $sidebar-text-secondary;
          margin-top: 2px;
        }
      }

      .session-delete {
        opacity: 0;
        padding: 4px;
        color: $sidebar-text-secondary;
        transition: all $transition-fast;
        border-radius: 4px;

        &:hover {
          color: $danger-color;
        }
      }
    }

    .session-empty {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 40px 16px;
      color: $sidebar-text-secondary;
      gap: 8px;

      span { font-size: 13px; }
    }
  }

  .sidebar-footer {
    padding: 12px;
    border-top: 1px solid #2a2a2a;
    display: flex;
    align-items: center;
    justify-content: space-between;

    .user-info {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 13px;

      .el-icon {
        width: 32px;
        height: 32px;
        border-radius: 50%;
        background: linear-gradient(135deg, #6366f1, #a78bfa);
        display: flex;
        align-items: center;
        justify-content: center;
        color: white;
        font-size: 14px;
      }

      .user-name {
        max-width: 140px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }

    .logout-icon {
      cursor: pointer;
      padding: 6px;
      border-radius: 6px;
      transition: all $transition-fast;
      color: $sidebar-text-secondary;

      &:hover {
        background-color: $sidebar-hover;
        color: $sidebar-text;
      }
    }
  }
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  background-color: #ffffff;

  .chat-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px 16px;
    border-bottom: 1px solid $border-color;
    flex-shrink: 0;
    min-height: 48px;

    .header-title {
      font-size: 15px;
      font-weight: 600;
      color: $text-primary;
    }

    .header-actions {
      display: flex;
      align-items: center;
      gap: 4px;

      :deep(.el-button) {
        font-size: 13px;
        border-radius: 6px;
        padding: 6px 10px;
        color: $text-secondary;
      }
    }
  }

  .chat-messages {
    flex: 1;
    overflow-y: auto;
    padding: 20px 0;

    .messages-empty {
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;

      .welcome-content {
        text-align: center;
        animation: fadeIn 0.5s ease;

        .welcome-icon {
          width: 64px;
          height: 64px;
          border-radius: 50%;
          background: linear-gradient(135deg, #10a37f, #1a7f64);
          color: white;
          display: inline-flex;
          align-items: center;
          justify-content: center;
          margin-bottom: 20px;
          font-size: 28px;
        }

        h2 {
          font-size: 22px;
          font-weight: 600;
          color: $text-primary;
          margin: 0 0 8px;
        }

        p {
          font-size: 14px;
          color: $text-secondary;
          margin: 0 0 28px;
          line-height: 1.5;
        }

        .quick-actions {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 8px;
          max-width: 420px;
          margin: 0 auto;

          .quick-action-chip {
            display: flex;
            align-items: center;
            gap: 8px;
            padding: 12px 16px;
            border: 1px solid $border-color;
            border-radius: 8px;
            background-color: #fff;
            color: $text-primary;
            font-size: 13px;
            font-weight: 400;
            cursor: pointer;
            transition: all $transition-fast;
            justify-content: flex-start;

            &:hover {
              background-color: #f5f5f5;
              border-color: #ccc;
            }

            .el-icon {
              font-size: 16px;
              color: $text-secondary;
            }
          }
        }
      }
    }
  }

  .chat-input-area {
    padding: 0 0 24px;
    flex-shrink: 0;
    max-width: 768px;
    width: 100%;
    margin: 0 auto;
    padding-left: 20px;
    padding-right: 20px;

    .input-wrapper {
      display: flex;
      align-items: flex-end;
      gap: 8px;
      background-color: #f4f4f4;
      border-radius: 24px;
      padding: 10px 12px 10px 18px;
      border: 1px solid transparent;
      transition: all $transition-fast;

      &:focus-within {
        background-color: #fff;
        border-color: #d9d9d9;
        box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.08);
      }

      :deep(.el-textarea__inner) {
        background: none;
        border: none;
        box-shadow: none;
        resize: none;
        font-size: 14px;
        line-height: 1.5;
        color: $text-primary;
        max-height: 120px;
        min-height: 20px;
        font-family: inherit;
        padding: 4px 0;

        &::placeholder {
          color: $text-placeholder;
        }
      }

      .send-btn {
        flex-shrink: 0;
        width: 32px;
        height: 32px;
        padding: 0;
        border-radius: 50%;
        background: $primary-color;
        border: none;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all $transition-fast;

        &:hover:not(:disabled) {
          background: $accent-hover;
        }

        &:disabled {
          opacity: 0.3;
          background: $text-placeholder;
        }

        .el-icon {
          font-size: 16px;
          color: white;
        }

        span { display: none; }
      }
    }
  }
}

.chat-right-panel {
  width: 300px;
  background-color: $right-panel-bg;
  border-left: 1px solid $border-color;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  overflow-y: auto;
  padding: 16px;
  gap: 12px;

  .panel-section {
    background-color: $card-bg;
    border-radius: 12px;
    padding: 16px;
    border: 1px solid #f0f0f0;

    .panel-title {
      font-size: 12px;
      font-weight: 600;
      color: $text-secondary;
      margin-bottom: 12px;
      display: flex;
      align-items: center;
      gap: 6px;
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }

    .info-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 6px 0;
      font-size: 13px;
      border-bottom: 1px solid #f5f5f5;

      &:last-child { border-bottom: none; }

      .info-label { color: $text-secondary; }

      .info-value {
        color: $text-primary;
        font-weight: 500;
      }
    }

    .functions-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 8px;

      .function-card {
        background-color: #f9f9f9;
        border-radius: 10px;
        padding: 14px 8px;
        text-align: center;
        cursor: pointer;
        transition: all $transition-fast;
        border: 1px solid transparent;

        &:hover {
          background-color: #f0f0f0;
        }

        .function-icon {
          width: 36px;
          height: 36px;
          border-radius: 10px;
          display: flex;
          align-items: center;
          justify-content: center;
          margin: 0 auto 6px;
          font-size: 16px;

          &.icon-blue {
            background: rgba(59, 130, 246, 0.1);
            color: #3b82f6;
          }
          &.icon-green {
            background: rgba(34, 197, 94, 0.1);
            color: #22c55e;
          }
          &.icon-orange {
            background: rgba(245, 158, 11, 0.1);
            color: #f59e0b;
          }
          &.icon-purple {
            background: rgba(139, 92, 246, 0.1);
            color: #8b5cf6;
          }
        }

        span {
          font-size: 12px;
          color: $text-secondary;
          font-weight: 500;
        }
      }
    }

    .cart-items {
      display: flex;
      flex-direction: column;
      gap: 8px;
      margin-bottom: 12px;

      .cart-item {
        display: flex;
        align-items: center;
        gap: 10px;
        padding: 8px;
        background-color: #f9f9f9;
        border-radius: 8px;

        .cart-item-image {
          width: 40px;
          height: 40px;
          border-radius: 6px;
          object-fit: cover;
          background-color: #eee;
          flex-shrink: 0;
        }

        .cart-item-info {
          flex: 1;
          min-width: 0;

          .cart-item-name {
            font-size: 12px;
            color: $text-primary;
            font-weight: 500;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
          }

          .cart-item-price {
            font-size: 12px;
            color: $primary-color;
            font-weight: 600;
            margin-top: 2px;
          }
        }

        .cart-item-quantity {
          display: flex;
          align-items: center;
          gap: 6px;
          font-size: 12px;
          font-weight: 600;
          color: $text-primary;
        }
      }
    }

    .cart-summary {
      .cart-total {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 10px 0;
        border-top: 1px solid #f0f0f0;
        margin-bottom: 10px;
        font-size: 13px;

        .total-price {
          font-size: 15px;
          font-weight: 700;
          color: $text-primary;
        }
      }

      .checkout-btn {
        width: 100%;
        height: 36px;
        border-radius: 8px;
        font-weight: 500;
        background: $primary-color;
        border: none;
      }
    }
  }
}

.feedback-bar {
  padding: 0 20px 12px;
  max-width: 768px;
  margin: 0 auto;
  width: 100%;
  animation: fadeIn 0.3s ease;

  .feedback-bar-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    padding: 8px 12px;
    background: #f5f5f5;
    border-radius: 8px;

    .feedback-question {
      font-size: 13px;
      color: $text-secondary;
      white-space: nowrap;
    }

    .feedback-actions {
      display: flex;
      align-items: center;
      gap: 2px;

      .feedback-btn {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 12px;
        color: $text-secondary;
        padding: 4px 8px;
        border-radius: 6px;
        transition: all $transition-fast;

        &:hover {
          background-color: rgba(0, 0, 0, 0.05);
          color: $text-primary;
        }
      }

      .feedback-btn-up:hover {
        color: #22c55e;
      }

      .feedback-btn-down:hover {
        color: #f59e0b;
      }

      .feedback-btn-dismiss {
        color: $text-placeholder;
        &:hover {
          color: $text-secondary;
          background-color: rgba(0, 0, 0, 0.04);
        }
      }
    }
  }
}

.feedback-form {
  display: flex;
  flex-direction: column;
  gap: 20px;

  .form-item {
    display: flex;
    flex-direction: column;
    gap: 8px;

    .form-label {
      font-size: 14px;
      font-weight: 500;
      color: $text-primary;
    }
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(6px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 1199px) {
  .chat-right-panel {
    display: none;
  }
}

@media (max-width: 767px) {
  .chat-sidebar {
    display: none;
  }
}
</style>
