<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ChatDotRound, Search } from '@element-plus/icons-vue'
import { getFeedbacks } from '@/api/eval'

interface Feedback {
  id: number
  traceId: string
  userId: number
  rating: number
  feedbackType: string
  feedbackText: string
  createdAt: string
}

const feedbackList = ref<Feedback[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const ratingDist = ref({ positive: 0, neutral: 0, negative: 0 })

const feedbackTypeMap: Record<string, { label: string; type: 'success' | 'warning' | 'info' | 'danger' }> = {
  ACCURACY: { label: '准确性', type: 'primary' as unknown as 'success' },
  HELPFULNESS: { label: '有用性', type: 'success' },
  SAFETY: { label: '安全性', type: 'danger' },
  OTHER: { label: '其他', type: 'info' },
}

const searchKeyword = ref('')
const feedbackTypeFilter = ref('')

const filteredFeedbacks = computed(() => {
  const kw = searchKeyword.value.trim().toLowerCase()
  const ft = feedbackTypeFilter.value
  return feedbackList.value.filter(f => {
    const matchKw = !kw || (f.feedbackText ?? '').toLowerCase().includes(kw) || (f.traceId ?? '').toLowerCase().includes(kw)
    const matchType = !ft || f.feedbackType === ft
    return matchKw && matchType
  })
})

const fetchFeedbacks = async () => {
  loading.value = true
  try {
    const res = await getFeedbacks({ page: currentPage.value, size: pageSize.value })
    const pageData = res.data ?? res
    feedbackList.value = pageData.records ?? pageData
    total.value = pageData.total ?? feedbackList.value.length

    // Calculate rating distribution
    ratingDist.value = { positive: 0, neutral: 0, negative: 0 }
    for (const fb of feedbackList.value) {
      if (fb.rating >= 4) ratingDist.value.positive++
      else if (fb.rating >= 3) ratingDist.value.neutral++
      else ratingDist.value.negative++
    }
  } catch { /* handled by interceptor */ } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchFeedbacks()
})
</script>

<template>
  <div class="feedback-page">
    <div class="page-header">
      <h2>
        <el-icon><ChatDotRound /></el-icon>
        用户反馈
      </h2>
      <p class="subtitle">查看用户对 AI 回复的反馈评价</p>
    </div>

    <el-row :gutter="16" style="margin-bottom: 20px;">
      <el-col :span="8">
        <el-card shadow="never" class="stat-card positive">
          <div class="stat-value">{{ ratingDist.positive }}</div>
          <div class="stat-label">好评 (4-5星)</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stat-card neutral">
          <div class="stat-value">{{ ratingDist.neutral }}</div>
          <div class="stat-label">中评 (3星)</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stat-card negative">
          <div class="stat-value">{{ ratingDist.negative }}</div>
          <div class="stat-label">差评 (1-2星)</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>反馈列表</span>
        </div>
      </template>
      <div style="display: flex; gap: 12px; margin-bottom: 16px;">
        <el-input v-model="searchKeyword" :prefix-icon="Search" placeholder="搜索反馈内容/Trace ID..." clearable style="flex: 1;" />
        <el-select v-model="feedbackTypeFilter" placeholder="全部类型" clearable style="width: 160px;">
          <el-option label="全部类型" value="" />
          <el-option v-for="(v, k) in feedbackTypeMap" :key="k" :label="v.label" :value="k" />
        </el-select>
      </div>
      <el-table :data="filteredFeedbacks" v-loading="loading" stripe>
        <template #empty>
          <el-empty description="暂无反馈数据" />
        </template>
        <el-table-column prop="traceId" label="Trace ID" min-width="180" show-overflow-tooltip />
        <el-table-column prop="userId" label="用户ID" width="90" />
        <el-table-column label="评分" width="140">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled show-score text-color="#ff9900" />
          </template>
        </el-table-column>
        <el-table-column label="反馈类型" width="100">
          <template #default="{ row }">
            <el-tag :type="(feedbackTypeMap[row.feedbackType]?.type || 'info') as any" size="small">
              {{ feedbackTypeMap[row.feedbackType]?.label || row.feedbackType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="feedbackText" label="反馈内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="创建时间" width="170" />
      </el-table>
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        class="pagination"
        @current-change="fetchFeedbacks"
      />
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.feedback-page {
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

    &.positive .stat-value { color: $success-color; }
    &.neutral .stat-value { color: $warning-color; }
    &.negative .stat-value { color: $danger-color; }
  }

  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
}
</style>
