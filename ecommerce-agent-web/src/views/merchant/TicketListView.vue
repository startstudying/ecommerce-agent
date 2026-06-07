<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { List, View, Plus, Refresh, Warning, Clock, CircleCheck, Close } from '@element-plus/icons-vue'
import { getTickets, getTicketStats } from '@/api/ticket'

interface Ticket {
  id: number
  ticketNo: string
  userId: number
  source: string
  ticketType: number
  priority: number
  subject: string
  description: string
  status: number
  assignedTo: number | null
  createdAt: string
  updatedAt: string
}

const router = useRouter()
const tickets = ref<Ticket[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const statusFilter = ref<number | undefined>(undefined)
const stats = ref<any>(null)

const statusOptions = [
  { value: undefined, label: '全部' },
  { value: 1, label: '待处理' },
  { value: 2, label: '处理中' },
  { value: 3, label: '待回复' },
  { value: 4, label: '已解决' },
  { value: 5, label: '已关闭' },
]

const ticketTypeMap: Record<number, string> = {
  1: '咨询',
  2: '投诉',
  3: '售后',
  4: '其他',
}

const priorityMap: Record<number, { label: string; type: string }> = {
  1: { label: '低', type: 'info' },
  2: { label: '中', type: '' },
  3: { label: '高', type: 'warning' },
  4: { label: '紧急', type: 'danger' },
}

const statusMap: Record<number, { label: string; type: string }> = {
  1: { label: '待处理', type: 'danger' },
  2: { label: '处理中', type: 'warning' },
  3: { label: '待回复', type: 'primary' },
  4: { label: '已解决', type: 'success' },
  5: { label: '已关闭', type: 'info' },
}

const sourceMap: Record<string, string> = {
  USER: '用户',
  AGENT: 'Agent',
  SYSTEM: '系统',
  RISK: '风控',
}

const fetchTickets = async () => {
  loading.value = true
  try {
    const res = await getTickets({
      status: statusFilter.value,
      page: currentPage.value,
      pageSize: pageSize.value,
    })
    if (res.data) {
      tickets.value = res.data.records || res.data.data?.records || []
      total.value = res.data.total || res.data.data?.total || 0
    }
  } catch (error) {
    ElMessage.error('获取工单列表失败')
  } finally {
    loading.value = false
  }
}

const handleStatusFilter = (status: number | undefined) => {
  statusFilter.value = status
  currentPage.value = 1
  fetchTickets()
}

const viewDetail = (ticket: Ticket) => {
  router.push(`/merchant/tickets/${ticket.id}`)
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  fetchTickets()
}

const formatTime = (time: string) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

const fetchStats = async () => {
  try {
    const res = await getTicketStats()
    stats.value = res.data?.data || res.data || null
  } catch {
    // silently ignore stats failure
  }
}

onMounted(() => {
  fetchTickets()
  fetchStats()
})
</script>

<template>
  <div class="ticket-list-page">
    <div class="page-header">
      <div class="header-left">
        <h2>
          <el-icon><List /></el-icon>
          工单管理
        </h2>
        <p class="subtitle">人工接管工单，查看和处理客户问题</p>
      </div>
      <el-button type="primary" :icon="Refresh" @click="fetchTickets">刷新</el-button>
    </div>

    <!-- 统计卡片 -->
    <div v-if="stats" class="stats-row">
      <el-card shadow="hover" class="stat-card stat-total">
        <div class="stat-value">{{ stats.total ?? 0 }}</div>
        <div class="stat-label">工单总数</div>
      </el-card>
      <el-card shadow="hover" class="stat-card stat-pending">
        <div class="stat-value">{{ stats.statusCounts?.['1'] ?? 0 }}</div>
        <div class="stat-label">待处理</div>
      </el-card>
      <el-card shadow="hover" class="stat-card stat-processing">
        <div class="stat-value">{{ stats.statusCounts?.['2'] ?? 0 }}</div>
        <div class="stat-label">处理中</div>
      </el-card>
      <el-card shadow="hover" class="stat-card stat-reply">
        <div class="stat-value">{{ stats.statusCounts?.['3'] ?? 0 }}</div>
        <div class="stat-label">待回复</div>
      </el-card>
      <el-card shadow="hover" class="stat-card stat-resolved">
        <div class="stat-value">{{ stats.statusCounts?.['4'] ?? 0 }}</div>
        <div class="stat-label">已解决</div>
      </el-card>
      <el-card shadow="hover" class="stat-card stat-today">
        <div class="stat-value">{{ stats.todayCount ?? 0 }}</div>
        <div class="stat-label">今日新增</div>
      </el-card>
    </div>

    <!-- 状态筛选 -->
    <div class="filter-bar">
      <el-radio-group v-model="statusFilter" @change="handleStatusFilter">
        <el-radio-button
          v-for="opt in statusOptions"
          :key="opt.label"
          :value="opt.value"
        >
          {{ opt.label }}
        </el-radio-button>
      </el-radio-group>
    </div>

    <el-card shadow="never">
      <el-table
        v-loading="loading"
        :data="tickets"
        stripe
        style="width: 100%"
        @row-click="viewDetail"
        row-class-name="clickable-row"
      >
        <el-table-column prop="ticketNo" label="工单编号" width="180" />
        <el-table-column prop="subject" label="主题" min-width="200" show-overflow-tooltip />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <span>{{ ticketTypeMap[row.ticketType] || '未知' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="优先级" width="80">
          <template #default="{ row }">
            <el-tag :type="(priorityMap[row.priority]?.type as any) || ''" size="small">
              {{ priorityMap[row.priority]?.label || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="来源" width="80">
          <template #default="{ row }">
            <span>{{ sourceMap[row.source] || row.source }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="(statusMap[row.status]?.type as any) || ''" size="small">
              {{ statusMap[row.status]?.label || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              :icon="View"
              @click.stop="viewDetail(row)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        class="pagination"
        @current-change="handlePageChange"
      />
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.ticket-list-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 24px;

    .header-left {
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
  }

  .stats-row {
    display: flex;
    gap: 12px;
    margin-bottom: 16px;
    flex-wrap: wrap;

    .stat-card {
      flex: 1;
      min-width: 120px;
      text-align: center;

      :deep(.el-card__body) {
        padding: 16px 12px;
      }

      .stat-value {
        font-size: 28px;
        font-weight: 700;
        line-height: 1.2;
      }

      .stat-label {
        font-size: 13px;
        color: $text-regular;
        margin-top: 4px;
      }

      &.stat-total .stat-value { color: $primary-color; }
      &.stat-pending .stat-value { color: $warning-color; }
      &.stat-processing .stat-value { color: $warning-color; }
      &.stat-reply .stat-value { color: $primary-color; }
      &.stat-resolved .stat-value { color: $success-color; }
      &.stat-today .stat-value { color: $primary-color; }
    }
  }

  .filter-bar {
    margin-bottom: 16px;
  }

  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }

  :deep(.clickable-row) {
    cursor: pointer;
  }
}
</style>
