<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { Van, Location, ArrowRight } from '@element-plus/icons-vue'
import type { LogisticsInfo } from '@/types'

const props = defineProps<{
  logistics: LogisticsInfo
  orderId?: string
}>()

const router = useRouter()

const statusMap: Record<string, { text: string; color: string; icon: string }> = {
  pending: { text: '待发货', color: '#e6a23c', icon: 'Box' },
  collected: { text: '已揽件', color: '#409eff', icon: 'Van' },
  in_transit: { text: '运输中', color: '#409eff', icon: 'Van' },
  delivered: { text: '派送中', color: '#67c23a', icon: 'Van' },
  signed: { text: '已签收', color: '#67c23a', icon: 'CircleCheck' },
  exception: { text: '异常', color: '#f56c6c', icon: 'Warning' },
}

const statusInfo = computed(() => {
  return statusMap[props.logistics.status] || { text: props.logistics.status, color: '#909399', icon: 'Van' }
})

const latestTrace = computed(() => {
  return props.logistics.traces?.[0]
})

const goToDetail = () => {
  if (props.orderId) {
    router.push(`/logistics/${props.orderId}`)
  }
}
</script>

<template>
  <div class="logistics-card" @click="goToDetail">
    <div class="logistics-header">
      <div class="company-info">
        <div class="company-icon" :style="{ background: statusInfo.color + '20', color: statusInfo.color }"
          >
          <el-icon :size="24"><Van /></el-icon>
        </div>
        <div class="company-detail"
          >
          <div class="company-name">{{ logistics.company }}</div>
          <div class="tracking-no">{{ logistics.trackingNo }}</div>
        </div>
      </div>
      <div class="status-tag" :style="{ color: statusInfo.color }"
        >
        {{ statusInfo.text }}
      </div>
    </div>

    <div v-if="latestTrace" class="latest-trace"
      >
      <div class="trace-content"
        >
        <el-icon class="location-icon"><Location /></el-icon>
        <span>{{ latestTrace.content }}</span>
      </div>
      <div class="trace-time">{{ latestTrace.time }}</div>
    </div>

    <div class="card-footer"
      >
      <span class="view-detail"
        >
        查看详情
        <el-icon><ArrowRight /></el-icon>
      </span>
    </div>
  </div>
</template>

<style scoped lang="scss">
.logistics-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }
}

.logistics-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;

  .company-info {
    display: flex;
    align-items: center;
    gap: 16px;

    .company-icon {
      width: 48px;
      height: 48px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .company-detail {
      .company-name {
        font-size: 16px;
        font-weight: 500;
        color: $text-primary;
        margin-bottom: 4px;
      }

      .tracking-no {
        font-size: 13px;
        color: $text-regular;
      }
    }
  }

  .status-tag {
    font-size: 14px;
    font-weight: 500;
    padding: 4px 12px;
    border-radius: 4px;
    background: #f5f5f5;
  }
}

.latest-trace {
  padding: 16px 20px;
  background: #f8f9fa;

  .trace-content {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    font-size: 14px;
    color: $text-primary;
    line-height: 1.6;
    margin-bottom: 8px;

    .location-icon {
      color: $primary-color;
      margin-top: 2px;
      flex-shrink: 0;
    }
  }

  .trace-time {
    font-size: 12px;
    color: $text-secondary;
    padding-left: 24px;
  }
}

.card-footer {
  padding: 12px 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: flex-end;

  .view-detail {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    color: $primary-color;
    transition: all 0.3s;

    &:hover {
      color: #66b1ff;
    }
  }
}
</style>
