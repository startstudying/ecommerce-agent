<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { Histogram } from '@element-plus/icons-vue'
import { getQualityMetrics } from '@/api/eval'

interface QualityMetrics {
  intentAccuracy: number
  toolAccuracy: number
  ragHitRate: number
  userSatisfactionRate: number
  riskEventCount: number
  toolFailureRate: number
  modelFailureRate: number
  avgLatencyMs: number
}

const metrics = ref<QualityMetrics>({
  intentAccuracy: 0,
  toolAccuracy: 0,
  ragHitRate: 0,
  userSatisfactionRate: 0,
  riskEventCount: 0,
  toolFailureRate: 0,
  modelFailureRate: 0,
  avgLatencyMs: 0,
})
const loading = ref(false)

const hasData = computed(() =>
  metrics.value.intentAccuracy > 0 ||
  metrics.value.toolAccuracy > 0 ||
  metrics.value.ragHitRate > 0 ||
  metrics.value.userSatisfactionRate > 0 ||
  metrics.value.riskEventCount > 0 ||
  metrics.value.avgLatencyMs > 0
)

const getProgressColor = (pct: number): string => {
  if (pct >= 80) return '#67c23a'
  if (pct >= 50) return '#e6a23c'
  return '#f56c6c'
}

const fetchMetrics = async () => {
  loading.value = true
  try {
    const res = await getQualityMetrics()
    const data = res.data ?? res
    metrics.value = { ...metrics.value, ...data }
  } catch { /* handled by interceptor */ } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchMetrics()
})
</script>

<template>
  <div class="quality-dashboard-page" v-loading="loading">
    <div class="page-header">
      <h2>
        <el-icon><Histogram /></el-icon>
        质量看板
      </h2>
      <p class="subtitle">AI 服务质量指标概览</p>
    </div>

    <el-empty v-if="!loading && !hasData" description="暂无质量指标" />

    <template v-else>
    <!-- Percentage metrics with circular progress -->
    <h3 class="section-title">质量指标总览</h3>
    <el-row :gutter="16" class="progress-row">
      <el-col :xs="12" :sm="6" v-for="item in [
        { label: '意图准确率', value: metrics.intentAccuracy },
        { label: '工具准确率', value: metrics.toolAccuracy },
        { label: 'RAG 命中率', value: metrics.ragHitRate },
        { label: '用户满意度', value: metrics.userSatisfactionRate },
      ]" :key="item.label" style="margin-bottom: 16px;">
        <el-card shadow="hover" class="progress-card">
          <el-progress
            type="circle"
            :percentage="Number(item.value.toFixed(1))"
            :color="getProgressColor(item.value)"
            :width="120"
            :stroke-width="10"
          >
            <template #default="{ percentage }">
              <span class="progress-value">{{ percentage }}%</span>
            </template>
          </el-progress>
          <div class="progress-label">{{ item.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Count / number metrics as stat cards -->
    <el-row :gutter="16" style="margin-top: 8px;">
      <el-col :xs="12" :sm="6" v-for="card in [
        { label: '风险事件数', value: String(metrics.riskEventCount), icon: 'Warning', color: '#f56c6c' },
        { label: '工具失败率', value: `${metrics.toolFailureRate}%`, icon: 'CircleClose', color: '#f56c6c' },
        { label: '模型失败率', value: `${metrics.modelFailureRate}%`, icon: 'Monitor', color: '#f56c6c' },
        { label: '平均延迟', value: `${metrics.avgLatencyMs}ms`, icon: 'Timer', color: '#409eff' },
      ]" :key="card.label" style="margin-bottom: 16px;">
        <el-card shadow="hover" class="metric-card">
          <div class="metric-value" :style="{ color: card.color }">{{ card.value }}</div>
          <div class="metric-label">{{ card.label }}</div>
        </el-card>
      </el-col>
    </el-row>
    </template>
  </div>
</template>

<style scoped lang="scss">
.quality-dashboard-page {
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

  .section-title {
    font-size: 16px;
    font-weight: 600;
    margin: 0 0 16px;
    color: #303133;
  }

  .progress-card {
    text-align: center;
    padding: 20px 0;
    transition: transform 0.2s;

    &:hover {
      transform: translateY(-2px);
    }

    .progress-value {
      font-size: 22px;
      font-weight: 700;
    }

    .progress-label {
      font-size: 14px;
      color: $text-regular;
      margin-top: 12px;
    }
  }

  .metric-card {
    text-align: center;
    padding: 16px 0;
    transition: transform 0.2s;

    &:hover {
      transform: translateY(-2px);
    }

    .metric-value {
      font-size: 32px;
      font-weight: 700;
      line-height: 1.2;
    }

    .metric-label {
      font-size: 14px;
      color: $text-regular;
      margin-top: 8px;
    }
  }
}
</style>
