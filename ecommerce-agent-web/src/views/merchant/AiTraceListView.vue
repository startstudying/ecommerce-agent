<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Timer, Check, Close, Monitor } from '@element-plus/icons-vue'
import { getTraces } from '@/api/trace'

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

const router = useRouter()
const traces = ref<AiTrace[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 筛选条件
const filterSuccess = ref<boolean | undefined>(undefined)
const filterScene = ref('')

const fetchTraces = async () => {
  loading.value = true
  try {
    const res = await getTraces({
      page: currentPage.value,
      size: pageSize.value,
      success: filterSuccess.value,
      scene: filterScene.value || undefined,
    })
    if (res.data && res.data.code === 200) {
      const data = res.data.data
      traces.value = data.records || []
      total.value = data.total || 0
    }
  } catch (error) {
    ElMessage.error('获取 Trace 列表失败')
  } finally {
    loading.value = false
  }
}

const viewDetail = (trace: AiTrace) => {
  router.push(`/merchant/ai/traces/${trace.traceId}`)
}

const formatTime = (ms: number) => {
  if (!ms) return '-'
  if (ms < 1000) return `${ms}ms`
  return `${(ms / 1000).toFixed(2)}s`
}

const formatRiskLevel = (level: string) => {
  if (!level) return '-'
  const map: Record<string, string> = {
    LOW: '低',
    MEDIUM: '中',
    HIGH: '高',
  }
  return map[level] || level
}

const getRiskColor = (level: string) => {
  if (!level) return 'info'
  if (level === 'HIGH') return 'danger'
  if (level === 'MEDIUM') return 'warning'
  return 'success'
}

const truncate = (s: string, len: number) => {
  if (!s) return '-'
  return s.length > len ? s.substring(0, len) + '...' : s
}

const handleFilter = () => {
  currentPage.value = 1
  fetchTraces()
}

const resetFilter = () => {
  filterSuccess.value = undefined
  filterScene.value = ''
  currentPage.value = 1
  fetchTraces()
}

onMounted(() => {
  fetchTraces()
})
</script>

<template>
  <div class="trace-list-page">
    <div class="page-header">
      <h2>
        <el-icon><Monitor /></el-icon>
        AI 链路追踪
      </h2>
      <p class="subtitle">查看每次 AI 请求的完整执行链路</p>
    </div>

    <!-- 筛选栏 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" @submit.prevent="handleFilter">
        <el-form-item label="状态">
          <el-select v-model="filterSuccess" placeholder="全部" clearable style="width: 120px">
            <el-option :value="true" label="成功" />
            <el-option :value="false" label="失败" />
          </el-select>
        </el-form-item>
        <el-form-item label="场景">
          <el-input v-model="filterScene" placeholder="如 CHAT" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleFilter">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card shadow="never">
      <el-table
        v-loading="loading"
        :data="traces"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="traceId" label="Trace ID" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="时间" width="180" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="tenantId" label="租户ID" width="100" />
        <el-table-column prop="scene" label="场景" width="100" />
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
            <span><el-icon><Timer /></el-icon> {{ formatTime(row.latencyMs) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.riskLevel" :type="getRiskColor(row.riskLevel)" size="small">
              {{ formatRiskLevel(row.riskLevel) }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="userInput" label="用户输入" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            {{ truncate(row.userInput, 50) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              :icon="View"
              @click="viewDetail(row)"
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
        @current-change="fetchTraces"
      />
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.trace-list-page {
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

  .filter-card {
    margin-bottom: 16px;
  }

  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
}
</style>
