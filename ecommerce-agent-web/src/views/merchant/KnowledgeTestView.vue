<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { searchKnowledge } from '@/api/knowledge'
import type { SearchResult } from '@/api/knowledge'

const query = ref('')
const kbId = ref<number | undefined>(undefined)
const topK = ref(5)
const loading = ref(false)
const results = ref<SearchResult[]>([])
const searched = ref(false)

const kbOptions = [
  { label: '默认知识库', value: 1 },
  { label: '售后政策库', value: 2 },
  { label: '商品说明库', value: 3 },
]

const getScoreColor = (score: number): string => {
  if (score >= 0.8) return '#67c23a'
  if (score >= 0.6) return '#e6a23c'
  return '#f56c6c'
}

const getScoreType = (score: number): 'success' | 'warning' | 'danger' => {
  if (score >= 0.8) return 'success'
  if (score >= 0.6) return 'warning'
  return 'danger'
}

const handleSearch = async () => {
  if (!query.value.trim()) {
    ElMessage.warning('请输入检索内容')
    return
  }
  loading.value = true
  searched.value = false
  try {
    const res: any = await searchKnowledge(query.value.trim(), kbId.value, topK.value)
    results.value = res.data || []
    searched.value = true
  } catch {
    results.value = []
    searched.value = true
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="knowledge-test-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>检索测试</span>
        </div>
      </template>

      <div class="search-form">
        <el-input
          v-model="query"
          placeholder="请输入检索内容"
          clearable
          @keyup.enter="handleSearch"
          style="width: 360px"
        />
        <el-select v-model="kbId" placeholder="选择知识库" clearable style="width: 180px">
          <el-option
            v-for="opt in kbOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>
        <el-button type="primary" :icon="Search" :loading="loading" @click="handleSearch">
          检索
        </el-button>
      </div>
    </el-card>

    <el-card v-if="searched" class="result-card" v-loading="loading">
      <template #header>
        <span>检索结果 ({{ results.length }} 条)</span>
      </template>

      <div v-if="results.length > 0" class="result-list">
        <el-card
          v-for="(item, index) in results"
          :key="index"
          shadow="never"
          class="result-item"
        >
          <div class="result-header">
            <span class="doc-name">{{ item.docName }}</span>
            <el-tag :type="getScoreType(item.score)" size="small">
              匹配度 {{ (item.score * 100).toFixed(1) }}%
            </el-tag>
          </div>
          <div class="result-meta" v-if="item.pageNo || item.sectionTitle">
            <span v-if="item.pageNo">第 {{ item.pageNo }} 页</span>
            <span v-if="item.sectionTitle">{{ item.sectionTitle }}</span>
          </div>
          <div class="result-content">
            {{ item.chunkContent.length > 300 ? item.chunkContent.slice(0, 300) + '...' : item.chunkContent }}
          </div>
        </el-card>
      </div>

      <el-empty v-else description="未找到相关结果" />
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.knowledge-test-page {
  .search-form {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
  }

  .result-card {
    margin-top: 24px;
  }

  .result-list {
    display: flex;
    flex-direction: column;
    gap: 16px;

    .result-item {
      :deep(.el-card__body) {
        padding: 16px;
      }

      .result-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;

        .doc-name {
          font-size: 15px;
          font-weight: 600;
          color: $text-primary;
        }
      }

      .result-meta {
        display: flex;
        gap: 12px;
        margin-bottom: 8px;
        font-size: 12px;
        color: $text-secondary;
      }

      .result-content {
        font-size: 14px;
        color: $text-regular;
        line-height: 1.6;
        white-space: pre-wrap;
      }
    }
  }
}
</style>
