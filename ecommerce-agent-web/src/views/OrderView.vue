<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  CopyDocument,
  Van,
  Service,
  ChatLineRound,
} from '@element-plus/icons-vue'
import { getOrderDetail, cancelOrder, confirmReceipt } from '@/api/order'
import type { Order } from '@/types'

const route = useRoute()
const router = useRouter()
const orderId = route.params.id as string

const order = ref<Order | null>(null)
const loading = ref(false)

const statusMap: Record<string, { text: string; type: string; color: string }> = {
  pending_payment: { text: '待付款', type: 'warning', color: '#e6a23c' },
  pending_shipment: { text: '待发货', type: 'primary', color: '#409eff' },
  pending_receipt: { text: '待收货', type: 'success', color: '#67c23a' },
  completed: { text: '已完成', type: 'info', color: '#909399' },
  cancelled: { text: '已取消', type: 'info', color: '#909399' },
  refunding: { text: '退款中', type: 'danger', color: '#f56c6c' },
  refunded: { text: '已退款', type: 'info', color: '#909399' },
}

const fetchOrderDetail = async () => {
  loading.value = true
  try {
    const res: any = await getOrderDetail(orderId)
    order.value = res.data
  } catch (error) {
    ElMessage.error('获取订单详情失败')
  } finally {
    loading.value = false
  }
}

const handleCancelOrder = async () => {
  try {
    await cancelOrder(orderId)
    ElMessage.success('订单已取消')
    fetchOrderDetail()
  } catch (error) {
    ElMessage.error('取消订单失败')
  }
}

const handleConfirmReceipt = async () => {
  try {
    await confirmReceipt(orderId)
    ElMessage.success('确认收货成功')
    fetchOrderDetail()
  } catch (error) {
    ElMessage.error('确认收货失败')
  }
}

const copyOrderNo = () => {
  if (order.value) {
    navigator.clipboard.writeText(order.value.orderNo)
    ElMessage.success('订单号已复制')
  }
}

const goToLogistics = () => {
  router.push(`/logistics/${orderId}`)
}

const goToAfterSale = () => {
  router.push(`/after-sale/${orderId}`)
}

onMounted(() => {
  fetchOrderDetail()
})
</script>

<template>
  <div class="order-view">
    <!-- 头部 -->
    <header class="page-header">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2>订单详情</h2>
      <div class="spacer"></div>
    </header>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="10" animated />
    </div>

    <!-- 订单内容 -->
    <div v-else-if="order" class="order-content">
      <!-- 状态卡片 -->
      <div class="status-card" :style="{ background: statusMap[order.status]?.color }">
        <div class="status-text">{{ statusMap[order.status]?.text }}</div>
        <p class="status-desc">
          <template v-if="order.status === 'pending_payment'">
            请在30分钟内完成支付，超时订单将自动关闭          </template>
          <template v-else-if="order.status === 'pending_shipment'">
            商家正在准备商品，请耐心等待
          </template>
          <template v-else-if="order.status === 'pending_receipt'">
            商品已发货，请注意查收          </template>
          <template v-else-if="order.status === 'completed'">
            订单已完成，感谢您的购买
          </template>
          <template v-else-if="order.status === 'cancelled'">
            订单已取消          </template>
        </p>
      </div>

      <!-- 物流信息 -->
      <el-card v-if="order.logistics" class="section-card">
        <div class="logistics-preview" @click="goToLogistics">
          <div class="logistics-icon">
            <el-icon><Van /></el-icon>
          </div>
          <div class="logistics-info">
            <div class="logistics-status">{{ order.logistics.traces[0]?.content }}</div>
            <div class="logistics-time">{{ order.logistics.traces[0]?.time }}</div>
          </div>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
      </el-card>

      <!-- 商品信息 -->
      <el-card class="section-card">
        <template #header>
          <span>商品信息</span>
        </template>

        <div
          v-for="item in order.items"
          :key="item.id"
          class="order-item"
        >
          <img :src="item.productImage" :alt="item.productName" class="item-image" />
          <div class="item-info">
            <div class="item-name">{{ item.productName }}</div>
            <div v-if="item.skuName" class="item-sku">{{ item.skuName }}</div>
            <div class="item-price">
              ¥{{ item.price.toFixed(2) }} × {{ item.quantity }}
            </div>
          </div>
          <div class="item-total">¥{{ item.totalAmount.toFixed(2) }}</div>
        </div>
      </el-card>

      <!-- 收货地址 -->
      <el-card class="section-card">
        <template #header>
          <span>收货信息</span>
        </template>

        <div class="address-info">
          <div class="address-row">
            <span class="label">收货人：</span>
            <span>{{ order.address.name }} {{ order.address.phone }}</span>
          </div>
          <div class="address-row">
            <span class="label">收货地址：</span>
            <span>
              {{ order.address.province }}{{ order.address.city }}{{ order.address.district }}{{ order.address.address }}
            </span>
          </div>
        </div>
      </el-card>

      <!-- 订单信息 -->
      <el-card class="section-card">
        <template #header>
          <span>订单信息</span>
        </template>

        <div class="order-info">
          <div class="info-row">
            <span class="label">订单编号：</span>
            <span>{{ order.orderNo }}</span>
            <el-button link type="primary" @click="copyOrderNo">
              <el-icon><CopyDocument /></el-icon>
              复制
            </el-button>
          </div>
          <div class="info-row">
            <span class="label">创建时间：</span>
            <span>{{ order.createdAt }}</span>
          </div>
          <div v-if="order.payTime" class="info-row">
            <span class="label">支付时间：</span>
            <span>{{ order.payTime }}</span>
          </div>
          <div v-if="order.remark" class="info-row">
            <span class="label">订单备注：</span>
            <span>{{ order.remark }}</span>
          </div>
        </div>
      </el-card>

      <!-- 金额信息 -->
      <el-card class="section-card">
        <div class="amount-info">
          <div class="amount-row">
            <span>商品总额</span>
            <span>¥{{ order.totalAmount.toFixed(2) }}</span>
          </div>
          <div v-if="order.discountAmount" class="amount-row">
            <span>优惠金额</span>
            <span class="discount">-¥{{ order.discountAmount.toFixed(2) }}</span>
          </div>
          <div v-if="order.freightAmount" class="amount-row">
            <span>运费</span>
            <span>¥{{ order.freightAmount.toFixed(2) }}</span>
          </div>
          <div class="amount-row total">
            <span>实付金额</span>
            <span class="total-price">¥{{ order.payAmount.toFixed(2) }}</span>
          </div>
        </div>
      </el-card>

      <!-- 操作按钮 -->
      <div class="action-bar">
        <el-button
          v-if="order.status === 'pending_payment'"
          type="primary"
          size="large"
        >
          立即支付
        </el-button>
        <el-button
          v-if="['pending_payment', 'pending_shipment'].includes(order.status)"
          size="large"
          @click="handleCancelOrder"
        >
          取消订单
        </el-button>
        <el-button
          v-if="order.status === 'pending_receipt'"
          type="primary"
          size="large"
          @click="handleConfirmReceipt"
        >
          确认收货
        </el-button>
        <el-button
          v-if="['completed', 'pending_receipt'].includes(order.status)"
          size="large"
          @click="goToAfterSale"
        >
          <el-icon><Service /></el-icon>
          申请售后
        </el-button>
        <el-button size="large" @click="$router.push('/chat')">
          <el-icon><ChatLineRound /></el-icon>
          联系客服
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.order-view {
  min-height: 100vh;
  background: #f5f5f5;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e5e5e5;

  h2 {
    margin: 0;
    font-size: 18px;
    font-weight: 500;
  }

  .spacer {
    flex: 1;
  }
}

.loading-state {
  padding: 24px;
}

.order-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
}

.status-card {
  padding: 24px;
  border-radius: 12px;
  color: #fff;
  margin-bottom: 16px;

  .status-text {
    font-size: 24px;
    font-weight: 600;
    margin-bottom: 8px;
  }

  .status-desc {
    margin: 0;
    opacity: 0.9;
  }
}

.section-card {
  margin-bottom: 16px;

  :deep(.el-card__header) {
    font-weight: 500;
  }
}

.logistics-preview {
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  padding: 8px;
  border-radius: 8px;
  transition: background 0.3s;

  &:hover {
    background: #f5f5f5;
  }

  .logistics-icon {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    background: #ecf5ff;
    display: flex;
    align-items: center;
    justify-content: center;
    color: $primary-color;
    font-size: 24px;
  }

  .logistics-info {
    flex: 1;

    .logistics-status {
      font-size: 14px;
      color: $text-primary;
      margin-bottom: 4px;
    }

    .logistics-time {
      font-size: 12px;
      color: $text-secondary;
    }
  }

  .arrow-icon {
    color: $text-secondary;
  }
}

.order-item {
  display: flex;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #eee;

  &:last-child {
    border-bottom: none;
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

.address-info,
.order-info {
  .address-row,
  .info-row {
    display: flex;
    align-items: flex-start;
    margin-bottom: 12px;

    &:last-child {
      margin-bottom: 0;
    }

    .label {
      color: $text-regular;
      min-width: 80px;
    }
  }
}

.amount-info {
  .amount-row {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12px;
    color: $text-regular;

    &:last-child {
      margin-bottom: 0;
    }

    &.total {
      padding-top: 12px;
      border-top: 1px solid #eee;
      font-size: 16px;
      font-weight: 500;
      color: $text-primary;

      .total-price {
        color: $danger-color;
        font-size: 20px;
      }
    }

    .discount {
      color: $success-color;
    }
  }
}

.action-bar {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 24px;
  background: #fff;
  border-radius: 12px;
}
</style>
