<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { DataBoard } from '@element-plus/icons-vue'
import { getDashboard } from '@/api/eval'

interface DashboardData {
  todayRequests: number
  todayCost: number
  avgLatency: number
  intentAccuracy: number
  toolAccuracy: number
  ragAccuracy: number
  recentRuns: Array<{
    runName: string
    status: string
    score: number
    createdAt: string
  }>
  dailyCosts: Array<{
    date: string
    cost: number
  }>
}

const loading = ref(false)
const dashboard = ref<DashboardData | null>(null)

const qualityScore = computed(() => {
  if (!dashboard.value) return 0
  const { intentAccuracy, toolAccuracy, ragAccuracy } = dashboard.value
  const values = [intentAccuracy, toolAccuracy, ragAccuracy].filter(v => v > 0)
  if (values.length === 0) return 0
  return Math.round(values.reduce((s, v) => s + v, 0) / values.length)
})

const maxDailyCost = computed(() => {
  if (!dashboard.value?.dailyCosts?.length) return 1
  return Math.max(...dashboard.value.dailyCosts.map(d => d.cost), 0.0001)
})

const statusColor = (status: string) => {
  const map: Record<string, string> = {
    SUCCESS: 'success',
    COMPLETED: 'success',
    RUNNING: 'warning',
    FAILED: 'danger',
    PENDING: 'info',
  }
  return map[status?.toUpperCase()] ?? 'info'
}

const fetchDashboard = async () => {
  loading.value = true
  try {
    const res = await getDashboard()
    dashboard.value = res.data ?? res
  } catch { /* handled by interceptor */ } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchDashboard()
})
</script>

<template>
  <div class="ai-overview-page" v-loading="loading">
    <div class="page-header">
      <h2>
        <el-icon><DataBoard /></el-icon>
        AI 运营总览
      </h2>
      <p class="subtitle">AI 中台核心指标一览</p>
    </div>

    <!-- 4 summary stat cards -->
    <el-row :gutter="16" style="margin-bottom: 20px;">
      <el-col :xs="12" :sm="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-value" style="color: #409eff;">
            {{ dashboard?.todayRequests?.toLocaleString() ?? '-' }}
          </div>
          <div class="stat-label">今日请求数</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-value" style="color: #409eff;">
            ${{ dashboard?.todayCost?.toFixed(4) ?? '-' }}
          </div>
          <div class="stat-label">今日成本</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-value" style="color: #409eff;">
            {{ dashboard?.avgLatency ? Math.round(dashboard.avgLatency) + 'ms' : '-' }}
          </div>
          <div class="stat-label">平均延迟</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-value" style="color: #409eff;">
            {{ qualityScore > 0 ? qualityScore + '%' : '-' }}
          </div>
          <div class="stat-label">质量评分</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Quality metrics + Recent runs -->
    <el-row :gutter="16" style="margin-bottom: 20px;">
      <el-col :xs="24" :sm="12">
        <el-card shadow="never">
          <template #header><span>质量指标快照</span></template>
          <div v-if="!dashboard" class="empty-state">暂无数据</div>
          <div v-else class="quality-circles">
            <div class="circle-item">
              <el-progress
                type="circle"
                :percentage="dashboard.intentAccuracy ?? 0"
                :width="100"
                :stroke-width="8"
                :color="dashboard.intentAccuracy >= 80 ? '#67c23a' : dashboard.intentAccuracy >= 60 ? '#e6a23c' : '#f56c6c'"
              />
              <span class="circle-label">意图识别</span>
            </div>
            <div class="circle-item">
              <el-progress
                type="circle"
                :percentage="dashboard.toolAccuracy ?? 0"
                :width="100"
                :stroke-width="8"
                :color="dashboard.toolAccuracy >= 80 ? '#67c23a' : dashboard.toolAccuracy >= 60 ? '#e6a23c' : '#f56c6c'"
              />
              <span class="circle-label">工具调用</span>
            </div>
            <div class="circle-item">
              <el-progress
                type="circle"
                :percentage="dashboard.ragAccuracy ?? 0"
                :width="100"
                :stroke-width="8"
                :color="dashboard.ragAccuracy >= 80 ? '#67c23a' : dashboard.ragAccuracy >= 60 ? '#e6a23c' : '#f56c6c'"
              />
              <span class="circle-label">RAG 检索</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12">
        <el-card shadow="never">
          <template #header><span>最近评估运行</span></template>
          <div v-if="!dashboard?.recentRuns?.length" class="empty-state">暂无运行记录</div>
          <div v-else class="run-list">
            <div v-for="(run, idx) in dashboard.recentRuns.slice(0, 5)" :key="idx" class="run-row">
              <div class="run-info">
                <span class="run-name">{{ run.runName || '-' }}</span>
                <span class="run-date">{{ run.createdAt?.slice(0, 10) ?? '' }}</span>
              </div>
              <div class="run-meta">
                <el-tag :type="statusColor(run.status)" size="small">{{ run.status }}</el-tag>
                <span class="run-score">{{ run.score != null ? run.score + '%' : '-' }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Cost trend -->
    <el-card shadow="never">
      <template #header><span>成本趋势（近 7 天）</span></template>
      <div v-if="!dashboard?.dailyCosts?.length" class="empty-state">暂无数据</div>
      <div v-else class="bar-chart">
        <div class="bar-chart-inner">
          <div v-for="d in dashboard.dailyCosts" :key="d.date" class="bar-col">
            <div class="bar-value">${{ d.cost.toFixed(4) }}</div>
            <div
              class="bar"
              :style="{ height: Math.max((d.cost / maxDailyCost) * 160, 4) + 'px' }"
            />
            <div class="bar-label">{{ d.date.slice(5) }}</div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.ai-overview-page {
  .page-header {
    margin-bottom: 24px;

    h2 {
      display: flex;
      align-items: center;
      gap: 8px;
      margin: 0 0 8px;
      font-size: 20px;
    }

    .subtitle {
      color: $text-regular;
      margin: 0;
    }
  }

  .stat-card {
    text-align: center;
    padding: 8px 0;

    .stat-value {
      font-size: 28px;
      font-weight: 600;
    }

    .stat-label {
      font-size: 13px;
      color: $text-secondary;
      margin-top: 4px;
    }
  }

  .quality-circles {
    display: flex;
    justify-content: space-around;
    padding: 16px 0;

    .circle-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;

      .circle-label {
        font-size: 13px;
        color: $text-regular;
      }
    }
  }

  .run-list {
    .run-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 10px 0;
      border-bottom: 1px solid #f0f0f0;

      &:last-child {
        border-bottom: none;
      }

      .run-info {
        display: flex;
        flex-direction: column;
        gap: 2px;

        .run-name {
          font-size: 14px;
          color: $text-primary;
          font-weight: 500;
        }

        .run-date {
          font-size: 12px;
          color: $text-secondary;
        }
      }

      .run-meta {
        display: flex;
        align-items: center;
        gap: 8px;

        .run-score {
          font-size: 14px;
          font-weight: 600;
          color: $text-primary;
        }
      }
    }
  }

  .empty-state {
    text-align: center;
    color: $text-secondary;
    padding: 40px 0;
    font-size: 14px;
  }

  .bar-chart {
    overflow-x: auto;
    padding: 8px 0;

    .bar-chart-inner {
      display: flex;
      align-items: flex-end;
      gap: 6px;
      min-height: 200px;
      padding: 0 4px;
    }

    .bar-col {
      display: flex;
      flex-direction: column;
      align-items: center;
      flex: 1;
      min-width: 36px;
    }

    .bar-value {
      font-size: 11px;
      color: $text-regular;
      margin-bottom: 4px;
      white-space: nowrap;
    }

    .bar {
      width: 100%;
      max-width: 40px;
      background: linear-gradient(180deg, $primary-color, #79bbff);
      border-radius: 3px 3px 0 0;
      transition: height 0.3s ease;
      min-height: 4px;

      &:hover {
        background: linear-gradient(180deg, #337ecc, $primary-color);
      }
    }

    .bar-label {
      font-size: 11px;
      color: $text-secondary;
      margin-top: 6px;
      white-space: nowrap;
    }
  }
}
</style>
