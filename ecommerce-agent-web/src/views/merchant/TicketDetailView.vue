<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, ChatDotRound, Check, Clock, Warning } from '@element-plus/icons-vue'
import { getTicketDetail, updateTicketStatus, replyToTicket } from '@/api/ticket'

interface Ticket {
  id: number
  ticketNo: string
  tenantId: number
  shopId: number
  userId: number
  sessionId: string | null
  source: string
  ticketType: number
  priority: number
  subject: string
  description: string | null
  status: number
  assignedTo: number | null
  assignedAt: string | null
  startedAt: string | null
  resolvedAt: string | null
  closedAt: string | null
  satisfaction: number | null
  satisfactionComment: string | null
  createdAt: string
  updatedAt: string
}

interface Message {
  id: number
  ticketId: number
  senderType: number
  senderId: number | null
  senderName: string | null
  content: string
  contentType: string
  attachments: string | null
  isRead: number
  readAt: string | null
  createdAt: string
}

const route = useRoute()
const router = useRouter()
const ticketId = Number(route.params.id)

const ticket = ref<Ticket | null>(null)
const messages = ref<Message[]>([])
const loading = ref(false)
const replyContent = ref('')
const replying = ref(false)
const messagesEndRef = ref<HTMLElement | null>(null)

const ticketTypeMap: Record<number, string> = {
  1: '咨询',
  2: '投诉',
  3: '售后',
  4: '其他',
}

const priorityMap: Record<number, { label: string; type: string }> = {
  1: { label: '低', type: 'info' },
  2: { label: '中', type: '' },
  3: { label: '高', type: 'warning' },
  4: { label: '紧急', type: 'danger' },
}

const statusMap: Record<number, { label: string; type: string }> = {
  1: { label: '待处理', type: 'danger' },
  2: { label: '处理中', type: 'warning' },
  3: { label: '待回复', type: 'primary' },
  4: { label: '已解决', type: 'success' },
  5: { label: '已关闭', type: 'info' },
}

const sourceMap: Record<string, string> = {
  USER: '用户发起',
  AGENT: 'Agent 转人工',
  SYSTEM: '系统创建',
  RISK: '风控触发',
}

const senderTypeMap: Record<number, string> = {
  1: '用户',
  2: '客服',
  3: '系统',
}

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await getTicketDetail(ticketId)
    if (res.data) {
      const data = res.data.data || res.data
      ticket.value = data.ticket
      messages.value = data.messages || []
      await nextTick()
      scrollToBottom()
    }
  } catch (error) {
    ElMessage.error('获取工单详情失败')
  } finally {
    loading.value = false
  }
}

const scrollToBottom = () => {
  messagesEndRef.value?.scrollIntoView({ behavior: 'smooth' })
}

const handleStatusChange = async (newStatus: number) => {
  const statusLabel = statusMap[newStatus]?.label || '未知'
  try {
    await ElMessageBox.confirm(
      `确认将工单状态变更为"${statusLabel}"？`,
      '变更状态',
      { confirmButtonText: '确认', cancelButtonText: '取消', type: 'warning' }
    )
    await updateTicketStatus(ticketId, newStatus)
    ElMessage.success(`工单已变更为${statusLabel}`)
    fetchDetail()
  } catch (error) {
    // 用户取消
  }
}

const handleReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replying.value = true
  try {
    await replyToTicket(ticketId, replyContent.value, '客服')
    ElMessage.success('回复成功')
    replyContent.value = ''
    fetchDetail()
  } catch (error) {
    ElMessage.error('回复失败')
  } finally {
    replying.value = false
  }
}

const formatTime = (time: string | null) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

const getSenderTypeClass = (senderType: number) => {
  switch (senderType) {
    case 1: return 'user'
    case 2: return 'agent'
    case 3: return 'system'
    default: return ''
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<template>
  <div class="ticket-detail-page" v-loading="loading">
    <!-- 顶部导航 -->
    <div class="page-header">
      <el-button :icon="ArrowLeft" @click="router.push('/merchant/tickets')">返回列表</el-button>
      <h2 v-if="ticket">
        <el-icon><ChatDotRound /></el-icon>
        {{ ticket.subject }}
      </h2>
    </div>

    <div v-if="ticket" class="detail-layout">
      <!-- 左侧：工单信息 -->
      <div class="ticket-sidebar">
        <el-card shadow="never" class="info-card">
          <template #header>
            <span class="card-title">工单信息</span>
          </template>

          <el-descriptions :column="1" size="small" border>
            <el-descriptions-item label="编号">{{ ticket.ticketNo }}</el-descriptions-item>
            <el-descriptions-item label="类型">
              {{ ticketTypeMap[ticket.ticketType] || '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="优先级">
              <el-tag :type="(priorityMap[ticket.priority]?.type as any) || ''" size="small">
                {{ priorityMap[ticket.priority]?.label || '未知' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="来源">
              {{ sourceMap[ticket.source] || ticket.source }}
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="(statusMap[ticket.status]?.type as any) || ''">
                {{ statusMap[ticket.status]?.label || '未知' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="用户ID">{{ ticket.userId }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatTime(ticket.createdAt) }}</el-descriptions-item>
            <el-descriptions-item v-if="ticket.startedAt" label="开始处理">
              {{ formatTime(ticket.startedAt) }}
            </el-descriptions-item>
            <el-descriptions-item v-if="ticket.resolvedAt" label="解决时间">
              {{ formatTime(ticket.resolvedAt) }}
            </el-descriptions-item>
            <el-descriptions-item v-if="ticket.closedAt" label="关闭时间">
              {{ formatTime(ticket.closedAt) }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 描述 -->
        <el-card v-if="ticket.description" shadow="never" class="info-card">
          <template #header>
            <span class="card-title">问题描述</span>
          </template>
          <p class="description-text">{{ ticket.description }}</p>
        </el-card>

        <!-- Agent 摘要 -->
        <el-card shadow="never" class="info-card agent-summary-card">
          <template #header>
            <span class="card-title">Agent 摘要</span>
          </template>
          <div class="summary-content">
            <div class="summary-item">
              <span class="summary-label">来源渠道</span>
              <span class="summary-value">{{ sourceMap[ticket.source] || ticket.source }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">工单类型</span>
              <span class="summary-value">{{ ticketTypeMap[ticket.ticketType] || '未知' }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">消息数量</span>
              <span class="summary-value">{{ messages.length }} 条</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">用户消息</span>
              <span class="summary-value">{{ messages.filter(m => m.senderType === 1).length }} 条</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">客服回复</span>
              <span class="summary-value">{{ messages.filter(m => m.senderType === 2).length }} 条</span>
            </div>
            <div v-if="ticket.startedAt && ticket.createdAt" class="summary-item">
              <span class="summary-label">首次响应</span>
              <span class="summary-value">{{ formatTime(ticket.startedAt) }}</span>
            </div>
          </div>
        </el-card>

        <!-- 状态操作 -->
        <el-card shadow="never" class="info-card">
          <template #header>
            <span class="card-title">状态操作</span>
          </template>
          <div class="status-actions">
            <el-button
              v-if="ticket.status === 1"
              type="warning"
              size="small"
              @click="handleStatusChange(2)"
            >
              开始处理
            </el-button>
            <el-button
              v-if="ticket.status === 2"
              type="success"
              size="small"
              @click="handleStatusChange(4)"
            >
              标记已解决
            </el-button>
            <el-button
              v-if="ticket.status === 3"
              type="success"
              size="small"
              @click="handleStatusChange(4)"
            >
              标记已解决
            </el-button>
            <el-button
              v-if="ticket.status !== 5 && ticket.status !== 4"
              type="info"
              size="small"
              @click="handleStatusChange(5)"
            >
              关闭工单
            </el-button>
            <el-button
              v-if="ticket.status === 5"
              type="warning"
              size="small"
              @click="handleStatusChange(1)"
            >
              重新打开
            </el-button>
            <span v-if="ticket.status === 4 || ticket.status === 5" class="closed-hint">
              工单已{{ ticket.status === 4 ? '解决' : '关闭' }}
            </span>
          </div>
        </el-card>
      </div>

      <!-- 右侧：消息对话 -->
      <div class="message-panel">
        <el-card shadow="never" class="message-card">
          <template #header>
            <span class="card-title">对话记录</span>
            <el-tag size="small" type="info">{{ messages.length }} 条消息</el-tag>
          </template>

          <div class="messages-container">
            <div
              v-for="msg in messages"
              :key="msg.id"
              class="message-item"
              :class="getSenderTypeClass(msg.senderType)"
            >
              <div class="message-header">
                <span class="sender-name">
                  <el-tag
                    v-if="msg.senderType === 3"
                    size="small"
                    type="info"
                  >系统</el-tag>
                  <span v-else>{{ msg.senderName || senderTypeMap[msg.senderType] }}</span>
                </span>
                <span class="message-time">{{ formatTime(msg.createdAt) }}</span>
              </div>
              <div class="message-content">{{ msg.content }}</div>
            </div>

            <div v-if="messages.length === 0" class="empty-messages">
              <el-empty description="暂无消息记录" />
            </div>

            <div ref="messagesEndRef" />
          </div>
        </el-card>

        <!-- 回复区域 -->
        <el-card v-if="ticket.status !== 5" shadow="never" class="reply-card">
          <div class="reply-area">
            <el-input
              v-model="replyContent"
              type="textarea"
              :rows="3"
              placeholder="输入回复内容..."
              @keydown.ctrl.enter="handleReply"
            />
            <div class="reply-footer">
              <span class="reply-hint">Ctrl + Enter 发送</span>
              <el-button
                type="primary"
                :loading="replying"
                @click="handleReply"
              >
                发送回复
              </el-button>
            </div>
          </div>
        </el-card>

        <el-card v-else shadow="never" class="reply-card">
          <div class="closed-notice">
            <el-icon><Warning /></el-icon>
            工单已关闭，如需继续沟通请重新打开工单
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.ticket-detail-page {
  .page-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 24px;

    h2 {
      display: flex;
      align-items: center;
      gap: 8px;
      margin: 0;
      font-size: 20px;
    }
  }

  .detail-layout {
    display: flex;
    gap: 24px;
    align-items: flex-start;
  }

  .ticket-sidebar {
    width: 320px;
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    gap: 16px;

    .info-card {
      .card-title {
        font-weight: 600;
        font-size: 14px;
      }

      .description-text {
        margin: 0;
        color: $text-regular;
        font-size: 14px;
        line-height: 1.6;
        white-space: pre-wrap;
      }

      .status-actions {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        align-items: center;

        .closed-hint {
          color: $text-secondary;
          font-size: 13px;
        }
      }
    }

    .agent-summary-card {
      .summary-content {
        display: flex;
        flex-direction: column;
        gap: 10px;

        .summary-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          font-size: 13px;

          .summary-label {
            color: $text-secondary;
          }

          .summary-value {
            color: $text-primary;
            font-weight: 500;
          }
        }
      }
    }
  }

  .message-panel {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 16px;

    .message-card {
      .card-title {
        font-weight: 600;
        font-size: 14px;
        margin-right: 8px;
      }

      .messages-container {
        max-height: 500px;
        overflow-y: auto;
        padding: 4px 0;
      }

      .message-item {
        margin-bottom: 16px;
        padding: 12px 16px;
        border-radius: 8px;
        background: $bg-base;

        &.user {
          background: #ecf5ff;
          border-left: 3px solid $primary-color;
        }

        &.agent {
          background: #f0f9eb;
          border-left: 3px solid $success-color;
        }

        &.system {
          background: #fdf6ec;
          border-left: 3px solid $warning-color;
          text-align: center;
          padding: 8px 16px;

          .message-header {
            justify-content: center;
          }

          .message-content {
            color: $text-secondary;
            font-size: 13px;
          }
        }

        .message-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 8px;

          .sender-name {
            font-weight: 500;
            font-size: 14px;
            color: $text-primary;
          }

          .message-time {
            font-size: 12px;
            color: $text-secondary;
          }
        }

        .message-content {
          font-size: 14px;
          line-height: 1.6;
          color: $text-primary;
          white-space: pre-wrap;
          word-break: break-word;
        }
      }

      .empty-messages {
        padding: 40px 0;
      }
    }

    .reply-card {
      .reply-area {
        .reply-footer {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-top: 12px;

          .reply-hint {
            font-size: 12px;
            color: $text-secondary;
          }
        }
      }

      .closed-notice {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 8px;
        padding: 16px;
        color: $text-secondary;
        font-size: 14px;
      }
    }
  }
}
</style>
