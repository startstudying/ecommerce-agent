<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Money, Search } from '@element-plus/icons-vue'
import { getCostSummaries, rebuildCostSummary } from '@/api/eval'

interface CostSummary {
  id: number
  statDate: string
  modelCode: string
  scene: string
  requestCount: number
  successCount: number
  failCount: number
  totalTokens: number
  estimatedCost: number
  avgLatencyMs: number
}

const costList = ref<CostSummary[]>([])
const loading = ref(false)
const dateRange = ref<[string, string] | null>(null)
const rebuildDate = ref('')
const rebuilding = ref(false)

const searchKeyword = ref('')

const filteredCostList = computed(() => {
  const kw = searchKeyword.value.trim().toLowerCase()
  if (!kw) return costList.value
  return costList.value.filter(c =>
    (c.modelCode ?? '').toLowerCase().includes(kw) ||
    (c.scene ?? '').toLowerCase().includes(kw) ||
    (c.statDate ?? '').toLowerCase().includes(kw)
  )
})

const totalCost = computed(() => costList.value.reduce((s, c) => s + (c.estimatedCost || 0), 0))
const totalRequests = computed(() => costList.value.reduce((s, c) => s + (c.requestCount || 0), 0))
const avgLatency = computed(() => {
  if (costList.value.length === 0) return 0
  const sum = costList.value.reduce((s, c) => s + (c.avgLatencyMs || 0), 0)
  return Math.round(sum / costList.value.length)
})

const dailyCosts = computed(() => {
  const map = new Map<string, number>()
  for (const c of costList.value) {
    const key = c.statDate?.slice(0, 10) ?? ''
    if (!key) continue
    map.set(key, (map.get(key) ?? 0) + (c.estimatedCost ?? 0))
  }
  return [...map.entries()]
    .sort((a, b) => a[0].localeCompare(b[0]))
    .map(([date, cost]) => ({ date, cost }))
})

const maxDailyCost = computed(() => {
  if (dailyCosts.value.length === 0) return 1
  return Math.max(...dailyCosts.value.map(d => d.cost), 0.0001)
})

const modelCosts = computed(() => {
  const map = new Map<string, number>()
  for (const c of costList.value) {
    const key = c.modelCode ?? 'unknown'
    map.set(key, (map.get(key) ?? 0) + (c.estimatedCost ?? 0))
  }
  const sorted = [...map.entries()].sort((a, b) => b[1] - a[1])
  const total = sorted.reduce((s, [, v]) => s + v, 0) || 1
  return sorted.map(([model, cost]) => ({
    model,
    cost,
    percent: Math.round((cost / total) * 100),
  }))
})

const fetchCosts = async () => {
  loading.value = true
  try {
    const params: Record<string, string> = {}
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getCostSummaries(params)
    costList.value = res.data ?? res
  } catch { /* handled by interceptor */ } finally {
    loading.value = false
  }
}

const handleRebuild = async () => {
  if (!rebuildDate.value) {
    ElMessage.warning('请选择日期')
    return
  }
  rebuilding.value = true
  try {
    await rebuildCostSummary(rebuildDate.value)
    ElMessage.success('成本汇总已重建')
    fetchCosts()
  } catch { /* handled by interceptor */ } finally {
    rebuilding.value = false
  }
}

onMounted(() => {
  fetchCosts()
})
</script>

<template>
  <div class="cost-dashboard-page">
    <div class="page-header">
      <h2>
        <el-icon><Money /></el-icon>
        成本分析
      </h2>
      <p class="subtitle">查看 AI 模型调用成本与用量统计</p>
    </div>

    <el-row :gutter="16" style="margin-bottom: 20px;">
      <el-col :span="8">
        <el-card shadow="never" class="stat-card">
          <div class="stat-value" style="color: #409eff;">{{ totalCost.toFixed(4) }}</div>
          <div class="stat-label">总成本 (USD)</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stat-card">
          <div class="stat-value" style="color: #409eff;">{{ totalRequests.toLocaleString() }}</div>
          <div class="stat-label">总请求数</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stat-card">
          <div class="stat-value" style="color: #409eff;">{{ avgLatency }}ms</div>
          <div class="stat-label">平均延迟</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-bottom: 20px;">
      <el-col :span="16">
        <el-card shadow="never">
          <template #header><span>每日成本趋势</span></template>
          <div v-if="dailyCosts.length === 0" class="empty-chart">暂无数据</div>
          <div v-else class="bar-chart">
            <div class="bar-chart-inner">
              <div v-for="d in dailyCosts" :key="d.date" class="bar-col">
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
      </el-col>
      <el-col :span="8">
        <el-card shadow="never">
          <template #header><span>模型成本占比</span></template>
          <div v-if="modelCosts.length === 0" class="empty-chart">暂无数据</div>
          <div v-else class="model-breakdown">
            <div v-for="m in modelCosts" :key="m.model" class="model-row">
              <div class="model-info">
                <span class="model-name">{{ m.model }}</span>
                <span class="model-cost">${{ m.cost.toFixed(4) }}</span>
              </div>
              <el-progress
                :percentage="m.percent"
                :stroke-width="14"
                :show-text="false"
                :color="m.percent > 50 ? '#409eff' : m.percent > 20 ? '#e6a23c' : '#909399'"
              />
              <div class="model-percent">{{ m.percent }}%</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>成本明细</span>
          <div class="header-actions">
            <el-date-picker
              v-model="rebuildDate"
              type="date"
              placeholder="选择重建日期"
              value-format="YYYY-MM-DD"
              size="default"
              style="margin-right: 8px;"
            />
            <el-button type="warning" :loading="rebuilding" @click="handleRebuild">重建汇总</el-button>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              size="default"
              style="margin-left: 8px;"
              @change="fetchCosts"
            />
          </div>
        </div>
      </template>
      <el-input v-model="searchKeyword" :prefix-icon="Search" placeholder="搜索模型/场景/日期..." clearable style="margin-bottom: 16px;" />
      <el-table :data="filteredCostList" v-loading="loading" stripe>
        <template #empty>
          <el-empty description="暂无成本数据" />
        </template>
        <el-table-column prop="statDate" label="日期" width="110" />
        <el-table-column prop="modelCode" label="模型" min-width="120" />
        <el-table-column prop="scene" label="场景" min-width="100" />
        <el-table-column prop="requestCount" label="请求数" width="90" />
        <el-table-column label="成功数" width="90">
          <template #default="{ row }">
            <span style="color: #67c23a; font-weight: 600;">{{ row.successCount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="失败数" width="90">
          <template #default="{ row }">
            <span :style="{ color: row.failCount > 0 ? '#f56c6c' : '#909399', fontWeight: row.failCount > 0 ? 600 : 400 }">{{ row.failCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalTokens" label="总 Token" width="110" />
        <el-table-column label="预估成本" width="110">
          <template #default="{ row }">
            {{ row.estimatedCost?.toFixed(4) ?? '-' }}
          </template>
        </el-table-column>
        <el-table-column label="平均延迟" width="100">
          <template #default="{ row }">
            {{ row.avgLatencyMs ? `${Math.round(row.avgLatencyMs)}ms` : '-' }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.cost-dashboard-page {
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

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;

    .header-actions {
      display: flex;
      align-items: center;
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

  .empty-chart {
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

  .model-breakdown {
    .model-row {
      margin-bottom: 16px;

      &:last-child {
        margin-bottom: 0;
      }
    }

    .model-info {
      display: flex;
      justify-content: space-between;
      margin-bottom: 4px;
      font-size: 13px;
    }

    .model-name {
      color: $text-primary;
      font-weight: 500;
    }

    .model-cost {
      color: $text-regular;
    }

    .model-percent {
      font-size: 12px;
      color: $text-secondary;
      text-align: right;
      margin-top: 2px;
    }
  }
}
</style>
