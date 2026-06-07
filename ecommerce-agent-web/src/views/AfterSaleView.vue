<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  RefreshLeft,
  Refresh,
  Switch,
} from '@element-plus/icons-vue'
import { applyAfterSale } from '@/api/order'
import { getOrderDetail } from '@/api/order'
import type { Order } from '@/types'

const route = useRoute()
const router = useRouter()
const orderId = (route.params.orderId as string) || ''

const order = ref<Order | null>(null)
const loading = ref(false)
const submitting = ref(false)

const form = reactive({
  orderId: orderId,
  orderItemId: '',
  type: 'refund' as 'refund' | 'return_refund' | 'exchange',
  reason: '',
  description: '',
  images: [] as string[],
  refundAmount: 0,
})

const reasonOptions = [
  { label: '商品质量问题', value: 'quality_issue' },
  { label: '商品与描述不符', value: 'not_as_described' },
  { label: '发错商品', value: 'wrong_item' },
  { label: '商品损坏', value: 'damaged' },
  { label: '不喜欢/不想要', value: 'dont_want' },
  { label: '其他原因', value: 'other' },
]

const typeOptions = [
  { label: '仅退款', value: 'refund', desc: '未收到货/无需退货' },
  { label: '退货退款', value: 'return_refund', desc: '已收到货，需要退货' },
  { label: '换货', value: 'exchange', desc: '已收到货，需要换货' },
]

const fetchOrder = async () => {
  if (!orderId) return
  loading.value = true
  try {
    const res: any = await getOrderDetail(orderId)
    order.value = res.data
    if (res.data.items.length > 0) {
      form.orderItemId = res.data.items[0].id
    }
  } catch (error) {
    ElMessage.error('获取订单信息失败')
  } finally {
    loading.value = false
  }
}

const handleImageUpload = (file: any) => {
  // 实际项目中需要上传到服务器
  form.images.push(URL.createObjectURL(file.raw))
  return false
}

const handleRemoveImage = (index: number) => {
  form.images.splice(index, 1)
}

const handleSubmit = async () => {
  if (!form.orderItemId) {
    ElMessage.warning('请选择需要售后的商品')
    return
  }
  if (!form.reason) {
    ElMessage.warning('请选择售后原因')
    return
  }

  submitting.value = true
  try {
    await applyAfterSale({
      orderId: form.orderId,
      orderItemId: form.orderItemId,
      type: form.type,
      reason: form.reason,
      description: form.description,
      images: form.images,
      refundAmount: form.refundAmount,
    })
    ElMessage.success('售后申请提交成功')
    router.back()
  } catch (error) {
    ElMessage.error('提交失败，请重试')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchOrder()
})
</script>

<template>
  <div class="after-sale-view">
    <!-- 头部 -->
    <header class="page-header">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2>申请售后</h2>
      <div class="spacer"></div>
    </header>

    <!-- 表单内容 -->
    <div class="form-content">
      <el-form label-position="top" class="after-sale-form">
        <!-- 售后类型 -->
        <el-form-item label="售后类型">
          <div class="type-options">
            <div
              v-for="opt in typeOptions"
              :key="opt.value"
              class="type-option"
              :class="{ active: form.type === opt.value }"
              @click="form.type = opt.value as any"
            >
              <div class="type-icon">
                <el-icon v-if="opt.value === 'refund'"><RefreshLeft /></el-icon>
                <el-icon v-else-if="opt.value === 'return_refund'"><Refresh /></el-icon>
                <el-icon v-else><Switch /></el-icon>
              </div>
              <div class="type-info">
                <div class="type-label">{{ opt.label }}</div>
                <div class="type-desc">{{ opt.desc }}</div>
              </div>
            </div>
          </div>
        </el-form-item>

        <!-- 选择商品 -->
        <el-form-item label="选择商品" v-if="order">
          <el-radio-group v-model="form.orderItemId" class="item-list">
            <el-radio
              v-for="item in order.items"
              :key="item.id"
              :label="item.id"
              class="item-option"
            >
              <div class="item-info">
                <img :src="item.productImage" :alt="item.productName" />
                <div class="item-detail">
                  <div class="item-name">{{ item.productName }}</div>
                  <div v-if="item.skuName" class="item-sku">{{ item.skuName }}</div>
                  <div class="item-price">¥{{ item.price.toFixed(2) }}</div>
                </div>
              </div>
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 退款金额 -->
        <el-form-item label="退款金额" v-if="form.type !== 'exchange'">
          <el-input-number
            v-model="form.refundAmount"
            :min="0"
            :precision="2"
            :step="0.01"
            style="width: 200px"
          />
          <span class="amount-hint">最多可退款 ¥{{ order?.payAmount?.toFixed(2) || '0.00' }}</span>
        </el-form-item>

        <!-- 售后原因 -->
        <el-form-item label="售后原因">
          <el-select
            v-model="form.reason"
            placeholder="请选择售后原因"
            style="width: 100%"
          >
            <el-option
              v-for="reason in reasonOptions"
              :key="reason.value"
              :label="reason.label"
              :value="reason.value"
            />
          </el-select>
        </el-form-item>

        <!-- 问题说明 -->
        <el-form-item label="问题说明">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述您遇到的问题，以便我们更好地为您服务"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <!-- 上传图片 -->
        <el-form-item label="上传图片（选填）">
          <div class="upload-list">
            <div
              v-for="(img, index) in form.images"
              :key="index"
              class="uploaded-image"
            >
              <img :src="img" alt="" />
              <div class="delete-btn" @click="handleRemoveImage(index)">
                <el-icon><Close /></el-icon>
              </div>
            </div>
            <el-upload
              v-if="form.images.length < 6"
              action=""
              :auto-upload="false"
              :on-change="handleImageUpload"
              :show-file-list="false"
              accept="image/*"
            >
              <div class="upload-btn">
                <el-icon><Plus /></el-icon>
                <span>{{ form.images.length }}/6</span>
              </div>
            </el-upload>
          </div>
        </el-form-item>
      </el-form>

      <!-- 提交按钮 -->
      <div class="submit-bar">
        <el-button size="large" @click="$router.back()">取消</el-button>
        <el-button
          type="primary"
          size="large"
          :loading="submitting"
          @click="handleSubmit"
        >
          提交申请
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.after-sale-view {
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

.form-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
}

.after-sale-form {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 16px;
}

.type-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;

  .type-option {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px;
    border: 2px solid #e5e5e5;
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      border-color: $primary-color;
    }

    &.active {
      border-color: $primary-color;
      background: #ecf5ff;
    }

    .type-icon {
      width: 48px;
      height: 48px;
      border-radius: 50%;
      background: #f5f5f5;
      display: flex;
      align-items: center;
      justify-content: center;
      color: $text-regular;
      font-size: 24px;
    }

    .type-info {
      .type-label {
        font-size: 14px;
        font-weight: 500;
        color: $text-primary;
        margin-bottom: 4px;
      }

      .type-desc {
        font-size: 12px;
        color: $text-secondary;
      }
    }
  }
}

.item-list {
  width: 100%;

  .item-option {
    display: flex;
    width: 100%;
    margin-bottom: 12px;
    padding: 12px;
    border: 1px solid #e5e5e5;
    border-radius: 8px;

    :deep(.el-radio__label) {
      flex: 1;
      padding-left: 16px;
    }

    .item-info {
      display: flex;
      gap: 12px;

      img {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        object-fit: cover;
      }

      .item-detail {
        flex: 1;

        .item-name {
          font-size: 14px;
          color: $text-primary;
          margin-bottom: 4px;
        }

        .item-sku {
          font-size: 12px;
          color: $text-secondary;
          margin-bottom: 4px;
        }

        .item-price {
          font-size: 14px;
          font-weight: 500;
          color: $primary-color;
        }
      }
    }
  }
}

.amount-hint {
  margin-left: 12px;
  color: $text-secondary;
  font-size: 14px;
}

.upload-list {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;

  .uploaded-image {
    width: 100px;
    height: 100px;
    border-radius: 8px;
    overflow: hidden;
    position: relative;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .delete-btn {
      position: absolute;
      top: 4px;
      right: 4px;
      width: 24px;
      height: 24px;
      border-radius: 50%;
      background: rgba(0, 0, 0, 0.5);
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      cursor: pointer;

      &:hover {
        background: rgba(0, 0, 0, 0.7);
      }
    }
  }

  .upload-btn {
    width: 100px;
    height: 100px;
    border: 2px dashed #d9d9d9;
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: $text-secondary;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      border-color: $primary-color;
      color: $primary-color;
    }

    .el-icon {
      font-size: 28px;
      margin-bottom: 8px;
    }

    span {
      font-size: 12px;
    }
  }
}

.submit-bar {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 24px;
  background: #fff;
  border-radius: 12px;
}
</style>
