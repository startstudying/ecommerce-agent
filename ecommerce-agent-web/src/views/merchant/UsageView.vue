<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import {
  ChatDotRound,
  Coin,
  Shop,
  User,
  Goods,
} from '@element-plus/icons-vue'
import { getUsageStats, getCurrentPackage } from '@/api/merchant'
import type { UsageStats, PackageInfo } from '@/api/merchant'

const usage = ref<UsageStats | null>(null)
const packageInfo = ref<PackageInfo | null>(null)
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const [usageRes, pkgRes] = await Promise.all([
      getUsageStats(),
      getCurrentPackage(),
    ])
    usage.value = usageRes.data
    packageInfo.value = pkgRes.data
  } finally {
    loading.value = false
  }
})

const usageItems = computed(() => {
  if (!usage.value) return []
  return [
    {
      label: 'Agent 对话',
      icon: ChatDotRound,
      used: usage.value.agentChatsUsed,
      limit: usage.value.agentChatsLimit,
      color: '#409eff',
      status: '' as const,
    },
    {
      label: 'Token 消耗',
      icon: Coin,
      used: usage.value.tokensUsed,
      limit: usage.value.tokensLimit,
      color: '#52c41a',
      status: 'success' as const,
    },
    {
      label: '店铺数量',
      icon: Shop,
      used: usage.value.shopsUsed,
      limit: usage.value.shopsLimit,
      color: '#e6a23c',
      status: 'warning' as const,
    },
    {
      label: '员工账号',
      icon: User,
      used: usage.value.staffUsed,
      limit: usage.value.staffLimit,
      color: '#409eff',
      status: '' as const,
    },
    {
      label: '商品数量',
      icon: Goods,
      used: usage.value.productsUsed,
      limit: usage.value.productsLimit,
      color: '#722ed1',
      status: '' as const,
    },
  ]
})

const getPercentage = (used: number, limit: number) => {
  if (!limit) return 0
  return Math.min(100, Math.round((used / limit) * 100))
}

const formatNumber = (num: number) => {
  if (num >= 1000000) return (num / 1000000).toFixed(1) + 'M'
  if (num >= 1000) return (num / 1000).toFixed(0) + 'K'
  return num.toLocaleString()
}
</script>

<template>
  <div class="usage-page">
    <!-- 当前套餐 -->
    <el-card class="package-card" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>当前套餐</span>
          <el-button type="primary" size="small" @click="$router.push('/merchant/billing')">
            升级套餐
          </el-button>
        </div>
      </template>

      <div v-if="packageInfo" class="package-info">
        <div class="package-name">{{ packageInfo.name }}</div>
        <div class="package-detail">
          <span>到期时间: {{ packageInfo.expireDate }}</span>
          <el-divider direction="vertical" />
          <span>Agent 对话: {{ formatNumber(packageInfo.maxAgentChats) }}/月</span>
          <el-divider direction="vertical" />
          <span>Token: {{ formatNumber(packageInfo.maxTokens) }}/月</span>
        </div>
      </div>
    </el-card>

    <!-- 用量统计 -->
    <el-card class="usage-card" v-loading="loading">
      <template #header>
        <span>本月用量统计</span>
      </template>

      <div v-if="usage" class="usage-list">
        <div
          v-for="item in usageItems"
          :key="item.label"
          class="usage-item"
        >
          <div class="usage-header">
            <div class="usage-title">
              <div class="usage-icon" :style="{ backgroundColor: item.color + '15', color: item.color }">
                <el-icon><component :is="item.icon" /></el-icon>
              </div>
              <span>{{ item.label }}</span>
            </div>
            <div class="usage-numbers">
              <span class="used">{{ formatNumber(item.used) }}</span>
              <span class="limit">/ {{ formatNumber(item.limit) }}</span>
            </div>
          </div>

          <el-progress
            :percentage="getPercentage(item.used, item.limit)"
            :stroke-width="12"
            :status="item.status"
            :color="item.color"
          />

          <div class="usage-footer">
            <span>已用 {{ getPercentage(item.used, item.limit) }}%</span>
            <span>剩余 {{ formatNumber(Math.max(0, item.limit - item.used)) }}</span>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.usage-page {
  .package-card {
    margin-bottom: 24px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .package-info {
      .package-name {
        font-size: 20px;
        font-weight: 600;
        color: $primary-color;
        margin-bottom: 8px;
      }

      .package-detail {
        font-size: 14px;
        color: $text-regular;
      }
    }
  }

  .usage-card {
    .usage-list {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 32px;

      .usage-item {
        .usage-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 12px;

          .usage-title {
            display: flex;
            align-items: center;
            gap: 10px;
            font-size: 14px;
            color: $text-primary;

            .usage-icon {
              width: 36px;
              height: 36px;
              border-radius: 8px;
              display: flex;
              align-items: center;
              justify-content: center;
              font-size: 18px;
            }
          }

          .usage-numbers {
            .used {
              font-size: 18px;
              font-weight: 600;
              color: $text-primary;
            }

            .limit {
              font-size: 14px;
              color: $text-secondary;
            }
          }
        }

        .usage-footer {
          display: flex;
          justify-content: space-between;
          margin-top: 8px;
          font-size: 12px;
          color: $text-secondary;
        }
      }
    }
  }
}

@media (max-width: 1200px) {
  .usage-page {
    .usage-card .usage-list {
      grid-template-columns: 1fr;
    }
  }
}
</style>
