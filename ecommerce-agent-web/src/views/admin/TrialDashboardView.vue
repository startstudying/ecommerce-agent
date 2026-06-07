<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  DataBoard,
  ArrowLeft,
  Shop,
  Timer,
  ChatDotRound,
  Coin,
  Warning,
  TrendCharts,
} from '@element-plus/icons-vue'
import { getTrialStats, getTrialMerchants } from '@/api/trial-admin'
import type { TrialDashboardStats, TrialMerchant } from '@/api/trial-admin'

const router = useRouter()
const loading = ref(false)
const stats = ref<TrialDashboardStats | null>(null)

// 商户列表
const merchants = ref<TrialMerchant[]>([])
const merchantLoading = ref(false)
const merchantPage = ref(1)
const merchantTotal = ref(0)
const pageSize = 10

const fetchStats = async () => {
  try {
    const res: any = await getTrialStats()
    stats.value = res.data ?? res
  } catch {
    /* handled by interceptor */
  }
}

const fetchMerchants = async () => {
  merchantLoading.value = true
  try {
    const res: any = await getTrialMerchants(merchantPage.value, pageSize)
    const data = res.data ?? res
    merchants.value = data.list ?? []
    merchantTotal.value = data.total ?? 0
  } catch {
    ElMessage.error('获取试用商户列表失败')
  } finally {
    merchantLoading.value = false
  }
}

const handlePageChange = (page: number) => {
  merchantPage.value = page
  fetchMerchants()
}

const formatDate = (dateStr: string | null) => {
  if (!dateStr) return '-'
  return dateStr.slice(0, 10)
}

const formatCost = (cost: number) => {
  if (cost == null || cost === 0) return '$0.0000'
  return '$' + cost.toFixed(4)
}

const trialStatusTag = (status: string) => {
  const map: Record<string, { type: string; label: string }> = {
    ACTIVE: { type: 'success', label: '试用中' },
    EXPIRED: { type: 'danger', label: '已过期' },
    CONVERTED: { type: 'primary', label: '已转化' },
    SUSPENDED: { type: 'warning', label: '已暂停' },
    NOT_STARTED: { type: 'info', label: '未开始' },
  }
  return map[status] ?? { type: 'info', label: status }
}

const daysRemainingColor = (days: number) => {
  if (days <= 1) return '#f56c6c'
  if (days <= 3) return '#e6a23c'
  return '#67c23a'
}

onMounted(async () => {
  loading.value = true
  await Promise.all([fetchStats(), fetchMerchants()])
  loading.value = false
})
</script>

<template>
  <div class="trial-dashboard" v-loading="loading">
    <!-- 头部 -->
    <header class="page-header">
      <el-button text @click="$router.push('/admin')">
        <el-icon><ArrowLeft /></el-icon>
        返回管理后台
      </el-button>
      <h2>
        <el-icon><DataBoard /></el-icon>
        试用运营看板
      </h2>
      <div class="spacer"></div>
    </header>

    <div class="dashboard-content">
      <!-- 统计卡片 -->
      <el-row :gutter="16" style="margin-bottom: 20px;">
        <el-col :xs="12" :sm="8" :md="6">
          <el-card shadow="never" class="stat-card">
            <el-icon class="stat-icon" style="color: #409eff;"><Shop /></el-icon>
            <div class="stat-value" style="color: #409eff;">
              {{ stats?.activeTrialCount ?? '-' }}
            </div>
            <div class="stat-label">试用商户</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <el-card shadow="never" class="stat-card">
            <el-icon class="stat-icon" style="color: #409eff;"><TrendCharts /></el-icon>
            <div class="stat-value" style="color: #409eff;">
              {{ stats?.activeMerchantCount ?? '-' }}
            </div>
            <div class="stat-label">近7日活跃</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <el-card shadow="never" class="stat-card">
            <el-icon class="stat-icon" style="color: #e6a23c;"><Timer /></el-icon>
            <div class="stat-value" style="color: #e6a23c;">
              {{ stats?.expiringCount ?? '-' }}
            </div>
            <div class="stat-label">即将到期</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <el-card shadow="never" class="stat-card">
            <el-icon class="stat-icon" style="color: #409eff;"><ChatDotRound /></el-icon>
            <div class="stat-value" style="color: #409eff;">
              {{ stats?.totalSessions?.toLocaleString() ?? '-' }}
            </div>
            <div class="stat-label">总会话数</div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 第二行统计卡片 -->
      <el-row :gutter="16" style="margin-bottom: 20px;">
        <el-col :xs="12" :sm="8" :md="6">
          <el-card shadow="never" class="stat-card">
            <el-icon class="stat-icon" style="color: #409eff;"><Coin /></el-icon>
            <div class="stat-value" style="color: #409eff;">
              {{ stats?.totalTokenCost != null ? formatCost(stats.totalTokenCost) : '-' }}
            </div>
            <div class="stat-label">总 Token 成本</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <el-card shadow="never" class="stat-card">
            <div class="stat-value" style="color: #67c23a;">
              {{ stats?.avgSatisfactionRate != null ? stats.avgSatisfactionRate + '%' : '-' }}
            </div>
            <div class="stat-label">平均满意率</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <el-card shadow="never" class="stat-card">
            <div class="stat-value" style="color: #e6a23c;">
              {{ stats?.humanTakeoverRate != null ? stats.humanTakeoverRate + '%' : '-' }}
            </div>
            <div class="stat-label">人工接管率</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <el-card shadow="never" class="stat-card">
            <el-icon class="stat-icon" style="color: #f56c6c;"><Warning /></el-icon>
            <div class="stat-value" style="color: #f56c6c;">
              {{ stats?.highRiskEventCount ?? '-' }}
            </div>
            <div class="stat-label">高风险事件</div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 失败场景提示 -->
      <el-alert
        v-if="stats?.topFailureScene"
        :title="'失败最多的场景: ' + stats.topFailureScene"
        type="warning"
        show-icon
        :closable="false"
        style="margin-bottom: 20px;"
      />

      <!-- 试用商户列表 -->
      <el-card shadow="never">
        <template #header>
          <div class="table-header">
            <span>试用商户列表</span>
            <el-tag type="info" size="small">共 {{ merchantTotal }} 家</el-tag>
          </div>
        </template>

        <el-table :data="merchants" v-loading="merchantLoading" stripe>
          <el-table-column prop="tenantName" label="商户名称" min-width="140" />
          <el-table-column prop="contactName" label="联系人" width="100" />
          <el-table-column prop="trialPlan" label="试用套餐" width="100">
            <template #default="{ row }">
              <el-tag size="small">{{ row.trialPlan ?? '-' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="试用状态" width="100">
            <template #default="{ row }">
              <el-tag :type="trialStatusTag(row.trialStatus).type" size="small">
                {{ trialStatusTag(row.trialStatus).label }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="剩余天数" width="100" align="center">
            <template #default="{ row }">
              <span :style="{ color: daysRemainingColor(row.daysRemaining), fontWeight: 600 }">
                {{ row.daysRemaining }} 天
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="totalSessions" label="会话数" width="90" align="right" />
          <el-table-column label="Token 成本" width="120" align="right">
            <template #default="{ row }">
              {{ formatCost(row.tokenCost) }}
            </template>
          </el-table-column>
          <el-table-column label="满意率" width="90" align="center">
            <template #default="{ row }">
              <span
                :style="{
                  color: row.satisfactionRate >= 80 ? '#67c23a' : row.satisfactionRate >= 60 ? '#e6a23c' : '#f56c6c',
                  fontWeight: 600
                }"
              >
                {{ row.satisfactionRate > 0 ? row.satisfactionRate + '%' : '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="试用期" min-width="180">
            <template #default="{ row }">
              {{ formatDate(row.trialStartAt) }} ~ {{ formatDate(row.trialEndAt) }}
            </template>
          </el-table-column>
          <el-table-column label="最后活跃" width="110">
            <template #default="{ row }">
              {{ formatDate(row.lastActiveAt) }}
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-if="merchantTotal > pageSize"
          v-model:current-page="merchantPage"
          :total="merchantTotal"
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
.trial-dashboard {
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

.dashboard-content {
  padding: 24px;
}

.stat-card {
  text-align: center;
  padding: 12px 0;
  margin-bottom: 8px;

  .stat-icon {
    font-size: 24px;
    margin-bottom: 4px;
  }

  .stat-value {
    font-size: 26px;
    font-weight: 600;
  }

  .stat-label {
    font-size: 13px;
    color: $text-secondary;
    margin-top: 4px;
  }
}

.table-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
