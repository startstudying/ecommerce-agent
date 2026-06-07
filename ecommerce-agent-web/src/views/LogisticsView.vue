<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Van, Location } from '@element-plus/icons-vue'
import { getOrderLogistics } from '@/api/order'
import type { LogisticsInfo } from '@/types'

const route = useRoute()
const router = useRouter()
const orderId = route.params.orderId as string

const logistics = ref<LogisticsInfo | null>(null)
const loading = ref(false)

const statusMap: Record<string, { text: string; color: string }> = {
  pending: { text: '待发货', color: '#e6a23c' },
  collected: { text: '已揽件', color: '#409eff' },
  in_transit: { text: '运输中', color: '#409eff' },
  delivered: { text: '派送中', color: '#67c23a' },
  signed: { text: '已签收', color: '#67c23a' },
  exception: { text: '异常', color: '#f56c6c' },
}

const fetchLogistics = async () => {
  loading.value = true
  try {
    const res: any = await getOrderLogistics(orderId)
    logistics.value = res.data
  } catch (error) {
    ElMessage.error('获取物流信息失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchLogistics()
})
</script>

<template>
  <div class="logistics-view">
    <!-- 头部 -->
    <header class="page-header">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2>物流详情</h2>
      <div class="spacer"></div>
    </header>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="5" animated />
    </div>

    <!-- 物流内容 -->
    <div v-else-if="logistics" class="logistics-content">
      <!-- 物流状态卡片 -->
      <el-card class="status-card">
        <div class="logistics-header">
          <div class="company-info">
            <el-icon class="company-icon"><Van /></el-icon>
            <div>
              <div class="company-name">{{ logistics.company }}</div>
              <div class="tracking-no">运单号：{{ logistics.trackingNo }}</div>
            </div>
          </div>
          <div
            class="status-tag"
            :style="{ color: statusMap[logistics.status]?.color }"
          >
            {{ statusMap[logistics.status]?.text }}
          </div>
        </div>
      </el-card>

      <!-- 物流轨迹 -->
      <el-card class="trace-card">
        <template #header>
          <span>物流轨迹</span>
        </template>

        <el-timeline v-if="logistics.traces.length > 0">
          <el-timeline-item
            v-for="(trace, index) in logistics.traces"
            :key="index"
            :type="index === 0 ? 'primary' : ''"
            :color="index === 0 ? '#409eff' : ''"
          >
            <div class="trace-item" :class="{ latest: index === 0 }">
              <div class="trace-content">{{ trace.content }}</div>
              <div v-if="trace.location" class="trace-location">
                <el-icon><Location /></el-icon>
                {{ trace.location }}
              </div>
              <div class="trace-time">{{ trace.time }}</div>
            </div>
          </el-timeline-item>
        </el-timeline>

        <div v-else class="empty-state">
          <el-empty description="暂无物流信息" />
        </div>
      </el-card>
    </div>

    <div v-else class="error-state">
      <el-empty description="获取物流信息失败" />
    </div>
  </div>
</template>

<style scoped lang="scss">
.logistics-view {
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

.logistics-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
}

.status-card {
  margin-bottom: 16px;

  .logistics-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .company-info {
    display: flex;
    align-items: center;
    gap: 16px;

    .company-icon {
      width: 56px;
      height: 56px;
      border-radius: 50%;
      background: #ecf5ff;
      display: flex;
      align-items: center;
      justify-content: center;
      color: $primary-color;
      font-size: 28px;
    }

    .company-name {
      font-size: 16px;
      font-weight: 500;
      color: $text-primary;
      margin-bottom: 4px;
    }

    .tracking-no {
      font-size: 14px;
      color: $text-regular;
    }
  }

  .status-tag {
    font-size: 18px;
    font-weight: 500;
  }
}

.trace-card {
  .trace-item {
    padding: 8px 0;

    &.latest {
      .trace-content {
        color: $primary-color;
        font-weight: 500;
      }
    }

    .trace-content {
      font-size: 14px;
      color: $text-primary;
      line-height: 1.6;
      margin-bottom: 8px;
    }

    .trace-location {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 12px;
      color: $text-secondary;
      margin-bottom: 8px;
    }

    .trace-time {
      font-size: 12px;
      color: $text-secondary;
    }
  }
}

.empty-state,
.error-state {
  padding: 60px 0;
}
</style>
