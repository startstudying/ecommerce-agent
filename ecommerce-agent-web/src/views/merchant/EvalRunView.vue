<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { DataLine, Plus, View, Search } from '@element-plus/icons-vue'
import { getEvalRuns, createEvalRun, getEvalRunDetail, getEvalResults, getEvalDatasets } from '@/api/eval'

interface EvalRun {
  id: number
  code: string
  runName: string
  datasetCode: string
  targetType: string
  targetCode: string
  modelCode: string
  promptCode: string
  status: string
  totalSamples: number
  passedCount: number
  failedCount: number
  score: number
  createdAt: string
  finishedAt: string
}

interface EvalResult {
  id: number
  sampleIndex: number
  input: string
  expectedOutput: string
  actualOutput: string
  expectedIntent: string
  actualIntent: string
  expectedTool: string
  actualTool: string
  score: number
  passed: boolean
  reason: string
  traceId: string
}

const runList = ref<EvalRun[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const createDialogVisible = ref(false)
const createRef = ref()
const createForm = ref({
  runName: '',
  datasetCode: '',
  targetType: 'MODEL',
  targetCode: '',
  modelCode: '',
  promptCode: '',
})
const createRules = {
  runName: [{ required: true, message: '请输入运行名称', trigger: 'blur' }],
  datasetCode: [{ required: true, message: '请选择数据集', trigger: 'change' }],
}

const datasetOptions = ref<Array<{ code: string; name: string }>>([])

const detailDrawerVisible = ref(false)
const currentRun = ref<EvalRun | null>(null)
const resultList = ref<EvalResult[]>([])
const resultLoading = ref(false)

const statusMap: Record<string, { label: string; type: 'success' | 'danger' | 'warning' | 'info' }> = {
  PENDING: { label: '等待中', type: 'info' },
  RUNNING: { label: '运行中', type: 'warning' },
  COMPLETED: { label: '已完成', type: 'success' },
  FAILED: { label: '失败', type: 'danger' },
}

const searchKeyword = ref('')
const statusFilter = ref('')

const filteredRuns = computed(() => {
  const kw = searchKeyword.value.trim().toLowerCase()
  const sf = statusFilter.value
  return runList.value.filter(r => {
    const matchKw = !kw || r.runName.toLowerCase().includes(kw) || r.datasetCode.toLowerCase().includes(kw) || r.targetCode.toLowerCase().includes(kw)
    const matchStatus = !sf || r.status === sf
    return matchKw && matchStatus
  })
})

const fetchRuns = async () => {
  loading.value = true
  try {
    const res = await getEvalRuns({ page: currentPage.value, size: pageSize.value })
    const pageData = res.data ?? res
    runList.value = pageData.records ?? pageData
    total.value = pageData.total ?? runList.value.length
  } catch { /* handled by interceptor */ } finally {
    loading.value = false
  }
}

const fetchDatasets = async () => {
  try {
    const res = await getEvalDatasets()
    datasetOptions.value = res.data ?? res
  } catch { /* handled by interceptor */ }
}

const handleCreate = () => {
  createForm.value = { runName: '', datasetCode: '', targetType: 'MODEL', targetCode: '', modelCode: '', promptCode: '' }
  createDialogVisible.value = true
}

const handleSubmitCreate = async () => {
  const valid = await createRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await createEvalRun(createForm.value)
    ElMessage.success('评估运行已创建')
    createDialogVisible.value = false
    fetchRuns()
  } catch { /* handled by interceptor */ }
}

const openDetail = async (row: EvalRun) => {
  currentRun.value = row
  detailDrawerVisible.value = true
  resultLoading.value = true
  try {
    const [detailRes, resultRes] = await Promise.all([
      getEvalRunDetail(row.code),
      getEvalResults(row.code),
    ])
    currentRun.value = detailRes.data ?? detailRes
    resultList.value = resultRes.data ?? resultRes
  } catch { /* handled by interceptor */ } finally {
    resultLoading.value = false
  }
}

// --- Auto-refresh for RUNNING runs ---
const hasRunningRuns = computed(() => runList.value.some((r) => r.status === 'RUNNING'))
const pollTimer = ref<ReturnType<typeof setInterval> | null>(null)

const refreshDetailForRunning = async () => {
  if (!detailDrawerVisible.value || !currentRun.value || currentRun.value.status !== 'RUNNING') return
  try {
    const [detailRes, resultRes] = await Promise.all([
      getEvalRunDetail(currentRun.value.code),
      getEvalResults(currentRun.value.code),
    ])
    currentRun.value = detailRes.data ?? detailRes
    resultList.value = resultRes.data ?? resultRes
  } catch { /* handled by interceptor */ }
}

const startPolling = () => {
  if (pollTimer.value) return
  pollTimer.value = setInterval(() => {
    fetchRuns()
    refreshDetailForRunning()
  }, 5000)
}

const stopPolling = () => {
  if (pollTimer.value) {
    clearInterval(pollTimer.value)
    pollTimer.value = null
  }
}

watch(hasRunningRuns, (running) => {
  if (running) {
    startPolling()
  } else {
    stopPolling()
  }
})

const handleVisibilityChange = () => {
  if (document.hidden) {
    stopPolling()
  } else if (hasRunningRuns.value) {
    startPolling()
  }
}

onMounted(() => {
  fetchRuns()
  fetchDatasets()
  document.addEventListener('visibilitychange', handleVisibilityChange)
})

onUnmounted(() => {
  stopPolling()
  document.removeEventListener('visibilitychange', handleVisibilityChange)
})
</script>

<template>
  <div class="eval-run-page">
    <div class="page-header">
      <h2>
        <el-icon><DataLine /></el-icon>
        评估运行
        <el-tag v-if="hasRunningRuns" type="warning" size="small" effect="plain" class="auto-refresh-tag">
          <span class="pulse-dot"></span> 实时刷新中
        </el-tag>
      </h2>
      <p class="subtitle">创建和查看评估运行结果</p>
    </div>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>运行列表</span>
          <el-button type="primary" :icon="Plus" @click="handleCreate">创建运行</el-button>
        </div>
      </template>
      <div style="display: flex; gap: 12px; margin-bottom: 16px;">
        <el-input v-model="searchKeyword" :prefix-icon="Search" placeholder="搜索运行名称/数据集/目标..." clearable style="flex: 1;" />
        <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width: 160px;">
          <el-option label="全部状态" value="" />
          <el-option v-for="(v, k) in statusMap" :key="k" :label="v.label" :value="k" />
        </el-select>
      </div>
      <el-table :data="filteredRuns" v-loading="loading" stripe>
        <template #empty>
          <el-empty description="暂无评估运行" />
        </template>
        <el-table-column prop="runName" label="运行名称" min-width="140" />
        <el-table-column prop="datasetCode" label="数据集" min-width="120" />
        <el-table-column prop="targetType" label="目标类型" width="100" />
        <el-table-column prop="targetCode" label="目标编码" min-width="120" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type || 'info'" size="small">
              {{ statusMap[row.status]?.label || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="通过率" width="120">
          <template #default="{ row }">
            <span v-if="row.totalSamples > 0">
              {{ row.passedCount }}/{{ row.totalSamples }}
              <span style="color: #909399; font-size: 12px;">
                ({{ Math.round((row.passedCount / row.totalSamples) * 100) }}%)
              </span>
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="得分" width="80">
          <template #default="{ row }">
            <span v-if="row.score != null">{{ row.score.toFixed(1) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openDetail(row)">
              <el-icon><View /></el-icon> 详情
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
        @current-change="fetchRuns"
      />
    </el-card>

    <!-- 创建运行对话框 -->
    <el-dialog v-model="createDialogVisible" title="创建评估运行" width="560px" destroy-on-close>
      <el-form ref="createRef" :model="createForm" :rules="createRules" label-width="100px">
        <el-form-item label="运行名称" prop="runName">
          <el-input v-model="createForm.runName" placeholder="如 第一轮回归测试" />
        </el-form-item>
        <el-form-item label="数据集" prop="datasetCode">
          <el-select v-model="createForm.datasetCode" placeholder="选择数据集" style="width: 100%">
            <el-option v-for="ds in datasetOptions" :key="ds.code" :label="`${ds.name} (${ds.code})`" :value="ds.code" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标类型">
          <el-select v-model="createForm.targetType" style="width: 100%">
            <el-option label="模型" value="MODEL" />
            <el-option label="Prompt" value="PROMPT" />
            <el-option label="Agent" value="AGENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标编码">
          <el-input v-model="createForm.targetCode" placeholder="目标编码" />
        </el-form-item>
        <el-form-item label="模型编码">
          <el-input v-model="createForm.modelCode" placeholder="可选" />
        </el-form-item>
        <el-form-item label="Prompt 编码">
          <el-input v-model="createForm.promptCode" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitCreate">创建并运行</el-button>
      </template>
    </el-dialog>

    <!-- 运行详情抽屉 -->
    <el-drawer v-model="detailDrawerVisible" :title="`运行详情 - ${currentRun?.runName || ''}`" size="800px" destroy-on-close>
      <div v-loading="resultLoading">
        <el-descriptions :column="2" border size="small" style="margin-bottom: 20px;">
          <el-descriptions-item label="运行编码">{{ currentRun?.code }}</el-descriptions-item>
          <el-descriptions-item label="数据集">{{ currentRun?.datasetCode }}</el-descriptions-item>
          <el-descriptions-item label="目标类型">{{ currentRun?.targetType }}</el-descriptions-item>
          <el-descriptions-item label="目标编码">{{ currentRun?.targetCode }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusMap[currentRun?.status || '']?.type || 'info'" size="small">
              {{ statusMap[currentRun?.status || '']?.label || currentRun?.status }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="得分">
            {{ currentRun?.score?.toFixed(1) ?? '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentRun?.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ currentRun?.finishedAt || '-' }}</el-descriptions-item>
        </el-descriptions>

        <h4 style="margin: 0 0 12px; font-size: 15px;">评估结果</h4>
        <el-table :data="resultList" stripe size="small">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="input" label="输入" min-width="140" show-overflow-tooltip />
          <el-table-column prop="expectedOutput" label="期望输出" min-width="120" show-overflow-tooltip />
          <el-table-column prop="actualOutput" label="实际输出" min-width="120" show-overflow-tooltip />
          <el-table-column label="意图" min-width="140">
            <template #header>
              <span>意图 (期望/实际)</span>
            </template>
            <template #default="{ row }">
              <div style="font-size: 12px;">
                <div>期望: {{ row.expectedIntent || '-' }}</div>
                <div>实际: {{ row.actualIntent || '-' }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="工具" min-width="140">
            <template #header>
              <span>工具 (期望/实际)</span>
            </template>
            <template #default="{ row }">
              <div style="font-size: 12px;">
                <div>期望: {{ row.expectedTool || '-' }}</div>
                <div>实际: {{ row.actualTool || '-' }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="score" label="得分" width="70" />
          <el-table-column label="通过" width="70">
            <template #default="{ row }">
              <el-tag :type="row.passed ? 'success' : 'danger'" size="small">
                {{ row.passed ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="Trace" width="100">
            <template #default="{ row }">
              <router-link v-if="row.traceId" :to="`/merchant/ai/traces/${row.traceId}`" style="font-size: 12px;">
                查看
              </router-link>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="原因" min-width="120" show-overflow-tooltip />
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<style scoped lang="scss">
.eval-run-page {
  .page-header {
    margin-bottom: 24px;

    h2 {
      display: flex;
      align-items: center;
      gap: 8px;
      margin: 0 0 8px;
      font-size: 20px;
    }

    .auto-refresh-tag {
      margin-left: 4px;
      display: inline-flex;
      align-items: center;
      gap: 4px;
    }

    .pulse-dot {
      display: inline-block;
      width: 6px;
      height: 6px;
      border-radius: 50%;
      background-color: $success-color;
      animation: pulse 1.5s ease-in-out infinite;
    }

    @keyframes pulse {
      0%, 100% { opacity: 1; }
      50% { opacity: 0.3; }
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
  }

  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
}
</style>
