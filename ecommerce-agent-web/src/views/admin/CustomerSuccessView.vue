<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowLeft, TrendCharts, Refresh, Plus } from '@element-plus/icons-vue'
import { getRecordList, getPendingFollowUps, updateRecord, createRecord } from '@/api/customer-success'
import type { CustomerSuccessRecord } from '@/api/customer-success'

const loading = ref(false)
const records = ref<CustomerSuccessRecord[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 20
const churnFilter = ref<number | undefined>(undefined)
const intentFilter = ref<number | undefined>(undefined)

// 待跟进
const pendingFollowUps = ref<CustomerSuccessRecord[]>([])
const pendingLoading = ref(false)

// 编辑弹窗
const dialogVisible = ref(false)
const editForm = ref<Partial<CustomerSuccessRecord>>({})
const isCreate = ref(false)

const fetchRecords = async () => {
  loading.value = true
  try {
    const res: any = await getRecordList(page.value, pageSize, churnFilter.value, intentFilter.value)
    const data = res.data ?? res
    records.value = data.records ?? []
    total.value = data.total ?? 0
  } catch {
    ElMessage.error('获取记录失败')
  } finally {
    loading.value = false
  }
}

const fetchPending = async () => {
  pendingLoading.value = true
  try {
    const res: any = await getPendingFollowUps(10)
    pendingFollowUps.value = res.data ?? res ?? []
  } catch {
    // ignore
  } finally {
    pendingLoading.value = false
  }
}

const handlePageChange = (p: number) => {
  page.value = p
  fetchRecords()
}

const openEdit = (record: CustomerSuccessRecord) => {
  isCreate.value = false
  editForm.value = { ...record }
  dialogVisible.value = true
}

const openCreate = () => {
  isCreate.value = true
  editForm.value = {
    tenantId: undefined as any,
    industry: '',
    trialGoal: '',
    followUpNote: '',
    intentLevel: 3,
    churnRisk: 1,
    isActive: false,
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (isCreate.value) {
      await createRecord(editForm.value)
      ElMessage.success('创建成功')
    } else {
      await updateRecord(editForm.value.id!, editForm.value)
      ElMessage.success('更新成功')
    }
    dialogVisible.value = false
    fetchRecords()
    fetchPending()
  } catch {
    ElMessage.error('操作失败')
  }
}

const churnLabel = (risk: number | null) => {
  const map: Record<number, { label: string; type: string }> = {
    1: { label: '低', type: 'success' },
    2: { label: '中', type: 'warning' },
    3: { label: '高', type: 'danger' },
  }
  return risk != null && map[risk] ? map[risk] : { label: '-', type: 'info' }
}

const intentLabel = (level: number | null) => {
  if (level == null) return '-'
  if (level >= 4) return '高'
  if (level >= 2) return '中'
  return '低'
}

const formatDate = (dateStr: string | null) => {
  if (!dateStr) return '-'
  return dateStr.replace('T', ' ').slice(0, 16)
}

onMounted(() => {
  fetchRecords()
  fetchPending()
})
</script>

<template>
  <div class="customer-success-page" v-loading="loading">
    <header class="page-header">
      <el-button text @click="$router.push('/admin')">
        <el-icon><ArrowLeft /></el-icon>
        返回管理后台
      </el-button>
      <h2>
        <el-icon><TrendCharts /></el-icon>
        客户成功管理
      </h2>
      <div class="spacer"></div>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>
        新建记录
      </el-button>
      <el-button @click="fetchRecords">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </header>

    <div class="page-content">
      <!-- 待跟进提醒 -->
      <el-card v-if="pendingFollowUps.length > 0" shadow="never" class="pending-card">
        <template #header>
          <span>待跟进客户（{{ pendingFollowUps.length }}）</span>
        </template>
        <div class="pending-list">
          <div v-for="item in pendingFollowUps" :key="item.id" class="pending-item">
            <div class="pending-info">
              <span class="tenant-id">租户 #{{ item.tenantId }}</span>
              <el-tag :type="(churnLabel(item.churnRisk).type as any)" size="small">
                流失风险: {{ churnLabel(item.churnRisk).label }}
              </el-tag>
            </div>
            <div class="pending-time">
              下次跟进: {{ formatDate(item.nextFollowUpAt) }}
            </div>
            <el-button size="small" type="primary" @click="openEdit(item)">处理</el-button>
          </div>
        </div>
      </el-card>

      <!-- 筛选 -->
      <div class="filter-bar">
        <div class="filter-group">
          <el-select v-model="churnFilter" placeholder="流失风险" clearable @change="fetchRecords" style="width: 120px;">
            <el-option label="低风险" :value="1" />
            <el-option label="中风险" :value="2" />
            <el-option label="高风险" :value="3" />
          </el-select>
          <el-select v-model="intentFilter" placeholder="付费意向" clearable @change="fetchRecords" style="width: 120px;">
            <el-option label="高意向" :value="4" />
            <el-option label="中意向" :value="2" />
            <el-option label="低意向" :value="1" />
          </el-select>
        </div>
        <el-tag type="info" size="small">共 {{ total }} 条记录</el-tag>
      </div>

      <!-- 记录列表 -->
      <el-card shadow="never">
        <el-table :data="records" stripe>
          <el-table-column prop="tenantId" label="租户ID" width="90" />
          <el-table-column prop="industry" label="行业" width="100">
            <template #default="{ row }">{{ row.industry || '-' }}</template>
          </el-table-column>
          <el-table-column prop="trialGoal" label="试用目标" min-width="180" show-overflow-tooltip />
          <el-table-column label="付费意向" width="90" align="center">
            <template #default="{ row }">
              <span :style="{ color: (row.intentLevel ?? 0) >= 4 ? '#67c23a' : (row.intentLevel ?? 0) >= 2 ? '#e6a23c' : '#f56c6c', fontWeight: 600 }">
                {{ intentLabel(row.intentLevel) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="流失风险" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="(churnLabel(row.churnRisk).type as any)" size="small">
                {{ churnLabel(row.churnRisk).label }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="活跃" width="70" align="center">
            <template #default="{ row }">
              <el-tag :type="row.isActive ? 'success' : 'info'" size="small">
                {{ row.isActive ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="下次跟进" width="160">
            <template #default="{ row }">{{ formatDate(row.nextFollowUpAt) }}</template>
          </el-table-column>
          <el-table-column label="更新时间" width="160">
            <template #default="{ row }">{{ formatDate(row.updatedAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" @click="openEdit(row)">编辑</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-if="total > pageSize"
          v-model:current-page="page"
          :total="total"
          :page-size="pageSize"
          layout="prev, pager, next, total"
          class="pagination"
          @current-change="handlePageChange"
        />
      </el-card>
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isCreate ? '新建客户成功记录' : '编辑客户成功记录'"
      width="600px"
    >
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="租户ID" v-if="isCreate">
          <el-input-number v-model="editForm.tenantId" :min="1" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="行业">
          <el-input v-model="editForm.industry" />
        </el-form-item>
        <el-form-item label="试用目标">
          <el-input v-model="editForm.trialGoal" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="跟进记录">
          <el-input v-model="editForm.followUpNote" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="下次跟进">
          <el-date-picker v-model="editForm.nextFollowUpAt" type="datetime" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="付费意向">
          <el-rate v-model="editForm.intentLevel" :max="5" />
        </el-form-item>
        <el-form-item label="流失风险">
          <el-radio-group v-model="editForm.churnRisk">
            <el-radio :label="1">低</el-radio>
            <el-radio :label="2">中</el-radio>
            <el-radio :label="3">高</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="高活跃">
          <el-switch v-model="editForm.isActive" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.customer-success-page {
  min-height: 100vh;
  background: $bg-base;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e5e5e5;

  h2 {
    display: flex;
    align-items: center;
    gap: 8px;
    margin: 0;
    font-size: 18px;
    font-weight: 500;
  }

  .spacer { flex: 1; }
}

.page-content { padding: 24px; }

.pending-card {
  margin-bottom: 16px;

  .pending-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .pending-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 8px 0;
    border-bottom: 1px solid #f0f0f0;

    &:last-child { border-bottom: none; }

    .pending-info {
      display: flex;
      align-items: center;
      gap: 8px;
      flex: 1;

      .tenant-id { font-weight: 600; }
    }

    .pending-time {
      font-size: 13px;
      color: $text-secondary;
    }
  }
}

.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;

  .filter-group {
    display: flex;
    gap: 12px;
  }
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
