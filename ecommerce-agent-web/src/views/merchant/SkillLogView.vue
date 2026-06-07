<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { List, Timer, Check, Close, View, Search, Refresh } from '@element-plus/icons-vue'
import { getSkillLogs, getAllSkills } from '@/api/skill'

interface AiSkillRunLog {
  id: number
  tenantId: number
  shopId: number
  userId: number
  skillCode: string
  skillVersion: string
  inputJson: string
  outputJson: string
  success: number
  errorMessage: string
  inputTokens: number
  outputTokens: number
  totalTokens: number
  costMs: number
  createdAt: string
}

interface SkillOption {
  skillCode: string
  skillName: string
}

const logs = ref<AiSkillRunLog[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const skillOptions = ref<SkillOption[]>([])

const filters = reactive({
  skillCode: '' as string,
  success: undefined as number | undefined,
  dateRange: [] as string[],
})

const detailVisible = ref(false)
const currentLog = ref<AiSkillRunLog | null>(null)

const fetchSkills = async () => {
  try {
    const res = await getAllSkills()
    if (res.data && res.data.code === 200) {
      skillOptions.value = res.data.data || []
    }
  } catch {
    // silent
  }
}

const fetchLogs = async () => {
  loading.value = true
  try {
    const params: Record<string, any> = {
      page: currentPage.value,
      size: pageSize.value,
    }
    if (filters.skillCode) {
      params.skillCode = filters.skillCode
    }
    if (filters.success !== undefined && filters.success !== null && filters.success !== ('' as any)) {
      params.success = filters.success
    }
    if (filters.dateRange && filters.dateRange.length === 2) {
      params.startDate = filters.dateRange[0]
      params.endDate = filters.dateRange[1]
    }

    const res = await getSkillLogs(params)
    if (res.data && res.data.code === 200) {
      logs.value = res.data.data?.records || res.data.data || []
      total.value = res.data.data?.total ?? logs.value.length
    }
  } catch {
    ElMessage.error('获取日志失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchLogs()
}

const handleReset = () => {
  filters.skillCode = ''
  filters.success = undefined
  filters.dateRange = []
  currentPage.value = 1
  fetchLogs()
}

const showDetail = (log: AiSkillRunLog) => {
  currentLog.value = log
  detailVisible.value = true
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
  if (ms == null) return '-'
  if (ms < 1000) return `${ms}ms`
  return `${(ms / 1000).toFixed(2)}s`
}

onMounted(() => {
  fetchSkills()
  fetchLogs()
})
</script>

<template>
  <div class="skill-log-page">
    <div class="page-header">
      <h2>
        <el-icon><List /></el-icon>
        Skill 执行日志
      </h2>
      <p class="subtitle">查看 Skill 执行记录、Token 消耗和运行详情</p>
    </div>

    <el-card shadow="never">
      <!-- 筛选区域 -->
      <div class="filter-bar">
        <el-select
          v-model="filters.skillCode"
          placeholder="选择 Skill"
          clearable
          filterable
          style="width: 200px"
        >
          <el-option
            v-for="skill in skillOptions"
            :key="skill.skillCode"
            :label="skill.skillName || skill.skillCode"
            :value="skill.skillCode"
          />
        </el-select>

        <el-select
          v-model="filters.success"
          placeholder="执行状态"
          clearable
          style="width: 140px"
        >
          <el-option label="全部" :value="undefined" />
          <el-option label="成功" :value="1" />
          <el-option label="失败" :value="0" />
        </el-select>

        <el-date-picker
          v-model="filters.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 280px"
        />

        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      </div>

      <!-- 日志列表 -->
      <el-table
        v-loading="loading"
        :data="logs"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="createdAt" label="执行时间" width="180" />
        <el-table-column prop="skillCode" label="Skill 名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.success === 1 ? 'success' : 'danger'" size="small">
              <el-icon v-if="row.success === 1"><Check /></el-icon>
              <el-icon v-else><Close /></el-icon>
              {{ row.success === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="耗时" width="100">
          <template #default="{ row }">
            <el-icon><Timer /></el-icon>
            {{ formatTime(row.costMs) }}
          </template>
        </el-table-column>
        <el-table-column prop="inputTokens" label="输入Token" width="110" />
        <el-table-column prop="outputTokens" label="输出Token" width="110" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              :icon="View"
              @click="showDetail(row)"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next, jumper"
        class="pagination"
        @current-change="fetchLogs"
      />
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="Skill 执行详情"
      width="750px"
      destroy-on-close
    >
      <div v-if="currentLog" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="Skill 名称">{{ currentLog.skillCode }}</el-descriptions-item>
          <el-descriptions-item label="版本">{{ currentLog.skillVersion || '-' }}</el-descriptions-item>
          <el-descriptions-item label="执行时间">{{ currentLog.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="耗时">{{ formatTime(currentLog.costMs) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="currentLog.success === 1 ? 'success' : 'danger'">
              {{ currentLog.success === 1 ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ currentLog.userId }}</el-descriptions-item>
          <el-descriptions-item label="输入Token">{{ currentLog.inputTokens ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="输出Token">{{ currentLog.outputTokens ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="总Token">{{ currentLog.totalTokens ?? '-' }}</el-descriptions-item>
        </el-descriptions>

        <h4 class="section-title">输入 JSON</h4>
        <el-input
          type="textarea"
          :model-value="formatJson(currentLog.inputJson)"
          :autosize="{ minRows: 3, maxRows: 12 }"
          readonly
        />

        <h4 class="section-title">输出 JSON</h4>
        <el-input
          type="textarea"
          :model-value="formatJson(currentLog.outputJson)"
          :autosize="{ minRows: 3, maxRows: 12 }"
          readonly
        />

        <template v-if="currentLog.errorMessage">
          <h4 class="section-title error-title">错误信息</h4>
          <el-input
            type="textarea"
            :model-value="currentLog.errorMessage"
            :autosize="{ minRows: 2, maxRows: 8 }"
            readonly
            class="error-textarea"
          />
        </template>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.skill-log-page {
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

  .filter-bar {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;
    flex-wrap: wrap;
  }

  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }

  .detail-content {
    .section-title {
      margin: 20px 0 10px;
      font-size: 15px;
      font-weight: 500;
    }

    .error-title {
      color: $danger-color;
    }

    .error-textarea {
      :deep(.el-textarea__inner) {
        color: $danger-color;
        background-color: #fef0f0;
        border-color: #fde2e2;
      }
    }
  }
}
</style>
