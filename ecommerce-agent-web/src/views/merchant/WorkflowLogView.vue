<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { List, Timer, Check, Close, View } from '@element-plus/icons-vue'
import { getWorkflowLogs, getWorkflowSteps } from '@/api/workflow'

interface WorkflowLog {
  id: number
  workflowType: string
  userInput: string
  routerResult: string
  finalResult: string
  success: boolean
  errorMessage: string
  totalCostMs: number
  createdAt: string
}

interface WorkflowStep {
  id: number
  stepIndex: number
  agentName: string
  stepType: string
  inputJson: string
  outputJson: string
  success: boolean
  errorMessage: string
  costMs: number
  createdAt: string
}

const logs = ref<WorkflowLog[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const detailVisible = ref(false)
const currentLog = ref<WorkflowLog | null>(null)
const steps = ref<WorkflowStep[]>([])
const stepsLoading = ref(false)

const fetchLogs = async () => {
  loading.value = true
  try {
    const res = await getWorkflowLogs({
      page: currentPage.value,
      size: pageSize.value,
    })
    if (res.data && res.data.code === 200) {
      logs.value = res.data.data || []
      total.value = logs.value.length
    }
  } catch (error) {
    ElMessage.error('获取日志失败')
  } finally {
    loading.value = false
  }
}

const showDetail = async (log: WorkflowLog) => {
  currentLog.value = log
  detailVisible.value = true
  stepsLoading.value = true
  try {
    const res = await getWorkflowSteps(log.id)
    if (res.data && res.data.code === 200) {
      steps.value = res.data.data || []
    }
  } catch (error) {
    ElMessage.error('获取步骤详情失败')
  } finally {
    stepsLoading.value = false
  }
}

const getStepTypeColor = (type: string) => {
  switch (type) {
    case 'ROUTER': return 'primary'
    case 'AGENT': return 'success'
    case 'TOOL': return 'warning'
    case 'SKILL': return 'info'
    case 'RAG': return 'danger'
    default: return ''
  }
}

const formatJson = (json: string) => {
  if (!json) return '{}'
  try {
    return JSON.stringify(JSON.parse(json), null, 2)
  } catch {
    return json
  }
}

const formatTime = (ms: number) => {
  if (ms < 1000) return `${ms}ms`
  return `${(ms / 1000).toFixed(2)}s`
}

onMounted(() => {
  fetchLogs()
})
</script>

<template>
  <div class="workflow-log-page">
    <div class="page-header">
      <h2>
        <el-icon><List /></el-icon>
        Workflow 执行日志
      </h2>
      <p class="subtitle">查看多 Agent 编排系统的执行记录和步骤详情</p>
    </div>

    <el-card shadow="never">
      <el-table
        v-loading="loading"
        :data="logs"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="workflowType" label="类型" width="120" />
        <el-table-column prop="userInput" label="用户输入" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.success ? 'success' : 'danger'" size="small">
              <el-icon v-if="row.success"><Check /></el-icon>
              <el-icon v-else><Close /></el-icon>
              {{ row.success ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="耗时" width="100">
          <template #default="{ row }">
            <el-icon><Timer /></el-icon>
            {{ formatTime(row.totalCostMs) }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="执行时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              :icon="View"
              @click="showDetail(row)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        class="pagination"
        @current-change="fetchLogs"
      />
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="Workflow 执行详情"
      width="800px"
      destroy-on-close
    >
      <div v-if="currentLog" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="ID">{{ currentLog.id }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ currentLog.workflowType }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="currentLog.success ? 'success' : 'danger'">
              {{ currentLog.success ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="耗时">{{ formatTime(currentLog.totalCostMs) }}</el-descriptions-item>
          <el-descriptions-item label="用户输入" :span="2">{{ currentLog.userInput }}</el-descriptions-item>
          <el-descriptions-item label="错误信息" :span="2" v-if="currentLog.errorMessage">
            <span style="color: #f56c6c">{{ currentLog.errorMessage }}</span>
          </el-descriptions-item>
        </el-descriptions>

        <h4 class="section-title">执行步骤</h4>
        <el-timeline v-loading="stepsLoading">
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
                  {{ step.stepType }}
                </el-tag>
                <span class="step-agent">{{ step.agentName }}</span>
                <span class="step-cost">{{ formatTime(step.costMs) }}</span>
              </div>
              <div class="step-body">
                <div class="json-block">
                  <div class="json-label">输入:</div>
                  <pre>{{ formatJson(step.inputJson) }}</pre>
                </div>
                <div class="json-block">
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

        <div v-if="steps.length === 0 && !stepsLoading" class="empty-steps">
          <el-empty description="暂无步骤记录" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.workflow-log-page {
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

  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }

  .detail-content {
    .section-title {
      margin: 24px 0 16px;
      font-size: 16px;
      font-weight: 500;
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

        .step-agent {
          color: $text-regular;
          font-size: 13px;
        }

        .step-cost {
          margin-left: auto;
          color: $text-secondary;
          font-size: 12px;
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

    .empty-steps {
      margin-top: 24px;
    }
  }
}
</style>
