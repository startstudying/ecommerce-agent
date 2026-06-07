<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Refresh, Search, View } from '@element-plus/icons-vue'
import { getToolLogs, getToolLogDetail } from '@/api/agent'
import type { ToolLog } from '@/types'

const loading = ref(false)
const logs = ref<ToolLog[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')

const detailDialogVisible = ref(false)
const currentLog = ref<ToolLog | null>(null)

const fetchLogs = async () => {
  loading.value = true
  try {
    const res: any = await getToolLogs({
      page: page.value,
      size: pageSize.value,
      toolName: searchKeyword.value || undefined,
    })
    logs.value = res.data.list
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('获取工具日志失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  fetchLogs()
}

const viewDetail = async (log: ToolLog) => {
  try {
    const res: any = await getToolLogDetail(log.id)
    currentLog.value = res.data
    detailDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取日志详情失败')
  }
}

const formatJson = (data: any): string => {
  try {
    return JSON.stringify(data, null, 2)
  } catch {
    return String(data)
  }
}

onMounted(() => {
  fetchLogs()
})
</script>

<template>
  <div class="agent-log-view">
    <!-- 头部 -->
    <header class="page-header">
      <el-button text @click="$router.push('/admin')">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2>工具调用日志</h2>
      <div class="spacer"></div>
    </header>

    <!-- 主内容 -->
    <div class="log-content">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索工具名称"
          clearable
          style="width: 300px"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
        <el-button @click="fetchLogs">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>

      <!-- 日志表格 -->
      <el-table :data="logs" v-loading="loading" stripe class="log-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="toolName" label="工具名称" width="150"
          >
          <template #default="{ row }">
            <el-tag type="primary">{{ row.toolName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="input" label="输入参数" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="json-preview">{{ formatJson(row.input) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="success" label="状态" width="100"
          >
          <template #default="{ row }">
            <el-tag :type="row.success ? 'success' : 'danger'"
              >
              {{ row.success ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="耗时" width="100"
          >
          <template #default="{ row }">
            <span :class="{ 'slow': row.duration > 1000 }"
              >
              {{ row.duration }}ms
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="timestamp" label="调用时间" width="180"
          >
          <template #default="{ row }">
            {{ new Date(row.timestamp).toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right"
          >
          <template #default="{ row }">
            <el-button link type="primary" @click="viewDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next"
        class="pagination"
        @change="fetchLogs"
      />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="日志详情"
      width="800px"
      destroy-on-close
    >
      <div v-if="currentLog" class="log-detail"
        >
        <div class="detail-section"
          >
          <h4>基本信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="ID">{{ currentLog.id }}</el-descriptions-item>
            <el-descriptions-item label="工具名称">
              <el-tag type="primary">{{ currentLog.toolName }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="currentLog.success ? 'success' : 'danger'"
                >
                {{ currentLog.success ? '成功' : '失败' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="耗时">{{ currentLog.duration }}ms</el-descriptions-item>
            <el-descriptions-item label="调用时间" :span="2"
              >
              {{ new Date(currentLog.timestamp).toLocaleString() }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section"
          >
          <h4>输入参数</h4>
          <pre class="json-block">{{ formatJson(currentLog.input) }}</pre>
        </div>

        <div v-if="currentLog.output" class="detail-section"
          >
          <h4>输出结果</h4>
          <pre class="json-block">{{ formatJson(currentLog.output) }}</pre>
        </div>

        <div v-if="currentLog.error" class="detail-section"
          >
          <h4>错误信息</h4>
          <pre class="json-block error">{{ currentLog.error }}</pre>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.agent-log-view {
  min-height: 100vh;
  background: #f5f5f5;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e5e5e5;

  h2 {
    margin: 0;
    font-size: 18px;
    font-weight: 500;
  }

  .spacer {
    flex: 1;
  }
}

.log-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

.search-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.log-table {
  background: #fff;
  border-radius: 12px;

  .json-preview {
    font-family: monospace;
    font-size: 12px;
    color: $text-regular;
  }

  .slow {
    color: $warning-color;
    font-weight: bold;
  }
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.log-detail {
  .detail-section {
    margin-bottom: 24px;

    &:last-child {
      margin-bottom: 0;
    }

    h4 {
      margin: 0 0 12px;
      font-size: 16px;
      font-weight: 500;
      color: $text-primary;
    }
  }

  .json-block {
    background: #f5f5f5;
    padding: 16px;
    border-radius: 8px;
    font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
    font-size: 13px;
    line-height: 1.6;
    overflow-x: auto;
    white-space: pre-wrap;
    word-break: break-all;

    &.error {
      background: #fef0f0;
      color: $danger-color;
    }
  }
}
</style>
