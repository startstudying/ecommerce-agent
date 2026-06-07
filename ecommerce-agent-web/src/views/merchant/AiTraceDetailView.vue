<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Check, Close, Timer } from '@element-plus/icons-vue'
import { getTraceDetail } from '@/api/trace'

interface AiTrace {
  id: number
  traceId: string
  tenantId: number
  shopId: number
  userId: number
  sessionId: string
  scene: string
  channel: string
  userInput: string
  finalOutput: string
  success: boolean
  errorMessage: string
  totalTokens: number
  totalCost: number
  latencyMs: number
  riskLevel: string
  createdAt: string
}

interface AiTraceStep {
  id: number
  traceId: string
  stepIndex: number
  stepType: string
  stepName: string
  inputJson: string
  outputJson: string
  success: boolean
  errorMessage: string
  costMs: number
  createdAt: string
}

const route = useRoute()
const router = useRouter()
const trace = ref<AiTrace | null>(null)
const steps = ref<AiTraceStep[]>([])
const loading = ref(false)

const traceId = route.params.traceId as string

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await getTraceDetail(traceId)
    if (res.data && res.data.code === 200) {
      trace.value = res.data.data.trace
      steps.value = res.data.data.steps || []
    } else {
      ElMessage.error(res.data?.message || '获取详情失败')
    }
  } catch (error) {
    ElMessage.error('获取 Trace 详情失败')
  } finally {
    loading.value = false
  }
}

const formatJson = (json: string) => {
  if (!json) return '-'
  try {
    return JSON.stringify(JSON.parse(json), null, 2)
  } catch {
    return json
  }
}

const formatTime = (ms: number) => {
  if (!ms) return '-'
  if (ms < 1000) return `${ms}ms`
  return `${(ms / 1000).toFixed(2)}s`
}

const getStepTypeColor = (type: string) => {
  switch (type) {
    case 'REQUEST_RECEIVED': return 'primary'
    case 'CONTEXT_BUILT': return 'info'
    case 'RISK_CHECK': return 'warning'
    case 'AGENT_CALL': return 'success'
    case 'TOOL_CALL': return 'warning'
    case 'RAG_SEARCH': return 'info'
    case 'FINAL_RESPONSE': return 'success'
    case 'ERROR': return 'danger'
    default: return ''
  }
}

const getStepTypeLabel = (type: string) => {
  const map: Record<string, string> = {
    REQUEST_RECEIVED: '收到请求',
    CONTEXT_BUILT: '上下文构建',
    RISK_CHECK: '风险检查',
    AGENT_CALL: 'Agent 调用',
    TOOL_CALL: '工具调用',
    RAG_SEARCH: '知识库检索',
    FINAL_RESPONSE: '最终响应',
    ERROR: '异常',
  }
  return map[type] || type
}

const goBack = () => {
  router.push('/merchant/ai/traces')
}

onMounted(() => {
  fetchDetail()
})
</script>

<template>
  <div class="trace-detail-page" v-loading="loading">
    <div class="page-header">
      <el-button :icon="ArrowLeft" @click="goBack">返回列表</el-button>
      <h2>Trace 详情</h2>
    </div>

    <template v-if="trace">
      <!-- 基本信息 -->
      <el-card shadow="never" class="info-card">
        <template #header>
          <div class="card-header">
            <span>请求信息</span>
            <el-tag :type="trace.success ? 'success' : 'danger'">
              {{ trace.success ? '成功' : '失败' }}
            </el-tag>
          </div>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="Trace ID" :span="2">
            <el-text type="primary" style="font-family: monospace">{{ trace.traceId }}</el-text>
          </el-descriptions-item>
          <el-descriptions-item label="时间">{{ trace.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="耗时">{{ formatTime(trace.latencyMs) }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ trace.userId }}</el-descriptions-item>
          <el-descriptions-item label="租户ID">{{ trace.tenantId }}</el-descriptions-item>
          <el-descriptions-item label="场景">{{ trace.scene || '-' }}</el-descriptions-item>
          <el-descriptions-item label="渠道">{{ trace.channel || '-' }}</el-descriptions-item>
          <el-descriptions-item label="风险等级">
            <el-tag v-if="trace.riskLevel" :type="trace.riskLevel === 'HIGH' ? 'danger' : trace.riskLevel === 'MEDIUM' ? 'warning' : 'success'" size="small">
              {{ trace.riskLevel }}
            </el-tag>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="Token 数">{{ trace.totalTokens || 0 }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 用户输入 & 最终输出 -->
      <el-card shadow="never" class="io-card">
        <el-row :gutter="16">
          <el-col :span="12">
            <h4>用户输入</h4>
            <div class="io-content">{{ trace.userInput || '-' }}</div>
          </el-col>
          <el-col :span="12">
            <h4>最终输出</h4>
            <div class="io-content">{{ trace.finalOutput || '-' }}</div>
          </el-col>
        </el-row>
        <div v-if="trace.errorMessage" class="error-section">
          <h4>错误信息</h4>
          <div class="io-content error">{{ trace.errorMessage }}</div>
        </div>
      </el-card>

      <!-- 执行步骤时间线 -->
      <el-card shadow="never">
        <template #header>
          <span>执行步骤 ({{ steps.length }})</span>
        </template>

        <el-timeline v-if="steps.length > 0">
          <el-timeline-item
            v-for="step in steps"
            :key="step.id"
            :type="step.success ? 'success' : 'danger'"
            :icon="step.success ? Check : Close"
            :timestamp="step.createdAt"
          >
            <div class="step-card">
              <div class="step-header">
                <span class="step-index">步骤 {{ step.stepIndex + 1 }}</span>
                <el-tag :type="getStepTypeColor(step.stepType)" size="small">
                  {{ getStepTypeLabel(step.stepType) }}
                </el-tag>
                <span class="step-name">{{ step.stepName }}</span>
                <span class="step-cost">
                  <el-icon><Timer /></el-icon> {{ formatTime(step.costMs) }}
                </span>
              </div>
              <div class="step-body">
                <div class="json-block" v-if="step.inputJson && step.inputJson !== 'null'">
                  <div class="json-label">输入:</div>
                  <pre>{{ formatJson(step.inputJson) }}</pre>
                </div>
                <div class="json-block" v-if="step.outputJson && step.outputJson !== 'null'">
                  <div class="json-label">输出:</div>
                  <pre>{{ formatJson(step.outputJson) }}</pre>
                </div>
                <div v-if="step.errorMessage" class="error-block">
                  <div class="json-label">错误:</div>
                  <pre>{{ step.errorMessage }}</pre>
                </div>
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>

        <el-empty v-else description="暂无步骤记录" />
      </el-card>
    </template>
  </div>
</template>

<style scoped lang="scss">
.trace-detail-page {
  .page-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 24px;

    h2 {
      margin: 0;
      font-size: 20px;
    }
  }

  .info-card, .io-card {
    margin-bottom: 16px;
  }

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .io-content {
    background: $bg-base;
    border-radius: 8px;
    padding: 12px;
    min-height: 80px;
    white-space: pre-wrap;
    word-break: break-all;
    font-size: 14px;
    line-height: 1.6;

    &.error {
      background: #fef0f0;
      color: $danger-color;
    }
  }

  .error-section {
    margin-top: 16px;

    h4 {
      color: $danger-color;
      margin: 0 0 8px;
    }
  }

  h4 {
    margin: 0 0 8px;
    font-size: 14px;
    color: $text-primary;
  }

  .step-card {
    background: $bg-base;
    border-radius: 8px;
    padding: 12px;

    .step-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;

      .step-index {
        font-weight: 500;
      }

      .step-name {
        color: $text-regular;
        font-size: 13px;
      }

      .step-cost {
        margin-left: auto;
        color: $text-secondary;
        font-size: 12px;
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }

    .step-body {
      .json-block {
        margin-bottom: 8px;

        .json-label {
          font-size: 12px;
          color: $text-regular;
          margin-bottom: 4px;
        }

        pre {
          background: #fff;
          border: 1px solid -light;
          border-radius: 4px;
          padding: 8px;
          font-size: 12px;
          max-height: 200px;
          overflow: auto;
          margin: 0;
          white-space: pre-wrap;
          word-break: break-all;
        }
      }

      .error-block {
        pre {
          background: #fef0f0;
          border-color: #fde2e2;
          color: $danger-color;
        }
      }
    }
  }
}
</style>
