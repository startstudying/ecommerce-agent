<template>
  <div class="system-alert-view">
    <div class="page-header">
      <h2>系统告警</h2>
      <div class="header-actions">
        <el-tag :type="activeCount > 0 ? 'danger' : 'success'" size="large">
          {{ activeCount > 0 ? `${activeCount} 条活跃告警` : '无活跃告警' }}
        </el-tag>
        <el-button @click="fetchAlerts" :icon="Refresh">刷新</el-button>
      </div>
    </div>

    <!-- 筛选条件 -->
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部" clearable @change="fetchAlerts">
            <el-option label="活跃" value="ACTIVE" />
            <el-option label="已解决" value="RESOLVED" />
            <el-option label="已忽略" value="IGNORED" />
          </el-select>
        </el-form-item>
        <el-form-item label="级别">
          <el-select v-model="filterForm.level" placeholder="全部" clearable @change="fetchAlerts">
            <el-option label="信息" value="INFO" />
            <el-option label="警告" value="WARNING" />
            <el-option label="严重" value="CRITICAL" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 告警列表 -->
    <el-table :data="alerts" v-loading="loading" stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="level" label="级别" width="100">
        <template #default="{ row }">
          <el-tag :type="levelTagType(row.level)">{{ levelLabel(row.level) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="alertType" label="类型" width="150">
        <template #default="{ row }">
          {{ alertTypeLabel(row.alertType) }}
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column prop="handledBy" label="处理人" width="120" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 'ACTIVE'">
            <el-button size="small" type="success" @click="handleResolve(row)">解决</el-button>
            <el-button size="small" type="info" @click="handleIgnore(row)">忽略</el-button>
          </template>
          <span v-else class="text-muted">已处理</span>
        </template>
      </el-table-column>
    </el-table>

    <!-- 告警详情对话框 -->
    <el-dialog v-model="detailVisible" title="告警详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="标题">{{ currentAlert?.title }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ alertTypeLabel(currentAlert?.alertType || '') }}</el-descriptions-item>
        <el-descriptions-item label="级别">
          <el-tag :type="levelTagType(currentAlert?.level || '')">{{ levelLabel(currentAlert?.level || '') }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="详情">{{ currentAlert?.content || '无' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentAlert?.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { listAlerts, getAlertStats, handleAlert, type SystemAlert } from '@/api/system-alert'

const alerts = ref<SystemAlert[]>([])
const loading = ref(false)
const activeCount = ref(0)
const detailVisible = ref(false)
const currentAlert = ref<SystemAlert | null>(null)

const filterForm = ref({
  status: '',
  level: ''
})

const fetchAlerts = async () => {
  loading.value = true
  try {
    const res: any = await listAlerts(filterForm.value)
    alerts.value = res.data || []
  } catch (error) {
    ElMessage.error('获取告警列表失败')
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    const res: any = await getAlertStats()
    activeCount.value = res.data?.activeCount || 0
  } catch (error) {
    // ignore
  }
}

const levelTagType = (level: string) => {
  const map: Record<string, string> = { INFO: 'info', WARNING: 'warning', CRITICAL: 'danger' }
  return map[level] || 'info'
}

const levelLabel = (level: string) => {
  const map: Record<string, string> = { INFO: '信息', WARNING: '警告', CRITICAL: '严重' }
  return map[level] || level
}

const alertTypeLabel = (type: string) => {
  const map: Record<string, string> = {
    MODEL_FAILURE: '模型调用失败',
    TOOL_FAILURE: '工具调用失败',
    RISK_EVENT: '风险事件',
    TOKEN_ANOMALY: 'Token 异常',
    DB_ERROR: '数据库异常',
    REDIS_ERROR: 'Redis 异常'
  }
  return map[type] || type
}

const statusTagType = (status: string) => {
  const map: Record<string, string> = { ACTIVE: 'danger', RESOLVED: 'success', IGNORED: 'info' }
  return map[status] || 'info'
}

const statusLabel = (status: string) => {
  const map: Record<string, string> = { ACTIVE: '活跃', RESOLVED: '已解决', IGNORED: '已忽略' }
  return map[status] || status
}

const handleResolve = async (alert: SystemAlert) => {
  try {
    await ElMessageBox.confirm('确认将此告警标记为已解决？', '确认')
    await handleAlert(alert.id, 'RESOLVED', 'admin')
    ElMessage.success('已解决')
    fetchAlerts()
    fetchStats()
  } catch (error) {
    // cancelled
  }
}

const handleIgnore = async (alert: SystemAlert) => {
  try {
    await ElMessageBox.confirm('确认忽略此告警？', '确认')
    await handleAlert(alert.id, 'IGNORED', 'admin')
    ElMessage.success('已忽略')
    fetchAlerts()
    fetchStats()
  } catch (error) {
    // cancelled
  }
}

onMounted(() => {
  fetchAlerts()
  fetchStats()
})
</script>

<style scoped>
.system-alert-view {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.filter-card {
  margin-bottom: 16px;
}

.text-muted {
  color: $text-secondary;
  font-size: 12px;
}
</style>
