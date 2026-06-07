<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { List, Timer, Check, Close, View, Loading } from '@element-plus/icons-vue'

interface A2aTask {
  id: number
  taskId: string
  clientName: string
  skillId: string
  status: string
  inputJson: string
  resultJson: string
  errorMessage: string
  createdAt: string
  updatedAt: string
}

const tasks = ref<A2aTask[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const filterSkillId = ref('')
const filterStatus = ref('')

const detailVisible = ref(false)
const currentTask = ref<A2aTask | null>(null)

const skillOptions = [
  { value: '', label: '全部' },
  { value: 'ecommerce.product_recommendation', label: '商品推荐' },
  { value: 'ecommerce.order_query', label: '订单查询' },
  { value: 'ecommerce.logistics_query', label: '物流查询' },
  { value: 'ecommerce.after_sale_consult', label: '售后咨询' },
  { value: 'ecommerce.knowledge_qa', label: '知识库问答' },
  { value: 'ecommerce.marketing_copy', label: '营销文案' },
]

const statusOptions = [
  { value: '', label: '全部' },
  { value: 'SUBMITTED', label: '已提交' },
  { value: 'WORKING', label: '执行中' },
  { value: 'COMPLETED', label: '已完成' },
  { value: 'FAILED', label: '失败' },
  { value: 'CANCELLED', label: '已取消' },
]

const fetchTasks = async () => {
  loading.value = true
  try {
    // 使用通用 request，A2A 任务查询走商户后台 API
    const { default: request } = await import('@/utils/request')
    const params: any = {
      page: currentPage.value,
      size: pageSize.value,
    }
    if (filterSkillId.value) params.skillId = filterSkillId.value
    if (filterStatus.value) params.status = filterStatus.value
    const res = await request.get('/a2a/tasks', { params })
    if (res.data && res.data.code === 200) {
      tasks.value = res.data.data || []
      total.value = tasks.value.length
    }
  } catch {
    ElMessage.error('获取任务列表失败')
  } finally {
    loading.value = false
  }
}

const showDetail = (task: A2aTask) => {
  currentTask.value = task
  detailVisible.value = true
}

const getStatusType = (status: string) => {
  switch (status) {
    case 'COMPLETED': return 'success'
    case 'FAILED': return 'danger'
    case 'WORKING': return 'warning'
    case 'SUBMITTED': return 'info'
    case 'CANCELLED': return 'info'
    default: return ''
  }
}

const getStatusLabel = (status: string) => {
  switch (status) {
    case 'SUBMITTED': return '已提交'
    case 'WORKING': return '执行中'
    case 'COMPLETED': return '已完成'
    case 'FAILED': return '失败'
    case 'CANCELLED': return '已取消'
    default: return status
  }
}

const getStatusIcon = (status: string) => {
  switch (status) {
    case 'COMPLETED': return Check
    case 'FAILED': return Close
    case 'WORKING': return Loading
    default: return Timer
  }
}

const getSkillName = (skillId: string) => {
  const found = skillOptions.find(s => s.value === skillId)
  return found ? found.label : skillId
}

const formatJson = (json: string) => {
  if (!json) return '{}'
  try {
    return JSON.stringify(JSON.parse(json), null, 2)
  } catch {
    return json
  }
}

onMounted(() => {
  fetchTasks()
})
</script>

<template>
  <div class="a2a-task-page">
    <div class="page-header">
      <h2>
        <el-icon><List /></el-icon>
        A2A 任务日志
      </h2>
      <p class="subtitle">查看外部 Agent 调用记录和执行结果</p>
    </div>

    <!-- 筛选 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true">
        <el-form-item label="Skill">
          <el-select v-model="filterSkillId" placeholder="全部" clearable @change="fetchTasks">
            <el-option v-for="opt in skillOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterStatus" placeholder="全部" clearable @change="fetchTasks">
            <el-option v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchTasks">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="tasks" stripe>
        <el-table-column prop="taskId" label="任务 ID" width="120" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="task-id">{{ row.taskId?.substring(0, 8) }}...</span>
          </template>
        </el-table-column>
        <el-table-column prop="clientName" label="客户端" width="120" />
        <el-table-column label="Skill" min-width="180">
          <template #default="{ row }">
            <span>{{ getSkillName(row.skillId) }}</span>
            <span class="skill-id-text">{{ row.skillId }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              <el-icon :is="getStatusIcon(row.status)" style="margin-right: 4px;" />
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" :icon="View" @click="showDetail(row)">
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
        @current-change="fetchTasks"
      />
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="A2A 任务详情" width="700px" destroy-on-close>
      <div v-if="currentTask" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="任务 ID">{{ currentTask.taskId }}</el-descriptions-item>
          <el-descriptions-item label="客户端">{{ currentTask.clientName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="Skill">{{ currentTask.skillId }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentTask.status)">
              {{ getStatusLabel(currentTask.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentTask.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ currentTask.updatedAt }}</el-descriptions-item>
        </el-descriptions>

        <h4 class="section-title">输入参数</h4>
        <div class="json-block">
          <pre>{{ formatJson(currentTask.inputJson) }}</pre>
        </div>

        <h4 class="section-title">执行结果</h4>
        <div class="json-block">
          <pre>{{ formatJson(currentTask.resultJson) }}</pre>
        </div>

        <div v-if="currentTask.errorMessage">
          <h4 class="section-title">错误信息</h4>
          <div class="json-block error">
            <pre>{{ currentTask.errorMessage }}</pre>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.a2a-task-page {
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

  .task-id {
    font-family: monospace;
    font-size: 12px;
    color: $primary-color;
  }

  .skill-id-text {
    display: block;
    font-size: 11px;
    color: $text-secondary;
  }

  .detail-content {
    .section-title {
      margin: 20px 0 12px;
      font-size: 15px;
      font-weight: 500;
    }

    .json-block {
      pre {
        background: $bg-base;
        border: 1px solid -light;
        border-radius: 4px;
        padding: 12px;
        font-size: 12px;
        max-height: 300px;
        overflow: auto;
        margin: 0;
      }

      &.error pre {
        background: #fef0f0;
        border-color: #fde2e2;
        color: $danger-color;
      }
    }
  }
}
</style>
