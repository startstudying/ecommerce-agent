<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import {
  ShoppingCart,
  Money,
  ChatDotRound,
  Warning,
  Goods,
  Document,
  OfficeBuilding,
  Setting,
  Timer,
  CircleCheck,
  Service,
  Search,
  Star,
  TrendCharts,
  Bell,
  QuestionFilled,
  DataBoard,
  MagicStick,
} from '@element-plus/icons-vue'
import { getTrialStatus, type TrialStatusDetail } from '@/api/tenant'
import { getDashboardStats, type DashboardStats, getOrderTrend, getAgentUsageTrend, type OrderTrendItem, type AgentUsageItem } from '@/api/merchant'
import { useECharts } from '@/composables/useECharts'

// 统计数据
const stats = ref<DashboardStats>({
  todayOrders: 0,
  todaySales: 0,
  todayAgentSessions: 0,
  agentResolutionRate: 0,
  pendingAfterSales: 0,
  todayTokenUsage: 0,
  remainingAgentChats: 0,
  todayRiskEvents: 0,
  planName: '-',
  planExpireDate: '-',
  autoAnswerCount: 0,
  humanTakeoverCount: 0,
  knowledgeHitRate: 0,
  productRecommendCount: 0,
  userSatisfactionRate: 0,
  avgResponseTime: 0,
  hotQuestions: [],
  hotProducts: [],
  unresolvedQuestionCount: 0,
  optimizationSuggestions: [],
})

const statsLoading = ref(false)

// 试用状态
const trialInfo = ref<TrialStatusDetail | null>(null)
const trialLoading = ref(false)

const isTrial = computed(() => {
  return trialInfo.value && ['ACTIVE', 'EXPIRED', 'NOT_STARTED'].includes(trialInfo.value.trialStatus)
})

const trialStatusText = computed(() => {
  if (!trialInfo.value) return ''
  const map: Record<string, string> = {
    ACTIVE: '试用中',
    EXPIRED: '试用已过期',
    NOT_STARTED: '试用未开始',
    CONVERTED: '已升级',
    SUSPENDED: '试用已暂停',
  }
  return map[trialInfo.value.trialStatus] || trialInfo.value.trialStatus
})

const trialStatusType = computed(() => {
  if (!trialInfo.value) return 'info'
  const map: Record<string, string> = {
    ACTIVE: 'success',
    EXPIRED: 'danger',
    NOT_STARTED: 'info',
    CONVERTED: 'primary',
    SUSPENDED: 'warning',
  }
  return map[trialInfo.value.trialStatus] || 'info'
})

// 图表数据
const orderChartType = ref('orders')
const orderTrend = ref<OrderTrendItem[]>([])
const agentUsage = ref<AgentUsageItem[]>([])
const chartsLoading = ref(false)

// ECharts
const orderChartRef = ref<HTMLElement | null>(null)
const agentChartRef = ref<HTMLElement | null>(null)
const { setOption: setOrderOption, showLoading: showOrderLoading, hideLoading: hideOrderLoading } = useECharts(orderChartRef)
const { setOption: setAgentOption, showLoading: showAgentLoading, hideLoading: hideAgentLoading } = useECharts(agentChartRef)

function renderOrderChart() {
  const dates = orderTrend.value.map(i => i.date)
  const isOrders = orderChartType.value === 'orders'
  setOrderOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 10, bottom: 30 },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: orderTrend.value.map(i => isOrders ? i.orders : i.sales),
      itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] },
      barMaxWidth: 40,
    }],
  }, true)
}

function renderAgentChart() {
  const dates = agentUsage.value.map(i => i.date)
  setAgentOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 10, bottom: 30 },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value' },
    series: [{
      type: 'line',
      data: agentUsage.value.map(i => i.sessions),
      smooth: true,
      itemStyle: { color: '#722ed1' },
      areaStyle: { color: 'rgba(114,46,209,0.15)' },
    }],
  }, true)
}

async function loadChartData() {
  chartsLoading.value = true
  showOrderLoading()
  showAgentLoading()
  try {
    const [orderRes, agentRes] = await Promise.all([
      getOrderTrend(7).catch(() => ({ data: [] })),
      getAgentUsageTrend(7).catch(() => ({ data: [] })),
    ])
    orderTrend.value = (orderRes as any).data ?? orderRes ?? []
    agentUsage.value = (agentRes as any).data ?? agentRes ?? []
    renderOrderChart()
    renderAgentChart()
  } finally {
    chartsLoading.value = false
    hideOrderLoading()
    hideAgentLoading()
  }
}

watch(orderChartType, () => renderOrderChart())

// 快捷链接
const quickLinks = [
  { title: '添加商品', icon: Goods as any, path: '/merchant/products/add', color: '#409eff' },
  { title: '查看订单', icon: Document as any, path: '/merchant/orders', color: '#67c23a' },
  { title: '知识库', icon: OfficeBuilding as any, path: '/merchant/knowledge', color: '#e6a23c' },
  { title: '店铺设置', icon: Setting as any, path: '/merchant/shop-config', color: '#909399' },
]

/** 加载看板数据 */
async function loadDashboardStats() {
  statsLoading.value = true
  try {
    const res = await getDashboardStats()
    const data = (res as any).data ?? res
    stats.value = { ...stats.value, ...data }
  } catch (e) {
    console.warn('加载看板数据失败', e)
  } finally {
    statsLoading.value = false
  }
}

/** 加载试用状态 */
async function loadTrialStatus() {
  trialLoading.value = true
  try {
    const res = await getTrialStatus()
    trialInfo.value = res
  } catch {
    // 非试用用户，忽略
  } finally {
    trialLoading.value = false
  }
}

onMounted(() => {
  loadTrialStatus()
  loadDashboardStats()
  loadChartData()
})
</script>

<template>
  <div class="dashboard-page" v-loading="statsLoading">
    <!-- 试用状态横幅 -->
    <el-card v-if="isTrial" class="trial-banner" :class="trialInfo?.trialStatus?.toLowerCase()">
      <div class="trial-content">
        <div class="trial-left">
          <el-icon class="trial-icon"><Timer /></el-icon>
          <div class="trial-info">
            <div class="trial-title">
              <el-tag :type="trialStatusType as any" size="small">{{ trialStatusText }}</el-tag>
              <span class="trial-plan">{{ trialInfo?.trialPlan === 'BASIC' ? '基础试用' : '专业试用' }}</span>
            </div>
            <div class="trial-detail">
              <template v-if="trialInfo?.trialStatus === 'ACTIVE'">
                <span class="countdown">
                  剩余 <strong>{{ trialInfo?.daysRemaining }}</strong> 天到期
                </span>
                <span class="separator">|</span>
                <span>今日会话：{{ trialInfo?.todaySessions ?? 0 }} / {{ trialInfo?.dailySessionLimit }}</span>
                <span class="separator">|</span>
                <span>Token 额度：{{ trialInfo?.dailyTokenLimit?.toLocaleString() }} / 日</span>
              </template>
              <template v-else-if="trialInfo?.trialStatus === 'EXPIRED'">
                <span>试用已到期，升级正式套餐即可继续使用全部功能</span>
              </template>
            </div>
          </div>
        </div>
        <div class="trial-right">
          <el-button type="primary" size="small">升级正式套餐</el-button>
        </div>
      </div>
    </el-card>

    <!-- 核心数据卡片 -->
    <div class="stats-cards">
      <el-card class="stats-card">
        <div class="card-content">
          <div class="card-icon blue">
            <el-icon><ShoppingCart /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">今日订单</div>
            <div class="card-value">{{ stats.todayOrders }}</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="card-icon green">
            <el-icon><Money /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">今日销售额</div>
            <div class="card-value">¥{{ stats.todaySales.toLocaleString() }}</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="card-icon purple">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">Agent 会话</div>
            <div class="card-value">{{ stats.todayAgentSessions }}</div>
            <div class="card-rate">自动解决率 {{ stats.agentResolutionRate }}%</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="card-icon orange">
            <el-icon><Warning /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">待处理售后</div>
            <div class="card-value">{{ stats.pendingAfterSales }}</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 试用效果指标卡片 -->
    <div class="stats-cards effect-cards">
      <el-card class="stats-card">
        <div class="card-content">
          <div class="card-icon cyan">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">自动回答</div>
            <div class="card-value">{{ stats.autoAnswerCount }}</div>
            <div class="card-rate">今日成功回答次数</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="card-icon red">
            <el-icon><Service /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">人工接管</div>
            <div class="card-value">{{ stats.humanTakeoverCount }}</div>
            <div class="card-rate">今日转人工次数</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="card-icon teal">
            <el-icon><Search /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">知识库命中率</div>
            <div class="card-value">{{ stats.knowledgeHitRate }}%</div>
            <div class="card-rate">知识检索成功率</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="card-icon gold">
            <el-icon><Goods /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">商品推荐</div>
            <div class="card-value">{{ stats.productRecommendCount }}</div>
            <div class="card-rate">今日推荐次数</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="card-icon yellow">
            <el-icon><Star /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">用户满意率</div>
            <div class="card-value">{{ stats.userSatisfactionRate }}%</div>
            <div class="card-rate">评分 &ge; 4 星占比</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="card-icon indigo">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">平均响应时间</div>
            <div class="card-value">{{ stats.avgResponseTime }}ms</div>
            <div class="card-rate">AI 平均响应延迟</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="card-icon pink">
            <el-icon><Bell /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">风险事件</div>
            <div class="card-value">{{ stats.todayRiskEvents }}</div>
            <div class="card-rate">今日风控触发</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="card-icon gray">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-title">剩余额度</div>
            <div class="card-value">{{ stats.remainingAgentChats }}</div>
            <div class="card-rate">Agent 对话剩余</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 套餐/试用使用情况 -->
    <el-card class="usage-section">
      <template #header>
        <div class="section-header">
          <span>{{ isTrial ? '试用额度使用情况' : '套餐使用情况' }}</span>
          <div class="plan-info">
            <span class="plan-name">
              {{ isTrial ? '试用版' : stats.planName }}
            </span>
            <span v-if="isTrial && trialInfo?.trialStatus === 'ACTIVE'" class="expire-date countdown-badge">
              剩余 {{ trialInfo?.daysRemaining }} 天
            </span>
            <span v-else-if="isTrial && trialInfo?.trialStatus === 'EXPIRED'" class="expire-date expired-text">
              已过期
            </span>
            <span v-else class="expire-date">到期时间: {{ stats.planExpireDate }}</span>
            <el-button type="primary" size="small">{{ isTrial ? '升级套餐' : '升级套餐' }}</el-button>
          </div>
        </div>
      </template>

      <!-- 试用额度 -->
      <div v-if="isTrial" class="usage-grid">
        <div class="usage-item">
          <div class="usage-label">今日 Agent 会话</div>
          <el-progress
            :percentage="Math.min(100, ((trialInfo?.todaySessions ?? 0) / (trialInfo?.dailySessionLimit ?? 50)) * 100)"
            :stroke-width="16"
            :text-inside="true"
            :status="(trialInfo?.todaySessions ?? 0) >= (trialInfo?.dailySessionLimit ?? 50) ? 'exception' : undefined"
          />
          <div class="usage-detail">
            已用 {{ trialInfo?.todaySessions ?? 0 }} / 额度 {{ trialInfo?.dailySessionLimit ?? 50 }}
          </div>
        </div>

        <div class="usage-item">
          <div class="usage-label">每日 Token 额度</div>
          <el-progress :percentage="0" :stroke-width="16" :text-inside="true" status="success" />
          <div class="usage-detail">额度 {{ (trialInfo?.dailyTokenLimit ?? 100000).toLocaleString() }} / 日</div>
        </div>

        <div class="usage-item">
          <div class="usage-label">商品数量</div>
          <el-progress :percentage="24" :stroke-width="16" :text-inside="true" status="warning" />
          <div class="usage-detail">额度 {{ trialInfo?.maxProducts ?? 100 }}</div>
        </div>

        <div class="usage-item">
          <div class="usage-label">知识库条目</div>
          <el-progress :percentage="0" :stroke-width="16" :text-inside="true" />
          <div class="usage-detail">额度 {{ trialInfo?.maxKnowledge ?? 200 }}</div>
        </div>
      </div>

      <!-- 正式套餐额度 -->
      <div v-else class="usage-grid">
        <div class="usage-item">
          <div class="usage-label">Agent 对话</div>
          <el-progress :percentage="6.8" :stroke-width="16" :text-inside="true" />
          <div class="usage-detail">已用 68 / 额度 1000</div>
        </div>

        <div class="usage-item">
          <div class="usage-label">Token 消耗</div>
          <el-progress :percentage="12.5" :stroke-width="16" :text-inside="true" status="success" />
          <div class="usage-detail">已用 125,000 / 额度 1,000,000</div>
        </div>

        <div class="usage-item">
          <div class="usage-label">商品数量</div>
          <el-progress :percentage="24" :stroke-width="16" :text-inside="true" status="warning" />
          <div class="usage-detail">已用 24 / 额度 100</div>
        </div>

        <div class="usage-item">
          <div class="usage-label">存储空间</div>
          <el-progress :percentage="15" :stroke-width="16" :text-inside="true" />
          <div class="usage-detail">已用 1.5GB / 额度 10GB</div>
        </div>
      </div>
    </el-card>

    <!-- 图表区域 -->
    <div class="charts-section">
      <el-card class="chart-card">
        <template #header>
          <div class="section-header">
            <span>订单趋势（近7天）</span>
            <el-radio-group v-model="orderChartType" size="small">
              <el-radio-button label="orders">订单数</el-radio-button>
              <el-radio-button label="sales">销售额</el-radio-button>
            </el-radio-group>
          </div>
        </template>
        <div ref="orderChartRef" class="chart-container" v-loading="chartsLoading"></div>
      </el-card>

      <el-card class="chart-card">
        <template #header>
          <div class="section-header">
            <span>Agent 会话趋势（近7天）</span>
          </div>
        </template>
        <div ref="agentChartRef" class="chart-container" v-loading="chartsLoading"></div>
      </el-card>
    </div>

    <!-- Phase 26: 运营洞察 -->
    <div class="insights-section">
      <!-- 热门咨询问题 -->
      <el-card class="insight-card">
        <template #header>
          <div class="section-header">
            <span>
              <el-icon><QuestionFilled /></el-icon>
              热门咨询问题 TOP 5
            </span>
            <el-tag type="info" size="small">今日</el-tag>
          </div>
        </template>
        <div v-if="stats.hotQuestions && stats.hotQuestions.length > 0" class="hot-list">
          <div v-for="(item, idx) in stats.hotQuestions" :key="idx" class="hot-item">
            <span class="hot-rank" :class="'rank-' + (idx + 1)">{{ idx + 1 }}</span>
            <span class="hot-text">{{ item.question }}</span>
            <span class="hot-count">{{ item.count }}次</span>
          </div>
        </div>
        <el-empty v-else description="暂无数据" :image-size="60" />
      </el-card>

      <!-- 热门推荐商品 -->
      <el-card class="insight-card">
        <template #header>
          <div class="section-header">
            <span>
              <el-icon><Goods /></el-icon>
              热门推荐商品 TOP 5
            </span>
            <el-tag type="info" size="small">今日</el-tag>
          </div>
        </template>
        <div v-if="stats.hotProducts && stats.hotProducts.length > 0" class="hot-list">
          <div v-for="(item, idx) in stats.hotProducts" :key="idx" class="hot-item">
            <span class="hot-rank" :class="'rank-' + (idx + 1)">{{ idx + 1 }}</span>
            <span class="hot-text">{{ item.productName }}</span>
            <span class="hot-count">{{ item.recommendCount }}次</span>
          </div>
        </div>
        <el-empty v-else description="暂无数据" :image-size="60" />
      </el-card>
    </div>

    <!-- 未解决问题 & Agent优化建议 -->
    <div class="insights-section">
      <el-card class="insight-card">
        <template #header>
          <div class="section-header">
            <span>
              <el-icon><Service /></el-icon>
              未解决问题
            </span>
          </div>
        </template>
        <div class="unresolved-content">
          <div class="unresolved-count" :style="{ color: stats.unresolvedQuestionCount > 10 ? '#f56c6c' : stats.unresolvedQuestionCount > 5 ? '#e6a23c' : '#67c23a' }">
            {{ stats.unresolvedQuestionCount }}
          </div>
          <div class="unresolved-label">待处理工单</div>
          <el-button
            v-if="stats.unresolvedQuestionCount > 0"
            type="primary"
            size="small"
            style="margin-top: 12px;"
            @click="$router.push('/merchant/tickets')"
          >
            前往处理
          </el-button>
        </div>
      </el-card>

      <el-card class="insight-card suggestion-card">
        <template #header>
          <div class="section-header">
            <span>
              <el-icon><MagicStick /></el-icon>
              Agent 优化建议
            </span>
          </div>
        </template>
        <div v-if="stats.optimizationSuggestions && stats.optimizationSuggestions.length > 0" class="suggestion-list">
          <div v-for="(suggestion, idx) in stats.optimizationSuggestions" :key="idx" class="suggestion-item">
            <el-icon style="color: #409eff; flex-shrink: 0;"><MagicStick /></el-icon>
            <span>{{ suggestion }}</span>
          </div>
        </div>
        <el-empty v-else description="暂无建议" :image-size="60" />
      </el-card>
    </div>

    <!-- 快捷入口 -->
    <el-card class="quick-links">
      <template #header>
        <span>快捷入口</span>
      </template>
      <div class="links-grid">
        <div v-for="link in quickLinks" :key="link.path" class="link-item" @click="$router.push(link.path)">
          <div class="link-icon" :style="{ backgroundColor: link.color + '20', color: link.color }">
            <el-icon><component :is="link.icon" /></el-icon>
          </div>
          <span>{{ link.title }}</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.dashboard-page {
  .trial-banner {
    margin-bottom: 24px;
    border-left: 4px solid $primary-color;

    &.expired {
      border-left-color: $danger-color;
    }

    &.active {
      border-left-color: $success-color;
    }

    :deep(.el-card__body) {
      padding: 16px 20px;
    }

    .trial-content {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .trial-left {
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .trial-icon {
      font-size: 28px;
      color: $primary-color;
    }

    .trial-info {
      .trial-title {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 4px;

        .trial-plan {
          font-size: 15px;
          font-weight: 600;
          color: $text-primary;
        }
      }

      .trial-detail {
        font-size: 13px;
        color: $text-regular;

        .countdown strong {
          color: $primary-color;
          font-size: 15px;
        }

        .separator {
          margin: 0 8px;
          color: #ddd;
        }
      }
    }
  }

  .countdown-badge {
    background: #e6f4ff;
    color: $primary-color;
    padding: 2px 8px;
    border-radius: 4px;
    font-weight: 600;
  }

  .expired-text {
    color: $danger-color;
    font-weight: 600;
  }

  .stats-cards {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
    margin-bottom: 24px;

    &.effect-cards {
      grid-template-columns: repeat(4, 1fr);
    }

    .stats-card {
      transition: box-shadow 0.2s, transform 0.2s;

      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        transform: translateY(-2px);
      }

      .card-content {
        display: flex;
        align-items: center;
        gap: 16px;
      }

      .card-icon {
        width: 56px;
        height: 56px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 28px;
        flex-shrink: 0;

        &.blue { background: #e6f4ff; color: $primary-color; }
        &.green { background: #f6ffed; color: #52c41a; }
        &.purple { background: #f0e6ff; color: #722ed1; }
        &.orange { background: #fff2e8; color: #fa8c16; }
        &.cyan { background: #e6fffb; color: #13c2c2; }
        &.red { background: #fff1f0; color: #f5222d; }
        &.teal { background: #e6fffb; color: #0db7a0; }
        &.gold { background: #fffbe6; color: #d4a017; }
        &.yellow { background: #fffbe6; color: #faad14; }
        &.indigo { background: #f0f5ff; color: #2f54eb; }
        &.pink { background: #fff0f6; color: #eb2f96; }
        &.gray { background: #f5f5f5; color: #8c8c8c; }
      }

      .card-info {
        min-width: 0;

        .card-title {
          font-size: 13px;
          color: $text-secondary;
          margin-bottom: 4px;
        }

        .card-value {
          font-size: 24px;
          font-weight: 700;
          color: #1a1a1a;
          margin-bottom: 2px;
          line-height: 1.2;
        }

        .card-trend {
          font-size: 12px;
          color: $text-secondary;

          &.up {
            color: #52c41a;
          }
        }

        .card-rate {
          font-size: 12px;
          color: $text-secondary;
        }
      }
    }
  }

  .usage-section {
    margin-bottom: 24px;

    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .plan-info {
        display: flex;
        align-items: center;
        gap: 16px;

        .plan-name {
          font-size: 16px;
          font-weight: 600;
          color: $primary-color;
        }

        .expire-date {
          font-size: 14px;
          color: $text-secondary;
        }
      }
    }

    .usage-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 24px;

      .usage-item {
        .usage-label {
          font-size: 14px;
          color: $text-regular;
          margin-bottom: 8px;
        }

        .usage-detail {
          font-size: 12px;
          color: $text-secondary;
          margin-top: 8px;
        }
      }
    }
  }

  .charts-section {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    margin-bottom: 24px;

    .chart-card {
      .section-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }

      .chart-container {
        height: 240px;
        width: 100%;
      }
    }
  }

  .insights-section {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    margin-bottom: 24px;

    .insight-card {
      .section-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        span {
          display: flex;
          align-items: center;
          gap: 6px;
          font-weight: 500;
        }
      }
    }

    .hot-list {
      .hot-item {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 10px 0;
        border-bottom: 1px solid #f5f5f5;

        &:last-child { border-bottom: none; }

        .hot-rank {
          width: 24px;
          height: 24px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 12px;
          font-weight: 600;
          background: #f0f0f0;
          color: $text-secondary;
          flex-shrink: 0;

          &.rank-1 { background: #fff1f0; color: $danger-color; }
          &.rank-2 { background: #fff7e6; color: $warning-color; }
          &.rank-3 { background: #f6ffed; color: $success-color; }
        }

        .hot-text {
          flex: 1;
          font-size: 13px;
          color: $text-primary;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .hot-count {
          font-size: 13px;
          color: $primary-color;
          font-weight: 500;
          flex-shrink: 0;
        }
      }
    }

    .unresolved-content {
      text-align: center;
      padding: 20px 0;

      .unresolved-count {
        font-size: 48px;
        font-weight: 700;
        line-height: 1.2;
      }

      .unresolved-label {
        font-size: 14px;
        color: $text-secondary;
        margin-top: 4px;
      }
    }

    .suggestion-list {
      .suggestion-item {
        display: flex;
        align-items: flex-start;
        gap: 10px;
        padding: 10px 0;
        border-bottom: 1px solid #f5f5f5;
        font-size: 13px;
        color: $text-primary;
        line-height: 1.5;

        &:last-child { border-bottom: none; }
      }
    }
  }

  .quick-links {
    .links-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 16px;

      .link-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 8px;
        padding: 20px;
        border-radius: 8px;
        cursor: pointer;
        transition: background 0.2s;

        &:hover {
          background: $bg-base;
        }

        .link-icon {
          width: 48px;
          height: 48px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 24px;
        }

        span {
          font-size: 14px;
          color: $text-regular;
        }
      }
    }
  }
}

@media (max-width: 1200px) {
  .dashboard-page {
    .stats-cards {
      grid-template-columns: repeat(2, 1fr);

      &.effect-cards {
        grid-template-columns: repeat(2, 1fr);
      }
    }

    .charts-section {
      grid-template-columns: 1fr;
    }

    .insights-section {
      grid-template-columns: 1fr;
    }
  }
}

@media (max-width: 768px) {
  .dashboard-page {
    .stats-cards,
    .stats-cards.effect-cards {
      grid-template-columns: 1fr;
    }
  }
}
</style>
