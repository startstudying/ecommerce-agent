<script setup lang="ts">
import { computed } from 'vue'
import { UserFilled, ChatDotRound, Tools } from '@element-plus/icons-vue'
import type { ChatMessage } from '@/stores/chat'
import ProductCard from './ProductCard.vue'
import OrderCard from './OrderCard.vue'
import LogisticsCard from './LogisticsCard.vue'

const props = defineProps<{
  message: ChatMessage
}>()

const isUser = computed(() => props.message.role === 'user')
const isAssistant = computed(() => props.message.role === 'assistant')
const isTool = computed(() => props.message.role === 'tool')

const messageClass = computed(() => ({
  'message-user': isUser.value,
  'message-assistant': isAssistant.value,
  'message-tool': isTool.value,
}))

const messageIcon = computed(() => {
  if (isUser.value) return UserFilled
  if (isTool.value) return Tools
  return ChatDotRound
})

// 检查是否为卡片消息
const isCardMessage = computed(() => {
  return props.message.type === 'card' && props.message.metadata
})

// 获取卡片组件
const cardComponent = computed(() => {
  if (props.message.metadata?.product) return ProductCard
  if (props.message.metadata?.order) return OrderCard
  if (props.message.metadata?.logistics) return LogisticsCard
  return null
})
</script>

<template>
  <div class="chat-message" :class="messageClass"
    >
    <div class="message-avatar">
      <div class="avatar-icon" :class="props.message.role"
        >
        <el-icon>
          <component :is="messageIcon" />
        </el-icon>
      </div>
    </div>

    <div class="message-content">
      <div class="message-header"
        >
        <span class="sender-name">
          {{ isUser ? '我' : isTool ? '工具' : '智能助手' }}
        </span>
        <span class="message-time">
          {{ new Date(message.timestamp).toLocaleTimeString() }}
        </span>
      </div>

      <!-- 普通文本消息 -->
      <div v-if="!isCardMessage" class="message-body"
        >
        <div class="message-text" v-html="message.content"
          >
        </div>
        <div v-if="message.status === 'streaming'" class="typing-indicator"
          >
          <span></span>
          <span></span>
          <span></span>
        </div>
      </div>

      <!-- 工具调用消息 -->
      <div v-else-if="message.type === 'tool_call'" class="message-body tool-call"
        >
        <el-alert
          :title="`正在调用: ${message.metadata?.toolName}`"
          type="info"
          :closable="false"
        >
          <template #default>
            <pre class="tool-params">{{ JSON.stringify(message.metadata?.toolParams, null, 2) }}</pre>
          </template>
        </el-alert>
      </div>

      <!-- 工具结果消息 -->
      <div v-else-if="message.type === 'tool_result'" class="message-body tool-result"
        >
        <el-alert
          :title="message.metadata?.success ? '工具调用成功' : '工具调用失败'"
          :type="message.metadata?.success ? 'success' : 'error'"
          :closable="false"
        />
      </div>

      <!-- 卡片消息 -->
      <div v-else-if="isCardMessage" class="message-body card-message"
        >
        <p class="card-intro">{{ message.content }}</p>
        <component
          :is="cardComponent"
          v-if="cardComponent"
          :product="message.metadata?.product"
          :order="message.metadata?.order"
          :logistics="message.metadata?.logistics"
          :order-id="message.metadata?.orderId"
        />
        <div v-else class="unknown-card">
          <pre>{{ JSON.stringify(message.metadata, null, 2) }}</pre>
        </div>
      </div>

      <!-- 图片消息 -->
      <div v-else-if="message.type === 'image'" class="message-body image-message"
        >
        <img :src="message.metadata?.imageUrl" alt="图片" />
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.chat-message {
  display: flex;
  gap: 12px;
  padding: 16px;

  &.message-user {
    flex-direction: row-reverse;

    .message-content {
      align-items: flex-end;
    }

    .message-header {
      flex-direction: row-reverse;
    }

    .message-body {
      background: $primary-color;
      color: #fff;
      border-radius: 12px 12px 4px 12px;
    }
  }

  &.message-assistant {
    .message-body {
      background: #f5f5f5;
      color: $text-primary;
      border-radius: 4px 12px 12px 12px;
    }
  }

  &.message-tool {
    .avatar-icon {
      background: $primary-color !important;
    }
  }
}

.message-avatar {
  .avatar-icon {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
    color: #fff;

    &.user {
      background: $primary-color;
    }

    &.assistant {
      background: $primary-color;
    }

    &.tool {
      background: $primary-color;
    }
  }
}

.message-content {
  display: flex;
  flex-direction: column;
  max-width: 70%;
}

.message-header {
  display: flex;
  gap: 8px;
  margin-bottom: 4px;
  font-size: 12px;
  color: $text-secondary;

  .sender-name {
    font-weight: 500;
  }
}

.message-body {
  padding: 12px 16px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;

  .message-text {
    white-space: pre-wrap;
  }
}

.typing-indicator {
  display: flex;
  gap: 4px;
  margin-top: 8px;
  padding: 4px 0;

  span {
    width: 8px;
    height: 8px;
    background: currentColor;
    border-radius: 50%;
    animation: bounce 1.4s ease-in-out infinite both;
    opacity: 0.6;

    &:nth-child(1) {
      animation-delay: -0.32s;
    }

    &:nth-child(2) {
      animation-delay: -0.16s;
    }
  }
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0.8);
  }
  40% {
    transform: scale(1.2);
  }
}

.tool-call,
.tool-result {
  background: transparent !important;
  padding: 0 !important;

  .tool-params {
    margin: 8px 0 0;
    padding: 8px;
    background: #f5f5f5;
    border-radius: 4px;
    font-size: 12px;
    overflow-x: auto;
  }
}

.card-message {
  background: transparent !important;
  padding: 0 !important;

  .card-intro {
    margin: 0 0 12px;
    color: $text-regular;
  }
}

.image-message {
  padding: 0 !important;
  background: transparent !important;

  img {
    max-width: 100%;
    max-height: 300px;
    border-radius: 8px;
    cursor: pointer;
  }
}

.unknown-card {
  background: #f5f5f5;
  padding: 16px;
  border-radius: 8px;

  pre {
    margin: 0;
    font-size: 12px;
    overflow-x: auto;
  }
}
</style>
