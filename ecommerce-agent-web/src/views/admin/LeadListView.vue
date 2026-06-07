<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, List, Plus, Refresh } from '@element-plus/icons-vue'
import { getLeadList, updateLeadStatus, convertLead } from '@/api/lead'
import type { LeadForm } from '@/api/lead'

const router = useRouter()
const loading = ref(false)
const leads = ref<LeadForm[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 20
const statusFilter = ref<number | undefined>(undefined)

const statusLabels: Record<number, { label: string; type: string }> = {
  0: { label: '待处理', type: 'info' },
  1: { label: '已联系', type: 'warning' },
  2: { label: '已转试用', type: 'success' },
  3: { label: '已关闭', type: 'danger' },
}

const fetchLeads = async () => {
  loading.value = true
  try {
    const res: any = await getLeadList(page.value, pageSize, statusFilter.value)
    const data = res.data ?? res
    leads.value = data.records ?? []
    total.value = data.total ?? 0
  } catch {
    ElMessage.error('获取线索列表失败')
  } finally {
    loading.value = false
  }
}

const handlePageChange = (p: number) => {
  page.value = p
  fetchLeads()
}

const handleStatusChange = async (id: number, status: number) => {
  try {
    await updateLeadStatus(id, status)
    ElMessage.success('状态更新成功')
    fetchLeads()
  } catch {
    ElMessage.error('状态更新失败')
  }
}

const handleConvert = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定将该线索转为试用客户？', '确认操作', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info',
    })
    await convertLead(id)
    ElMessage.success('已转为试用客户')
    fetchLeads()
  } catch {
    // 用户取消或操作失败
  }
}

const formatDate = (dateStr: string | null) => {
  if (!dateStr) return '-'
  return dateStr.replace('T', ' ').slice(0, 16)
}

onMounted(fetchLeads)
</script>

<template>
  <div class="lead-list-page" v-loading="loading">
    <header class="page-header">
      <el-button text @click="$router.push('/admin')">
        <el-icon><ArrowLeft /></el-icon>
        返回管理后台
      </el-button>
      <h2>
        <el-icon><List /></el-icon>
        销售线索管理
      </h2>
      <div class="spacer"></div>
      <el-button @click="fetchLeads">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </header>

    <div class="page-content">
      <!-- 筛选 -->
      <div class="filter-bar">
        <el-radio-group v-model="statusFilter" @change="fetchLeads">
          <el-radio-button :label="undefined">全部</el-radio-button>
          <el-radio-button :label="0">待处理</el-radio-button>
          <el-radio-button :label="1">已联系</el-radio-button>
          <el-radio-button :label="2">已转试用</el-radio-button>
          <el-radio-button :label="3">已关闭</el-radio-button>
        </el-radio-group>
        <el-tag type="info" size="small">共 {{ total }} 条线索</el-tag>
      </div>

      <!-- 线索列表 -->
      <el-card shadow="never">
        <el-table :data="leads" stripe>
          <el-table-column prop="companyName" label="公司名称" min-width="160" />
          <el-table-column prop="contactName" label="联系人" width="100" />
          <el-table-column prop="contactPhone" label="联系电话" width="130" />
          <el-table-column prop="industry" label="行业" width="100">
            <template #default="{ row }">
              {{ row.industry || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="monthlyOrders" label="月订单量" width="100">
            <template #default="{ row }">
              {{ row.monthlyOrders || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="source" label="来源" width="90">
            <template #default="{ row }">
              <el-tag size="small">{{ row.source || '-' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="(statusLabels[row.status]?.type as any) || 'info'" size="small">
                {{ statusLabels[row.status]?.label || '未知' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="160">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="240" fixed="right">
            <template #default="{ row }">
              <el-button-group size="small">
                <el-button
                  v-if="row.status === 0"
                  type="primary"
                  @click="handleStatusChange(row.id, 1)"
                >
                  已联系
                </el-button>
                <el-button
                  v-if="row.status <= 1"
                  type="success"
                  @click="handleConvert(row.id)"
                >
                  转试用
                </el-button>
                <el-button
                  v-if="row.status <= 1"
                  type="danger"
                  @click="handleStatusChange(row.id, 3)"
                >
                  关闭
                </el-button>
              </el-button-group>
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
  </div>
</template>

<style scoped lang="scss">
.lead-list-page {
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

  .spacer {
    flex: 1;
  }
}

.page-content {
  padding: 24px;
}

.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
