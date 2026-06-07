<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ChatLineRound } from '@element-plus/icons-vue'
import type { Order } from '@/types'

const props = defineProps<{
  order: Order
}>()

const router = useRouter()

const statusMap: Record<string, { text: string; type: any }> = {
  pending_payment: { text: '待付款', type: 'warning' },
  pending_shipment: { text: '待发货', type: 'primary' },
  pending_receipt: { text: '待收货', type: 'success' },
  completed: { text: '已完成', type: 'info' },
  cancelled: { text: '已取消', type: 'info' },
  refunding: { text: '退款中', type: 'danger' },
  refunded: { text: '已退款', type: 'info' },
}

const statusInfo = computed(() => {
  return statusMap[props.order.status] || { text: props.order.status, type: 'info' }
})

const totalQuantity = computed(() => {
  return props.order.items.reduce((sum, item) => sum + item.quantity, 0)
})

const goToDetail = () => {
  router.push(`/order/${props.order.id}`)
}

const goToLogistics = () => {
  router.push(`/logistics/${props.order.id}`)
}

const goToChat = () => {
  router.push('/chat')
}
</script>

<template>
  <div class="order-card">
    <!-- 璁㈠崟澶撮儴 -->
    <div class="order-header">
      <div class="order-info">
        <span class="order-no">璁㈠崟鍙凤細{{ order.orderNo }}</span>
        <span class="order-time">{{ order.createdAt }}</span>
      </div>
      <el-tag :type="statusInfo.type" size="small">{{ statusInfo.text }}</el-tag>
    </div>

    <!-- 鍟嗗搧鍒楄〃 -->
    <div class="order-items">
      <div
        v-for="item in order.items"
        :key="item.id"
        class="order-item"
        @click="goToDetail"
      >
        <img :src="item.productImage" :alt="item.productName" class="item-image" />
        <div class="item-info">
          <div class="item-name">{{ item.productName }}</div>
          <div v-if="item.skuName" class="item-sku">{{ item.skuName }}</div>
          <div class="item-price">楼{{ item.price.toFixed(2) }} 脳 {{ item.quantity }}</div>
        </div>
        <div class="item-total">楼{{ item.totalAmount.toFixed(2) }}</div>
      </div>
    </div>

    <!-- 璁㈠崟搴曢儴 -->
    <div class="order-footer">
      <div class="order-summary"
        >
        鍏?{{ totalQuantity }} 浠跺晢鍝侊紝瀹炰粯
        <span class="pay-amount">楼{{ order.payAmount.toFixed(2) }}</span>
      </div>

      <div class="order-actions"
        >
        <el-button
          v-if="['pending_receipt', 'completed'].includes(order.status)"
          text
          @click="goToLogistics"
        >
          <el-icon><Van /></el-icon>
          鏌ョ湅鐗╂祦
        </el-button>
        <el-button text @click="goToChat"
          >
          <el-icon><ChatLineRound /></el-icon>
          鑱旂郴瀹㈡湇
        </el-button>
        <el-button type="primary" @click="goToDetail"
          >鏌ョ湅璇︽儏</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.order-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  margin-bottom: 16px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #f8f9fa;
  border-bottom: 1px solid #eee;

  .order-info {
    display: flex;
    flex-direction: column;
    gap: 4px;

    .order-no {
      font-size: 14px;
      font-weight: 500;
      color: $text-primary;
    }

    .order-time {
      font-size: 12px;
      color: $text-secondary;
    }
  }
}

.order-items {
  padding: 16px 20px;
}

.order-item {
  display: flex;
  gap: 16px;
  padding: 12px 0;
  cursor: pointer;
  transition: background 0.3s;
  border-radius: 8px;

  &:hover {
    background: #f8f9fa;
  }

  &:first-child {
    padding-top: 0;
  }

  &:last-child {
    padding-bottom: 0;
  }

  .item-image {
    width: 80px;
    height: 80px;
    border-radius: 8px;
    object-fit: cover;
  }

  .item-info {
    flex: 1;

    .item-name {
      font-size: 14px;
      color: $text-primary;
      margin-bottom: 4px;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
    }

    .item-sku {
      font-size: 12px;
      color: $text-secondary;
      margin-bottom: 8px;
    }

    .item-price {
      font-size: 14px;
      color: $text-regular;
    }
  }

  .item-total {
    font-size: 16px;
    font-weight: 500;
    color: $text-primary;
  }
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-top: 1px solid #eee;

  .order-summary {
    font-size: 14px;
    color: $text-regular;

    .pay-amount {
      font-size: 18px;
      font-weight: 600;
      color: $danger-color;
      margin-left: 8px;
    }
  }

  .order-actions {
    display: flex;
    gap: 12px;
  }
}
</style>
