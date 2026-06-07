import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '登录', requiresAuth: false },
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/ChatView.vue'),
    meta: { title: '智能助手', requiresAuth: true },
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('@/views/ChatView.vue'),
    meta: { title: '智能助手', requiresAuth: true },
  },
  {
    path: '/order/:id',
    name: 'Order',
    component: () => import('@/views/OrderView.vue'),
    meta: { title: '订单详情', requiresAuth: true },
  },
  {
    path: '/logistics/:orderId',
    name: 'Logistics',
    component: () => import('@/views/LogisticsView.vue'),
    meta: { title: '物流详情', requiresAuth: true },
  },
  {
    path: '/after-sale/:orderId?',
    name: 'AfterSale',
    component: () => import('@/views/AfterSaleView.vue'),
    meta: { title: '售后申请', requiresAuth: true },
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/AdminView.vue'),
    meta: { title: '管理后台', requiresAuth: true, roles: ['admin'] },
  },
  {
    path: '/admin/agent-logs',
    name: 'AgentLogs',
    component: () => import('@/views/AgentLogView.vue'),
    meta: { title: '工具日志', requiresAuth: true, roles: ['admin'] },
  },
  {
    path: '/admin/trials',
    name: 'TrialDashboard',
    component: () => import('@/views/admin/TrialDashboardView.vue'),
    meta: { title: '试用运营看板', requiresAuth: true, roles: ['admin'] },
  },
  {
    path: '/admin/alerts',
    name: 'SystemAlerts',
    component: () => import('@/views/admin/SystemAlertView.vue'),
    meta: { title: '系统告警', requiresAuth: true, roles: ['admin'] },
  },
  {
    path: '/admin/leads',
    name: 'LeadList',
    component: () => import('@/views/admin/LeadListView.vue'),
    meta: { title: '销售线索', requiresAuth: true, roles: ['admin'] },
  },
  {
    path: '/admin/customer-success',
    name: 'CustomerSuccess',
    component: () => import('@/views/admin/CustomerSuccessView.vue'),
    meta: { title: '客户成功', requiresAuth: true, roles: ['admin'] },
  },
  {
    path: '/trial-apply',
    name: 'TrialApply',
    component: () => import('@/views/TrialApplyView.vue'),
    meta: { title: '试用申请', requiresAuth: false },
  },
  // 商户后台路由
  {
    path: '/merchant',
    component: () => import('@/views/merchant/MerchantLayout.vue'),
    meta: { title: '商户后台', requiresAuth: true, roles: ['merchant', 'admin'] },
    children: [
      {
        path: '',
        redirect: '/merchant/dashboard'
      },
      {
        path: 'dashboard',
        name: 'MerchantDashboard',
        component: () => import('@/views/merchant/DashboardView.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: 'billing',
        name: 'MerchantBilling',
        component: () => import('@/views/merchant/BillingView.vue'),
        meta: { title: '套餐与用量' }
      },
      {
        path: 'shop-config',
        name: 'ShopConfig',
        component: () => import('@/views/merchant/ShopConfigView.vue'),
        meta: { title: '店铺配置' }
      },
      {
        path: 'shop',
        name: 'MerchantShop',
        component: () => import('@/views/merchant/ShopView.vue'),
        meta: { title: '店铺管理' }
      },
      {
        path: 'products',
        name: 'MerchantProducts',
        component: () => import('@/views/merchant/ProductsView.vue'),
        meta: { title: '商品管理' }
      },
      {
        path: 'products/import',
        name: 'ProductImport',
        component: () => import('@/views/merchant/ProductImportView.vue'),
        meta: { title: '商品导入' }
      },
      {
        path: 'orders',
        name: 'MerchantOrders',
        component: () => import('@/views/merchant/OrdersView.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'after-sales',
        name: 'MerchantAfterSales',
        component: () => import('@/views/merchant/AfterSalesView.vue'),
        meta: { title: '售后管理' }
      },
      {
        path: 'agent-sessions',
        name: 'MerchantAgentSessions',
        component: () => import('@/views/merchant/AgentSessionsView.vue'),
        meta: { title: 'Agent 会话' }
      },
      {
        path: 'knowledge',
        name: 'MerchantKnowledge',
        component: () => import('@/views/merchant/KnowledgeView.vue'),
        meta: { title: '知识库' }
      },
      {
        path: 'staff',
        name: 'MerchantStaff',
        component: () => import('@/views/merchant/StaffView.vue'),
        meta: { title: '员工管理' }
      },
      {
        path: 'usage',
        name: 'MerchantUsage',
        component: () => import('@/views/merchant/UsageView.vue'),
        meta: { title: '用量统计' }
      },
      {
        path: 'knowledge-docs',
        name: 'KnowledgeDocs',
        component: () => import('@/views/merchant/KnowledgeDocView.vue'),
        meta: { title: '知识库文档' }
      },
      {
        path: 'knowledge-test',
        name: 'KnowledgeTest',
        component: () => import('@/views/merchant/KnowledgeTestView.vue'),
        meta: { title: '检索测试' }
      },
      {
        path: 'knowledge/import',
        name: 'KnowledgeImport',
        component: () => import('@/views/merchant/KnowledgeImportView.vue'),
        meta: { title: '知识库导入' }
      },
      {
        path: 'agents',
        name: 'AgentConfig',
        component: () => import('@/views/merchant/AgentConfigView.vue'),
        meta: { title: 'Agent 配置' }
      },
      {
        path: 'workflows',
        name: 'WorkflowLogs',
        component: () => import('@/views/merchant/WorkflowLogView.vue'),
        meta: { title: 'Workflow 日志' }
      },
      {
        path: 'a2a',
        name: 'A2aConfig',
        component: () => import('@/views/merchant/A2aConfigView.vue'),
        meta: { title: 'A2A 配置' }
      },
      {
        path: 'a2a/tasks',
        name: 'A2aTasks',
        component: () => import('@/views/merchant/A2aTaskView.vue'),
        meta: { title: 'A2A 任务日志' }
      },
      {
        path: 'skills',
        name: 'merchant-skills',
        component: () => import('@/views/merchant/SkillListView.vue'),
        meta: { title: 'AI Skill 中心', icon: 'MagicStick' }
      },
      {
        path: 'skills/run/:skillCode',
        name: 'merchant-skill-run',
        component: () => import('@/views/merchant/SkillRunView.vue'),
        meta: { title: '执行 Skill', icon: 'MagicStick', hidden: true }
      },
      {
        path: 'skills/logs',
        name: 'merchant-skill-logs',
        component: () => import('@/views/merchant/SkillLogView.vue'),
        meta: { title: 'Skill 日志', icon: 'Document', hidden: true }
      },
      {
        path: 'ai/overview',
        name: 'AiOverview',
        component: () => import('@/views/merchant/AiOverviewView.vue'),
        meta: { title: '运营总览' }
      },
      {
        path: 'ai/models',
        name: 'AiModels',
        component: () => import('@/views/merchant/ModelGatewayView.vue'),
        meta: { title: '模型网关' }
      },
      {
        path: 'ai/prompts',
        name: 'AiPrompts',
        component: () => import('@/views/merchant/PromptCenterView.vue'),
        meta: { title: 'Prompt 中心' }
      },
      {
        path: 'ai/guardrails',
        name: 'AiGuardrails',
        component: () => import('@/views/merchant/GuardrailView.vue'),
        meta: { title: '安全护栏' }
      },
      {
        path: 'ai/evals/datasets',
        name: 'AiEvalDatasets',
        component: () => import('@/views/merchant/EvalDatasetView.vue'),
        meta: { title: '评估数据集' }
      },
      {
        path: 'ai/evals/runs',
        name: 'AiEvalRuns',
        component: () => import('@/views/merchant/EvalRunView.vue'),
        meta: { title: '评估运行' }
      },
      {
        path: 'ai/tools',
        name: 'AiTools',
        component: () => import('@/views/merchant/ToolGatewayView.vue'),
        meta: { title: '工具管理' }
      },
      {
        path: 'ai/traces',
        name: 'AiTraces',
        component: () => import('@/views/merchant/AiTraceListView.vue'),
        meta: { title: '链路追踪' }
      },
      {
        path: 'ai/traces/:traceId',
        name: 'AiTraceDetail',
        component: () => import('@/views/merchant/AiTraceDetailView.vue'),
        meta: { title: 'Trace 详情', hidden: true }
      },
      {
        path: 'ai/feedback',
        name: 'AiFeedback',
        component: () => import('@/views/merchant/FeedbackView.vue'),
        meta: { title: '用户反馈' }
      },
      {
        path: 'ai/costs',
        name: 'AiCosts',
        component: () => import('@/views/merchant/CostDashboardView.vue'),
        meta: { title: '成本分析' }
      },
      {
        path: 'ai/quality',
        name: 'AiQuality',
        component: () => import('@/views/merchant/QualityDashboardView.vue'),
        meta: { title: '质量看板' }
      },
      {
        path: 'agent/test',
        name: 'AgentTest',
        component: () => import('@/views/merchant/AgentTestView.vue'),
        meta: { title: 'Agent 测试台' }
      },
      {
        path: 'tickets',
        name: 'TicketList',
        component: () => import('@/views/merchant/TicketListView.vue'),
        meta: { title: '工单管理' }
      },
      {
        path: 'tickets/:id',
        name: 'TicketDetail',
        component: () => import('@/views/merchant/TicketDetailView.vue'),
        meta: { title: '工单详情', hidden: true }
      },
      {
        path: 'onboarding',
        name: 'Onboarding',
        component: () => import('@/views/merchant/OnboardingView.vue'),
        meta: { title: '商户引导' }
      },
      {
        path: 'feedback',
        name: 'MerchantFeedback',
        component: () => import('@/views/merchant/MerchantFeedbackView.vue'),
        meta: { title: '反馈建议' }
      },
      {
        path: 'industry-templates',
        name: 'IndustryTemplates',
        component: () => import('@/views/merchant/IndustryTemplateView.vue'),
        meta: { title: '行业模板' }
      },
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/ChatView.vue'),
    meta: { title: '页面不存在' },
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

// 路由守卫
router.beforeEach(async (to, _from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 电商智能助手` : '电商智能助手'

  const userStore = useUserStore()

  // 检查是否需要登录
  if (to.meta.requiresAuth !== false) {
    if (!userStore.isLoggedIn) {
      // 尝试从localStorage获取token并验证
      const token = localStorage.getItem('token')
      if (token) {
        try {
          await userStore.getUserInfo()
          // 检查角色权限
          if (to.meta.roles) {
            const hasRole = (to.meta.roles as string[]).some((role: string) => userStore.userInfo?.roles?.includes(role))
            if (!hasRole) {
              ElMessage.error('没有权限访问该页面')
              return next('/')
            }
          }
          return next()
        } catch {
          // Token无效，清除并跳转到登录页
          userStore.logout()
          ElMessage.warning('登录已过期，请重新登录')
          return next('/login')
        }
      }
      ElMessage.warning('请先登录')
      return next('/login')
    }

    // 检查角色权限
    if (to.meta.roles) {
      const hasRole = (to.meta.roles as string[]).some((role: string) => userStore.userInfo?.roles?.includes(role))
      if (!hasRole) {
        ElMessage.error('没有权限访问该页面')
        return next('/')
      }
    }
  }

  // 已登录用户访问登录页，重定向到首页
  if (to.path === '/login' && userStore.isLoggedIn) {
    return next('/')
  }

  next()
})

export default router
