<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Search, Plus } from '@element-plus/icons-vue'
import {
  submitFeedback,
  getMerchantFeedbackList,
  getFeedbackTypes,
  type MerchantFeedback,
  type FeedbackTypeOption,
} from '@/api/merchant-feedback'

// --- 反馈类型选项 ---
const feedbackTypes = ref<FeedbackTypeOption[]>([])
const feedbackTypeMap = computed(() => {
  const map: Record<string, string> = {}
  for (const t of feedbackTypes.value) {
    map[t.value] = t.label
  }
  return map
})

const feedbackTypeTagMap: Record<string, string> = {
  ANSWER_QUALITY: '',
  MISSING_FEATURE: 'warning',
  PRODUCT_IMPORT: 'success',
  KNOWLEDGE_BASE: 'primary',
  PRICING: 'danger',
  OTHER: 'info',
}

// --- 列表数据 ---
const feedbackList = ref<MerchantFeedback[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const statusFilter = ref('')
const typeFilter = ref('')

const statusOptions = [
  { value: '', label: '全部状态' },
  { value: 'PENDING', label: '待处理' },
  { value: 'REVIEWED', label: '已审核' },
  { value: 'CLOSED', label: '已关闭' },
]

const statusMap: Record<string, { label: string; type: string }> = {
  PENDING: { label: '待处理', type: 'warning' },
  REVIEWED: { label: '已审核', type: 'success' },
  CLOSED: { label: '已关闭', type: 'info' },
}

// --- 搜索 ---
const searchKeyword = ref('')

const filteredList = computed(() => {
  const kw = searchKeyword.value.trim().toLowerCase()
  if (!kw) return feedbackList.value
  return feedbackList.value.filter(
    (f) =>
      (f.content ?? '').toLowerCase().includes(kw) ||
      (feedbackTypeMap.value[f.feedbackType] ?? '').toLowerCase().includes(kw)
  )
})

// --- 提交反馈弹窗 ---
const showSubmitDialog = ref(false)
const submitForm = ref({
  feedbackType: '',
  rating: 5,
  content: '',
  contactInfo: '',
})
const submitting = ref(false)

const openSubmitDialog = () => {
  submitForm.value = { feedbackType: '', rating: 5, content: '', contactInfo: '' }
  showSubmitDialog.value = true
}

const handleSubmit = async () => {
  if (!submitForm.value.feedbackType) {
    ElMessage.warning('请选择反馈类型')
    return
  }
  if (!submitForm.value.content.trim()) {
    ElMessage.warning('请填写反馈内容')
    return
  }
  submitting.value = true
  try {
    await submitFeedback(submitForm.value)
    ElMessage.success('反馈提交成功')
    showSubmitDialog.value = false
    fetchFeedbackList()
  } catch {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}

// --- 加载数据 ---
const fetchFeedbackTypes = async () => {
  try {
    const res = await getFeedbackTypes()
    feedbackTypes.value = res.data ?? res
  } catch {
    // fallback
  }
}

const fetchFeedbackList = async () => {
  loading.value = true
  try {
    const res = await getMerchantFeedbackList({
      page: currentPage.value,
      size: pageSize.value,
      status: statusFilter.value || undefined,
      feedbackType: typeFilter.value || undefined,
    })
    const pageData = res.data ?? res
    feedbackList.value = pageData.records ?? []
    total.value = pageData.total ?? 0
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  fetchFeedbackList()
}

onMounted(() => {
  fetchFeedbackTypes()
  fetchFeedbackList()
})
</script>

<template>
  <div class="merchant-feedback-page">
    <div class="page-header">
      <div>
        <h2>
          <el-icon><ChatDotRound /></el-icon>
          反馈建议
        </h2>
        <p class="subtitle">提交使用反馈，帮助我们改进产品</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openSubmitDialog">提交反馈</el-button>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" style="margin-bottom: 20px">
      <el-col :span="8">
        <el-card shadow="never" class="stat-card pending">
          <div class="stat-value">{{ feedbackList.filter((f) => f.status === 'PENDING').length }}</div>
          <div class="stat-label">待处理</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stat-card reviewed">
          <div class="stat-value">{{ feedbackList.filter((f) => f.status === 'REVIEWED').length }}</div>
          <div class="stat-label">已审核</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stat-card closed">
          <div class="stat-value">{{ feedbackList.filter((f) => f.status === 'CLOSED').length }}</div>
          <div class="stat-label">已关闭</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选与搜索 -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>反馈列表</span>
        </div>
      </template>
      <div style="display: flex; gap: 12px; margin-bottom: 16px">
        <el-input
          v-model="searchKeyword"
          :prefix-icon="Search"
          placeholder="搜索反馈内容..."
          clearable
          style="flex: 1"
        />
        <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width: 140px" @change="fetchFeedbackList">
          <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
        <el-select v-model="typeFilter" placeholder="全部类型" clearable style="width: 160px" @change="fetchFeedbackList">
          <el-option label="全部类型" value="" />
          <el-option v-for="t in feedbackTypes" :key="t.value" :label="t.label" :value="t.value" />
        </el-select>
      </div>

      <el-table :data="filteredList" v-loading="loading" stripe>
        <template #empty>
          <el-empty description="暂无反馈数据" />
        </template>
        <el-table-column label="反馈类型" width="120">
          <template #default="{ row }">
            <el-tag :type="(feedbackTypeTagMap[row.feedbackType] || 'info') as any" size="small">
              {{ feedbackTypeMap[row.feedbackType] || row.feedbackType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="140">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled show-score text-color="#ff9900" />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="反馈内容" min-width="250" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="(statusMap[row.status]?.type || 'info') as any" size="small">
              {{ statusMap[row.status]?.label || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contactInfo" label="联系方式" width="150" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="提交时间" width="170" />
      </el-table>

      <el-pagination
        v-if="total > pageSize"
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        class="pagination"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 提交反馈弹窗 -->
    <el-dialog v-model="showSubmitDialog" title="提交反馈" width="520px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="反馈类型" required>
          <el-select v-model="submitForm.feedbackType" placeholder="请选择反馈类型" style="width: 100%">
            <el-option v-for="t in feedbackTypes" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="评分" required>
          <el-rate v-model="submitForm.rating" show-score text-color="#ff9900" />
        </el-form-item>
        <el-form-item label="反馈内容" required>
          <el-input
            v-model="submitForm.content"
            type="textarea"
            :rows="4"
            placeholder="请详细描述您的反馈或建议..."
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="submitForm.contactInfo" placeholder="手机号或邮箱（选填，方便我们联系您）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSubmitDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.merchant-feedback-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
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

    &.pending .stat-value {
      color: $warning-color;
    }

    &.reviewed .stat-value {
      color: $primary-color;
    }

    &.closed .stat-value {
      color: $text-secondary;
    }
  }

  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
}
</style>
